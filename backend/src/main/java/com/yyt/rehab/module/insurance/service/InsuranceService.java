package com.yyt.rehab.module.insurance.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yyt.rehab.common.exception.BizException;
import com.yyt.rehab.module.execution.entity.TreatExecution;
import com.yyt.rehab.module.execution.mapper.TreatExecutionMapper;
import com.yyt.rehab.module.insurance.entity.InsuranceLimit;
import com.yyt.rehab.module.insurance.mapper.InsuranceLimitMapper;
import com.yyt.rehab.module.order.entity.TreatItem;
import com.yyt.rehab.module.order.mapper.TreatItemMapper;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.mapper.RehabPatientMapper;
import com.yyt.rehab.module.system.service.RefDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 医保风控 (11.x)。11.2 限额前置提醒, 11.3 医保治疗记录单。
 */
@Service
@RequiredArgsConstructor
public class InsuranceService {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final InsuranceLimitMapper limitMapper;
    private final TreatExecutionMapper executionMapper;
    private final TreatItemMapper itemMapper;
    private final RehabPatientMapper patientMapper;
    private final RefDataService refDataService;

    public List<InsuranceLimit> limits() {
        return limitMapper.selectList(Wrappers.<InsuranceLimit>lambdaQuery()
                .orderByAsc(InsuranceLimit::getItemCode));
    }

    public void saveLimit(InsuranceLimit limit) {
        if (limit.getId() == null) limitMapper.insert(limit);
        else limitMapper.updateById(limit);
    }

    public void removeLimit(Long id) {
        limitMapper.deleteById(id);
    }

    /** 11.2: 排程/计费前的医保限额前置检测 */
    public Map<String, Object> preCheck(Long patientId, Long itemId) {
        TreatItem item = itemMapper.selectById(itemId);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("warn", false);
        if (item == null) return r;
        InsuranceLimit limit = limitMapper.selectOne(Wrappers.<InsuranceLimit>lambdaQuery()
                .eq(InsuranceLimit::getItemCode, item.getItemCode()).last("limit 1"));
        if (limit == null) {
            r.put("message", "该项目无医保限额配置");
            return r;
        }
        // 同编码的治疗项目集合
        List<Long> sameCodeIds = itemMapper.selectList(Wrappers.<TreatItem>lambdaQuery()
                        .eq(TreatItem::getItemCode, item.getItemCode()))
                .stream().map(TreatItem::getId).collect(Collectors.toList());
        long used = executionMapper.selectCount(Wrappers.<TreatExecution>lambdaQuery()
                .eq(TreatExecution::getPatientId, patientId)
                .eq(TreatExecution::getExecStatus, "DONE")
                .in(TreatExecution::getItemId, sameCodeIds));
        r.put("usedTimes", used);
        r.put("limitTimes", limit.getLimitTimes());
        r.put("isSelfPay", limit.getIsSelfPay());
        if (limit.getIsSelfPay() != null && limit.getIsSelfPay() == 1) {
            r.put("warn", true);
            r.put("message", "该项目为自费项目, 不纳入医保报销");
        } else if (limit.getLimitTimes() != null && used >= limit.getLimitTimes()) {
            r.put("warn", true);
            r.put("message", "已达医保限次(" + used + "/" + limit.getLimitTimes() + "), 继续将超出医保支付范围");
        } else if (limit.getLimitTimes() != null && used >= limit.getLimitTimes() - 3) {
            r.put("warn", true);
            r.put("message", "接近医保限次(" + used + "/" + limit.getLimitTimes() + "), 请注意");
        } else {
            r.put("message", "医保额度正常(" + used + "/" + (limit.getLimitTimes() == null ? "-" : limit.getLimitTimes()) + ")");
        }
        return r;
    }

    /** 11.3: 医保治疗记录单(项目/部位/次数/剂量/起止/治疗时间/特殊反应/治疗师签名) */
    public Map<String, Object> recordSheet(Long patientId) {
        RehabPatient p = patientMapper.selectById(patientId);
        if (p == null) throw new BizException("患者不存在");
        List<TreatExecution> execs = executionMapper.selectList(Wrappers.<TreatExecution>lambdaQuery()
                .eq(TreatExecution::getPatientId, patientId)
                .eq(TreatExecution::getExecStatus, "DONE")
                .orderByAsc(TreatExecution::getExecuteTime));
        Map<Long, TreatItem> items = itemMapper.selectList(null).stream()
                .collect(Collectors.toMap(TreatItem::getId, i -> i, (a, b) -> a));
        Map<Long, String> users = refDataService.userNameMap();

        List<Map<String, Object>> rows = new ArrayList<>();
        for (TreatExecution e : execs) {
            TreatItem it = items.get(e.getItemId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("itemName", it == null ? "" : it.getItemName());
            row.put("part", derivePart(p.getDiseaseType()));
            row.put("times", 1);
            row.put("dose", it == null ? "" : (it.getStdMinutes() + "分钟/次"));
            row.put("startTime", e.getExecuteTime() == null ? "" : e.getExecuteTime().format(DT));
            row.put("endTime", e.getExecuteTime() == null || it == null ? ""
                    : e.getExecuteTime().plusMinutes(it.getStdMinutes()).format(DT));
            row.put("duration", it == null ? "" : it.getStdMinutes());
            row.put("reaction", "无明显不适");
            row.put("therapist", users.get(e.getTherapistId()));
            rows.add(row);
        }
        Map<String, Object> sheet = new LinkedHashMap<>();
        sheet.put("patientNo", p.getPatientNo());
        sheet.put("name", p.getName());
        sheet.put("diagnosis", p.getDiagnosis());
        sheet.put("rows", rows);
        return sheet;
    }

    private String derivePart(String diseaseType) {
        if (diseaseType == null) return "肢体";
        return switch (diseaseType) {
            case "STROKE", "TBI" -> "偏瘫侧肢体";
            case "SCI" -> "四肢/躯干";
            case "FRACTURE" -> "患肢";
            case "CP" -> "全身";
            default -> "肢体";
        };
    }
}
