package com.yyt.rehab.module.patient.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.exception.BizException;
import com.yyt.rehab.module.patient.entity.PatientAssignment;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.mapper.PatientAssignmentMapper;
import com.yyt.rehab.module.patient.mapper.RehabPatientMapper;
import com.yyt.rehab.module.system.service.RefDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final RehabPatientMapper patientMapper;
    private final PatientAssignmentMapper assignmentMapper;
    private final RefDataService refDataService;

    public Page<RehabPatient> page(Integer current, Integer size, String keyword, String status,
                                   String source, Long deptId) {
        LambdaQueryWrapper<RehabPatient> qw = Wrappers.<RehabPatient>lambdaQuery()
                .eq(StringUtils.hasText(status), RehabPatient::getStatus, status)
                .eq(StringUtils.hasText(source), RehabPatient::getSource, source)
                .eq(deptId != null, RehabPatient::getDeptId, deptId)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(RehabPatient::getName, keyword).or()
                        .like(RehabPatient::getPatientNo, keyword).or()
                        .like(RehabPatient::getDiagnosis, keyword))
                .orderByDesc(RehabPatient::getAdmitTime);
        Page<RehabPatient> page = patientMapper.selectPage(new Page<>(current, size), qw);
        Map<Long, String> users = refDataService.userNameMap();
        Map<Long, String> depts = refDataService.deptNameMap();
        page.getRecords().forEach(p -> {
            p.setChargeName(users.get(p.getMainChargeId()));
            p.setDeptName(depts.get(p.getDeptId()));
        });
        return page;
    }

    public RehabPatient detail(Long id) {
        RehabPatient p = patientMapper.selectById(id);
        if (p == null) {
            throw new BizException("患者不存在");
        }
        Map<Long, String> users = refDataService.userNameMap();
        Map<Long, String> depts = refDataService.deptNameMap();
        p.setChargeName(users.get(p.getMainChargeId()));
        p.setDeptName(depts.get(p.getDeptId()));
        return p;
    }

    public List<PatientAssignment> assignments(Long patientId) {
        List<PatientAssignment> list = assignmentMapper.selectList(Wrappers.<PatientAssignment>lambdaQuery()
                .eq(PatientAssignment::getPatientId, patientId));
        Map<Long, String> users = refDataService.userNameMap();
        list.forEach(a -> a.setTherapistName(users.get(a.getTherapistId())));
        return list;
    }

    public void saveAssignment(PatientAssignment a) {
        if (a.getId() == null) {
            assignmentMapper.insert(a);
        } else {
            assignmentMapper.updateById(a);
        }
    }

    public void removeAssignment(Long id) {
        assignmentMapper.deleteById(id);
    }

    public void changeMainCharge(Long patientId, Long therapistId) {
        RehabPatient p = new RehabPatient();
        p.setId(patientId);
        p.setMainChargeId(therapistId);
        patientMapper.updateById(p);
    }

    public long countByStatus(String status) {
        return patientMapper.selectCount(Wrappers.<RehabPatient>lambdaQuery()
                .eq(RehabPatient::getStatus, status));
    }
}
