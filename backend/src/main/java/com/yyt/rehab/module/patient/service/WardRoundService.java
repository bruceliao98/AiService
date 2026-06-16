package com.yyt.rehab.module.patient.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.exception.BizException;
import com.yyt.rehab.common.security.SecurityUtils;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.entity.WardRound;
import com.yyt.rehab.module.patient.entity.WardRoundDetail;
import com.yyt.rehab.module.patient.mapper.RehabPatientMapper;
import com.yyt.rehab.module.patient.mapper.WardRoundDetailMapper;
import com.yyt.rehab.module.patient.mapper.WardRoundMapper;
import com.yyt.rehab.module.system.service.RefDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 患者查房 (1.7): 新建查房记录、安排查房顺序、打印查房安排表、维护查房信息、
 * 调阅患者基本信息及治疗信息、查房记录留档。
 */
@Service
@RequiredArgsConstructor
public class WardRoundService {

    private final WardRoundMapper roundMapper;
    private final WardRoundDetailMapper detailMapper;
    private final RehabPatientMapper patientMapper;
    private final RefDataService refDataService;

    public Page<WardRound> page(Integer current, Integer size, String status) {
        Page<WardRound> page = roundMapper.selectPage(new Page<>(current, size),
                Wrappers.<WardRound>lambdaQuery()
                        .eq(status != null && !status.isEmpty(), WardRound::getStatus, status)
                        .orderByDesc(WardRound::getRoundDate).orderByDesc(WardRound::getId));
        Map<Long, String> users = refDataService.userNameMap();
        for (WardRound r : page.getRecords()) {
            r.setLeaderName(users.get(r.getLeaderId()));
            r.setPatientCount(Math.toIntExact(detailMapper.selectCount(Wrappers.<WardRoundDetail>lambdaQuery()
                    .eq(WardRoundDetail::getRoundId, r.getId()))));
        }
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(WardRound round, List<Long> patientIds) {
        if (round.getRoundNo() == null) {
            round.setRoundNo("CF" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        }
        if (round.getStatus() == null) {
            round.setStatus("PLAN");
        }
        if (round.getLeaderId() == null) {
            round.setLeaderId(SecurityUtils.getUserId());
        }
        roundMapper.insert(round);
        int seq = 1;
        if (patientIds != null) {
            for (Long pid : patientIds) {
                WardRoundDetail d = new WardRoundDetail();
                d.setRoundId(round.getId());
                d.setPatientId(pid);
                d.setSeq(seq++);
                d.setFinished(0);
                detailMapper.insert(d);
            }
        }
        return round.getId();
    }

    public WardRound detail(Long id) {
        WardRound r = roundMapper.selectById(id);
        if (r == null) throw new BizException("查房记录不存在");
        Map<Long, String> users = refDataService.userNameMap();
        r.setLeaderName(users.get(r.getLeaderId()));
        return r;
    }

    public List<WardRoundDetail> details(Long roundId) {
        List<WardRoundDetail> list = detailMapper.selectList(Wrappers.<WardRoundDetail>lambdaQuery()
                .eq(WardRoundDetail::getRoundId, roundId).orderByAsc(WardRoundDetail::getSeq));
        for (WardRoundDetail d : list) {
            RehabPatient p = patientMapper.selectById(d.getPatientId());
            if (p != null) {
                d.setPatientName(p.getName());
                d.setPatientNo(p.getPatientNo());
                d.setBedNo(p.getBedNo());
                d.setDiagnosis(p.getDiagnosis());
            }
        }
        return list;
    }

    public void addPatient(Long roundId, Long patientId) {
        Long max = detailMapper.selectList(Wrappers.<WardRoundDetail>lambdaQuery()
                        .eq(WardRoundDetail::getRoundId, roundId))
                .stream().map(WardRoundDetail::getSeq).filter(s -> s != null)
                .map(Integer::longValue).max(Long::compareTo).orElse(0L);
        WardRoundDetail d = new WardRoundDetail();
        d.setRoundId(roundId);
        d.setPatientId(patientId);
        d.setSeq(max.intValue() + 1);
        d.setFinished(0);
        detailMapper.insert(d);
    }

    public void reorder(List<WardRoundDetail> details) {
        int seq = 1;
        for (WardRoundDetail d : details) {
            WardRoundDetail u = new WardRoundDetail();
            u.setId(d.getId());
            u.setSeq(seq++);
            detailMapper.updateById(u);
        }
    }

    public void saveRecord(Long detailId, String record, boolean finished) {
        WardRoundDetail d = new WardRoundDetail();
        d.setId(detailId);
        d.setRoundRecord(record);
        if (finished) {
            d.setFinished(1);
            d.setFinishTime(LocalDateTime.now());
        }
        detailMapper.updateById(d);
    }

    public void removeDetail(Long detailId) {
        detailMapper.deleteById(detailId);
    }

    public void updateStatus(Long roundId, String status) {
        WardRound r = new WardRound();
        r.setId(roundId);
        r.setStatus(status);
        roundMapper.updateById(r);
    }
}
