package com.yyt.rehab.module.consultation.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.module.consultation.entity.RehabConsultation;
import com.yyt.rehab.module.consultation.mapper.RehabConsultationMapper;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.mapper.RehabPatientMapper;
import com.yyt.rehab.module.system.service.RefDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 会诊治疗管理 (10.x)。全院需康复治疗患者的会诊导入、分配、批量处理。
 */
@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final RehabConsultationMapper consultationMapper;
    private final RehabPatientMapper patientMapper;
    private final RefDataService refDataService;

    public Page<RehabConsultation> page(Integer current, Integer size, String status) {
        Page<RehabConsultation> page = consultationMapper.selectPage(new Page<>(current, size),
                Wrappers.<RehabConsultation>lambdaQuery()
                        .eq(StringUtils.hasText(status), RehabConsultation::getStatus, status)
                        .orderByDesc(RehabConsultation::getApplyTime));
        enrich(page.getRecords());
        return page;
    }

    private void enrich(List<RehabConsultation> list) {
        if (list.isEmpty()) return;
        Map<Long, String> users = refDataService.userNameMap();
        Map<Long, RehabPatient> patients = patientMapper.selectBatchIds(
                        list.stream().map(RehabConsultation::getPatientId).filter(java.util.Objects::nonNull).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(RehabPatient::getId, p -> p, (a, b) -> a));
        for (RehabConsultation c : list) {
            c.setAssignedTherapistName(users.get(c.getAssignedTherapistId()));
            RehabPatient p = patients.get(c.getPatientId());
            c.setPatientName(p == null ? null : p.getName());
        }
    }

    public Long create(RehabConsultation c) {
        if (c.getStatus() == null) c.setStatus("APPLY");
        consultationMapper.insert(c);
        return c.getId();
    }

    /** 10.3: 分配治疗师 */
    public void assign(Long id, Long therapistId) {
        RehabConsultation c = new RehabConsultation();
        c.setId(id);
        c.setAssignedTherapistId(therapistId);
        c.setStatus("ASSIGNED");
        consultationMapper.updateById(c);
    }

    /** 10.5: 批量分配 */
    @Transactional(rollbackFor = Exception.class)
    public int batchAssign(List<Long> ids, Long therapistId) {
        int n = 0;
        for (Long id : ids) {
            assign(id, therapistId);
            n++;
        }
        return n;
    }

    public void updateStatus(Long id, String status) {
        RehabConsultation c = new RehabConsultation();
        c.setId(id);
        c.setStatus(status);
        consultationMapper.updateById(c);
    }

    /** 会诊来源患者(source=CONSULT) */
    public List<RehabPatient> consultPatients() {
        return patientMapper.selectList(Wrappers.<RehabPatient>lambdaQuery()
                .eq(RehabPatient::getSource, "CONSULT"));
    }
}
