package com.yyt.rehab.integration.his;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yyt.rehab.integration.his.dto.HisOrderDTO;
import com.yyt.rehab.integration.his.dto.HisPatientDTO;
import com.yyt.rehab.module.order.entity.HisOrder;
import com.yyt.rehab.module.order.mapper.HisOrderMapper;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.mapper.RehabPatientMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HIS 数据同步: 将 HIS 患者/医嘱 幂等 upsert 到康复系统, 消除信息孤岛(1.1 / 2.1)。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HisSyncService {

    private final HisClient hisClient;
    private final RehabPatientMapper patientMapper;
    private final HisOrderMapper orderMapper;

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Integer> syncAll() {
        int p = syncPatients();
        int o = syncOrders();
        Map<String, Integer> r = new HashMap<>();
        r.put("patients", p);
        r.put("orders", o);
        return r;
    }

    public int syncPatients() {
        List<HisPatientDTO> list = hisClient.fetchPatients();
        int count = 0;
        for (HisPatientDTO dto : list) {
            RehabPatient exist = patientMapper.selectOne(Wrappers.<RehabPatient>lambdaQuery()
                    .eq(RehabPatient::getHisPatientId, dto.getHisPatientId()).last("limit 1"));
            if (exist == null) {
                RehabPatient p = new RehabPatient();
                copy(dto, p);
                p.setStatus(dto.getStatus());
                p.setSyncTime(LocalDateTime.now());
                patientMapper.insert(p);
                count++;
            } else {
                // 已存在: 仅更新可能变化字段(诊断/床位/状态)
                exist.setDiagnosis(dto.getDiagnosis());
                exist.setBedNo(dto.getBedNo());
                exist.setSyncTime(LocalDateTime.now());
                patientMapper.updateById(exist);
            }
        }
        return count;
    }

    public int syncOrders() {
        List<HisOrderDTO> list = hisClient.fetchOrders();
        int count = 0;
        for (HisOrderDTO dto : list) {
            RehabPatient patient = patientMapper.selectOne(Wrappers.<RehabPatient>lambdaQuery()
                    .eq(RehabPatient::getHisPatientId, dto.getHisPatientId()).last("limit 1"));
            if (patient == null) {
                continue;
            }
            HisOrder exist = orderMapper.selectOne(Wrappers.<HisOrder>lambdaQuery()
                    .eq(HisOrder::getHisOrderId, dto.getHisOrderId()).last("limit 1"));
            if (exist == null) {
                HisOrder o = new HisOrder();
                o.setHisOrderId(dto.getHisOrderId());
                o.setPatientId(patient.getId());
                o.setOrderType(dto.getOrderType());
                o.setOrderName(dto.getOrderName());
                o.setHisCode(dto.getHisCode());
                o.setDosage(dto.getDosage());
                o.setFreq(dto.getFreq());
                o.setTotalTimes(dto.getTotalTimes());
                o.setUsedTimes(dto.getUsedTimes());
                o.setDoctorName(dto.getDoctorName());
                o.setOrderTime(dto.getOrderTime());
                o.setSource(dto.getSource());
                o.setOrderClass(dto.getOrderClass());
                o.setStatus(dto.getStatus());
                o.setMatched(0);
                o.setSyncTime(LocalDateTime.now());
                orderMapper.insert(o);
                count++;
            } else {
                exist.setUsedTimes(dto.getUsedTimes());
                exist.setStatus(dto.getStatus());
                exist.setSyncTime(LocalDateTime.now());
                orderMapper.updateById(exist);
            }
        }
        return count;
    }

    private void copy(HisPatientDTO dto, RehabPatient p) {
        p.setHisPatientId(dto.getHisPatientId());
        p.setPatientNo(dto.getPatientNo());
        p.setName(dto.getName());
        p.setGender(dto.getGender());
        p.setAge(dto.getAge());
        p.setDeptId(dto.getDeptId());
        p.setBedNo(dto.getBedNo());
        p.setDiagnosis(dto.getDiagnosis());
        p.setDiseaseType(dto.getDiseaseType());
        p.setSource(dto.getSource());
        p.setAdmitTime(dto.getAdmitTime());
        p.setMainChargeId(dto.getMainChargeId());
    }
}
