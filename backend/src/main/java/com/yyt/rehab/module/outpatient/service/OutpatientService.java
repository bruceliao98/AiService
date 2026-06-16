package com.yyt.rehab.module.outpatient.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.module.order.entity.TreatItem;
import com.yyt.rehab.module.order.mapper.TreatItemMapper;
import com.yyt.rehab.module.outpatient.entity.RehabAppointment;
import com.yyt.rehab.module.outpatient.mapper.RehabAppointmentMapper;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.mapper.RehabPatientMapper;
import com.yyt.rehab.module.system.service.RefDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 门诊治疗管理 (9.x)。门诊患者预约治疗、随到随治临嘱。
 */
@Service
@RequiredArgsConstructor
public class OutpatientService {

    private final RehabAppointmentMapper appointmentMapper;
    private final RehabPatientMapper patientMapper;
    private final TreatItemMapper itemMapper;
    private final RefDataService refDataService;

    public Page<RehabAppointment> page(Integer current, Integer size, LocalDate date, String status) {
        Page<RehabAppointment> page = appointmentMapper.selectPage(new Page<>(current, size),
                Wrappers.<RehabAppointment>lambdaQuery()
                        .eq(date != null, RehabAppointment::getAppointDate, date)
                        .eq(StringUtils.hasText(status), RehabAppointment::getStatus, status)
                        .orderByDesc(RehabAppointment::getAppointDate).orderByAsc(RehabAppointment::getAppointTime));
        enrich(page.getRecords());
        return page;
    }

    private void enrich(List<RehabAppointment> list) {
        if (list.isEmpty()) return;
        Map<Long, String> users = refDataService.userNameMap();
        Map<Long, TreatItem> items = itemMapper.selectList(null).stream()
                .collect(Collectors.toMap(TreatItem::getId, i -> i, (a, b) -> a));
        Map<Long, RehabPatient> patients = patientMapper.selectBatchIds(
                        list.stream().map(RehabAppointment::getPatientId).filter(java.util.Objects::nonNull).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(RehabPatient::getId, p -> p, (a, b) -> a));
        for (RehabAppointment a : list) {
            a.setTherapistName(users.get(a.getTherapistId()));
            TreatItem it = items.get(a.getItemId());
            a.setItemName(it == null ? null : it.getItemName());
            RehabPatient p = patients.get(a.getPatientId());
            a.setPatientName(p == null ? null : p.getName());
        }
    }

    public Long create(RehabAppointment a) {
        if (a.getStatus() == null) a.setStatus("BOOKED");
        appointmentMapper.insert(a);
        return a.getId();
    }

    public void updateStatus(Long id, String status) {
        RehabAppointment a = new RehabAppointment();
        a.setId(id);
        a.setStatus(status);
        appointmentMapper.updateById(a);
    }

    public void remove(Long id) {
        appointmentMapper.deleteById(id);
    }

    /** 门诊患者列表(source=OUTPATIENT) */
    public List<RehabPatient> outpatients() {
        return patientMapper.selectList(Wrappers.<RehabPatient>lambdaQuery()
                .eq(RehabPatient::getSource, "OUTPATIENT").orderByDesc(RehabPatient::getAdmitTime));
    }
}
