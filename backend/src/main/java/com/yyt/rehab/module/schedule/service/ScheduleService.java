package com.yyt.rehab.module.schedule.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yyt.rehab.common.exception.BizException;
import com.yyt.rehab.module.order.entity.TreatItem;
import com.yyt.rehab.module.order.mapper.TreatItemMapper;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.mapper.RehabPatientMapper;
import com.yyt.rehab.module.schedule.dto.ConflictInfo;
import com.yyt.rehab.module.schedule.entity.TreatRoom;
import com.yyt.rehab.module.schedule.entity.TreatSchedule;
import com.yyt.rehab.module.schedule.mapper.TreatRoomMapper;
import com.yyt.rehab.module.schedule.mapper.TreatScheduleMapper;
import com.yyt.rehab.module.system.service.RefDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 治疗排班 (4.1): 多角度排程(治疗师/患者/治疗室), 三方时间自动冲突检测,
 * 30分钟时间片, 区分手工/非手工, 指定日期自动延续。
 */
@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final TreatScheduleMapper scheduleMapper;
    private final TreatRoomMapper roomMapper;
    private final TreatItemMapper itemMapper;
    private final RehabPatientMapper patientMapper;
    private final RefDataService refDataService;

    public List<TreatSchedule> board(LocalDate date, Long therapistId, Long roomId, Long patientId) {
        List<TreatSchedule> list = scheduleMapper.selectList(Wrappers.<TreatSchedule>lambdaQuery()
                .eq(TreatSchedule::getScheduleDate, date)
                .eq(therapistId != null, TreatSchedule::getTherapistId, therapistId)
                .eq(roomId != null, TreatSchedule::getRoomId, roomId)
                .eq(patientId != null, TreatSchedule::getPatientId, patientId)
                .ne(TreatSchedule::getStatus, "CANCELED")
                .orderByAsc(TreatSchedule::getStartTime));
        enrich(list);
        return list;
    }

    private void enrich(List<TreatSchedule> list) {
        if (list.isEmpty()) return;
        Map<Long, String> users = refDataService.userNameMap();
        Map<Long, String> rooms = roomMapper.selectList(null).stream()
                .collect(Collectors.toMap(TreatRoom::getId, TreatRoom::getRoomName, (a, b) -> a));
        Map<Long, TreatItem> items = itemMapper.selectList(null).stream()
                .collect(Collectors.toMap(TreatItem::getId, i -> i, (a, b) -> a));
        Map<Long, RehabPatient> patients = patientMapper.selectBatchIds(
                        list.stream().map(TreatSchedule::getPatientId).filter(java.util.Objects::nonNull).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(RehabPatient::getId, p -> p, (a, b) -> a));
        for (TreatSchedule s : list) {
            s.setTherapistName(users.get(s.getTherapistId()));
            s.setRoomName(rooms.get(s.getRoomId()));
            TreatItem it = items.get(s.getItemId());
            if (it != null) {
                s.setItemName(it.getItemName());
                if (s.getIsManual() == null) s.setIsManual(it.getIsManual());
            }
            RehabPatient p = patients.get(s.getPatientId());
            if (p != null) {
                s.setPatientName(p.getName());
                s.setPatientNo(p.getPatientNo());
                s.setBedNo(p.getBedNo());
            }
        }
    }

    /** 4.1 三方时间冲突检测 */
    public List<ConflictInfo> checkConflict(TreatSchedule s) {
        List<ConflictInfo> conflicts = new ArrayList<>();
        if (!StringUtils.hasText(s.getStartTime()) || !StringUtils.hasText(s.getEndTime())) {
            return conflicts;
        }
        int start = toMinutes(s.getStartTime());
        int end = toMinutes(s.getEndTime());
        List<TreatSchedule> sameDay = scheduleMapper.selectList(Wrappers.<TreatSchedule>lambdaQuery()
                .eq(TreatSchedule::getScheduleDate, s.getScheduleDate())
                .ne(TreatSchedule::getStatus, "CANCELED")
                .ne(s.getId() != null, TreatSchedule::getId, s.getId()));
        Map<Long, String> users = refDataService.userNameMap();
        int roomOverlap = 0;
        TreatRoom room = s.getRoomId() == null ? null : roomMapper.selectById(s.getRoomId());
        for (TreatSchedule o : sameDay) {
            if (!StringUtils.hasText(o.getStartTime()) || !StringUtils.hasText(o.getEndTime())) continue;
            int os = toMinutes(o.getStartTime());
            int oe = toMinutes(o.getEndTime());
            boolean overlap = start < oe && os < end;
            if (!overlap) continue;
            if (s.getTherapistId() != null && s.getTherapistId().equals(o.getTherapistId())) {
                conflicts.add(new ConflictInfo("THERAPIST",
                        "治疗师[" + users.get(s.getTherapistId()) + "]在 " + o.getStartTime() + "-" + o.getEndTime() + " 已有排程"));
            }
            if (s.getPatientId() != null && s.getPatientId().equals(o.getPatientId())) {
                conflicts.add(new ConflictInfo("PATIENT",
                        "该患者在 " + o.getStartTime() + "-" + o.getEndTime() + " 已有排程"));
            }
            if (s.getRoomId() != null && s.getRoomId().equals(o.getRoomId())) {
                roomOverlap++;
            }
        }
        if (room != null && room.getCapacity() != null && roomOverlap >= room.getCapacity()) {
            conflicts.add(new ConflictInfo("ROOM",
                    "治疗室[" + room.getRoomName() + "]该时段已满(容量" + room.getCapacity() + ")"));
        }
        return conflicts;
    }

    public Long create(TreatSchedule s, boolean force) {
        prepare(s);
        List<ConflictInfo> conflicts = checkConflict(s);
        List<ConflictInfo> hard = conflicts.stream()
                .filter(c -> !"ROOM".equals(c.getType())).collect(Collectors.toList());
        if (!force && !hard.isEmpty()) {
            throw new BizException("排程冲突: " + hard.get(0).getMessage());
        }
        s.setStatus("SCHEDULED");
        scheduleMapper.insert(s);
        return s.getId();
    }

    private void prepare(TreatSchedule s) {
        if (s.getItemId() != null) {
            TreatItem it = itemMapper.selectById(s.getItemId());
            if (it != null) {
                s.setIsManual(it.getIsManual());
                if (s.getDuration() == null) s.setDuration(it.getStdMinutes());
            }
        }
        if (s.getDuration() == null) s.setDuration(30);
        if (StringUtils.hasText(s.getStartTime()) && !StringUtils.hasText(s.getEndTime())) {
            s.setEndTime(addMinutes(s.getStartTime(), s.getDuration()));
        }
    }

    public void update(TreatSchedule s) {
        prepare(s);
        scheduleMapper.updateById(s);
    }

    public void cancel(Long id) {
        TreatSchedule s = new TreatSchedule();
        s.setId(id);
        s.setStatus("CANCELED");
        scheduleMapper.updateById(s);
    }

    /** 4.1.7 指定日期自动延续: 将某日排程复制到目标日期 */
    public int continueTo(LocalDate fromDate, LocalDate toDate, Long therapistId) {
        List<TreatSchedule> source = scheduleMapper.selectList(Wrappers.<TreatSchedule>lambdaQuery()
                .eq(TreatSchedule::getScheduleDate, fromDate)
                .eq(therapistId != null, TreatSchedule::getTherapistId, therapistId)
                .eq(TreatSchedule::getOrderType, "LONG")
                .ne(TreatSchedule::getStatus, "CANCELED"));
        int n = 0;
        for (TreatSchedule src : source) {
            TreatSchedule c = new TreatSchedule();
            c.setPatientId(src.getPatientId());
            c.setTherapistId(src.getTherapistId());
            c.setRoomId(src.getRoomId());
            c.setItemId(src.getItemId());
            c.setOrderId(src.getOrderId());
            c.setOrderType(src.getOrderType());
            c.setScheduleDate(toDate);
            c.setStartTime(src.getStartTime());
            c.setEndTime(src.getEndTime());
            c.setDuration(src.getDuration());
            c.setTreatDesc(src.getTreatDesc());
            c.setIsManual(src.getIsManual());
            c.setStatus("SCHEDULED");
            scheduleMapper.insert(c);
            n++;
        }
        return n;
    }

    public List<TreatRoom> rooms() {
        return roomMapper.selectList(Wrappers.<TreatRoom>lambdaQuery().eq(TreatRoom::getStatus, 1));
    }

    public long countByDate(LocalDate date) {
        return scheduleMapper.selectCount(Wrappers.<TreatSchedule>lambdaQuery()
                .eq(TreatSchedule::getScheduleDate, date)
                .ne(TreatSchedule::getStatus, "CANCELED"));
    }

    private int toMinutes(String hhmm) {
        String[] p = hhmm.split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    private String addMinutes(String hhmm, int minutes) {
        int t = toMinutes(hhmm) + minutes;
        return String.format("%02d:%02d", t / 60, t % 60);
    }
}
