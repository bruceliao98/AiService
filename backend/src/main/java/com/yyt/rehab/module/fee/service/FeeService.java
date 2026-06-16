package com.yyt.rehab.module.fee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.exception.BizException;
import com.yyt.rehab.integration.his.HisClient;
import com.yyt.rehab.integration.his.dto.HisChargeResult;
import com.yyt.rehab.module.fee.entity.FeePushLog;
import com.yyt.rehab.module.fee.entity.FeeRecord;
import com.yyt.rehab.module.fee.mapper.FeePushLogMapper;
import com.yyt.rehab.module.fee.mapper.FeeRecordMapper;
import com.yyt.rehab.module.order.entity.TreatItem;
import com.yyt.rehab.module.order.mapper.TreatItemMapper;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.mapper.RehabPatientMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 治疗费用管理 (6.x): 与HIS收费对接, 计费/退费, 6.7 实时费用监控(成功/失败列表+失败溯源)。
 */
@Service
@RequiredArgsConstructor
public class FeeService {

    private final FeeRecordMapper feeMapper;
    private final FeePushLogMapper logMapper;
    private final TreatItemMapper itemMapper;
    private final RehabPatientMapper patientMapper;
    private final HisClient hisClient;

    /** 由执行生成费用并推送HIS */
    public void generateForExecution(Long executionId, Long patientId, Long itemId, int times) {
        TreatItem item = itemMapper.selectById(itemId);
        if (item == null) return;
        FeeRecord fee = new FeeRecord();
        fee.setPatientId(patientId);
        fee.setExecutionId(executionId);
        fee.setItemId(itemId);
        fee.setItemName(item.getItemName());
        fee.setTimes(times);
        fee.setAmount(item.getPrice() == null ? BigDecimal.ZERO
                : item.getPrice().multiply(BigDecimal.valueOf(times)));
        fee.setFeeType("CHARGE");
        fee.setRefundCount(0);
        fee.setPushStatus("PENDING");
        feeMapper.insert(fee);
        push(fee, false);
    }

    private void push(FeeRecord fee, boolean refund) {
        RehabPatient p = patientMapper.selectById(fee.getPatientId());
        TreatItem item = itemMapper.selectById(fee.getItemId());
        String hisPatientId = p == null ? null : p.getHisPatientId();
        String hisCode = item == null ? null : item.getHisCode();
        HisChargeResult result = hisClient.pushCharge(hisPatientId, hisCode, fee.getAmount(),
                fee.getTimes() == null ? 1 : fee.getTimes(), refund);

        fee.setPushStatus(result.isSuccess() ? "SUCCESS" : "FAIL");
        feeMapper.updateById(fee);

        FeePushLog log = new FeePushLog();
        log.setFeeRecordId(fee.getId());
        log.setPatientId(fee.getPatientId());
        log.setPushType(refund ? "REFUND" : "CHARGE");
        log.setPushStatus(result.isSuccess() ? "SUCCESS" : "FAIL");
        log.setFailReason(result.getFailReason());
        log.setHisResponse(result.getHisResponse());
        log.setPushTime(LocalDateTime.now());
        logMapper.insert(log);
    }

    /** 6.7: 重新推送失败/待推送费用 */
    public int retryFailed() {
        List<FeeRecord> list = feeMapper.selectList(Wrappers.<FeeRecord>lambdaQuery()
                .in(FeeRecord::getPushStatus, List.of("FAIL", "PENDING")));
        for (FeeRecord f : list) {
            push(f, "REFUND".equals(f.getFeeType()));
        }
        return list.size();
    }

    /** 6.7: 实时费用监控, 返回成功/失败列表(失败含溯源原因) */
    public Map<String, Object> monitor(Long patientId) {
        Map<String, Object> m = new LinkedHashMap<>();
        List<FeeRecord> success = query("SUCCESS", patientId);
        List<FeeRecord> fail = query("FAIL", patientId);
        List<FeeRecord> pending = query("PENDING", patientId);
        attachFailReason(fail);
        m.put("successCount", success.size());
        m.put("failCount", fail.size());
        m.put("pendingCount", pending.size());
        m.put("successList", success);
        m.put("failList", fail);
        m.put("pendingList", pending);
        return m;
    }

    private List<FeeRecord> query(String status, Long patientId) {
        LambdaQueryWrapper<FeeRecord> qw = Wrappers.<FeeRecord>lambdaQuery()
                .eq(FeeRecord::getPushStatus, status)
                .eq(patientId != null, FeeRecord::getPatientId, patientId)
                .orderByDesc(FeeRecord::getCreateTime);
        List<FeeRecord> list = feeMapper.selectList(qw);
        attachPatientName(list);
        return list;
    }

    private void attachPatientName(List<FeeRecord> list) {
        if (list.isEmpty()) return;
        Map<Long, String> pm = patientMapper.selectBatchIds(
                        list.stream().map(FeeRecord::getPatientId).filter(java.util.Objects::nonNull).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(RehabPatient::getId, RehabPatient::getName, (a, b) -> a));
        list.forEach(f -> f.setPatientName(pm.get(f.getPatientId())));
    }

    private void attachFailReason(List<FeeRecord> fails) {
        for (FeeRecord f : fails) {
            FeePushLog log = logMapper.selectOne(Wrappers.<FeePushLog>lambdaQuery()
                    .eq(FeePushLog::getFeeRecordId, f.getId())
                    .eq(FeePushLog::getPushStatus, "FAIL")
                    .orderByDesc(FeePushLog::getPushTime).last("limit 1"));
            if (log != null) f.setFailReason(log.getFailReason());
        }
    }

    public Page<FeeRecord> page(Integer current, Integer size, Long patientId, String feeType, String pushStatus) {
        Page<FeeRecord> page = feeMapper.selectPage(new Page<>(current, size),
                Wrappers.<FeeRecord>lambdaQuery()
                        .eq(patientId != null, FeeRecord::getPatientId, patientId)
                        .eq(StringUtils.hasText(feeType), FeeRecord::getFeeType, feeType)
                        .eq(StringUtils.hasText(pushStatus), FeeRecord::getPushStatus, pushStatus)
                        .orderByDesc(FeeRecord::getCreateTime));
        attachPatientName(page.getRecords());
        return page;
    }

    /** 6.9: 退费 */
    public void refund(Long feeId, String remark) {
        FeeRecord origin = feeMapper.selectById(feeId);
        if (origin == null) throw new BizException("费用记录不存在");
        FeeRecord refund = new FeeRecord();
        refund.setPatientId(origin.getPatientId());
        refund.setExecutionId(origin.getExecutionId());
        refund.setItemId(origin.getItemId());
        refund.setItemName(origin.getItemName());
        refund.setTimes(origin.getTimes());
        refund.setAmount(origin.getAmount() == null ? BigDecimal.ZERO : origin.getAmount().negate());
        refund.setFeeType("REFUND");
        refund.setRefundCount((origin.getRefundCount() == null ? 0 : origin.getRefundCount()) + 1);
        refund.setRefundRemark(remark);
        refund.setPushStatus("PENDING");
        feeMapper.insert(refund);
        push(refund, true);

        origin.setRefundCount((origin.getRefundCount() == null ? 0 : origin.getRefundCount()) + 1);
        feeMapper.updateById(origin);
    }

    /** 6.3: 今日对账 */
    public Map<String, Object> todayReconciliation() {
        List<FeeRecord> today = feeMapper.selectList(Wrappers.<FeeRecord>lambdaQuery()
                .apply("date(create_time) = curdate()"));
        attachPatientName(today);
        BigDecimal charge = today.stream().filter(f -> "CHARGE".equals(f.getFeeType()))
                .map(FeeRecord::getAmount).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refund = today.stream().filter(f -> "REFUND".equals(f.getFeeType()))
                .map(FeeRecord::getAmount).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("chargeAmount", charge);
        m.put("refundAmount", refund);
        m.put("netAmount", charge.add(refund));
        m.put("count", today.size());
        m.put("list", today);
        return m;
    }

    public Map<String, Long> stat() {
        Map<String, Long> m = new LinkedHashMap<>();
        m.put("success", feeMapper.selectCount(Wrappers.<FeeRecord>lambdaQuery().eq(FeeRecord::getPushStatus, "SUCCESS")));
        m.put("fail", feeMapper.selectCount(Wrappers.<FeeRecord>lambdaQuery().eq(FeeRecord::getPushStatus, "FAIL")));
        m.put("pending", feeMapper.selectCount(Wrappers.<FeeRecord>lambdaQuery().eq(FeeRecord::getPushStatus, "PENDING")));
        return m;
    }
}
