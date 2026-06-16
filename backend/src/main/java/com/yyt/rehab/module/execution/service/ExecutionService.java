package com.yyt.rehab.module.execution.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.exception.BizException;
import com.yyt.rehab.module.execution.entity.TreatExecution;
import com.yyt.rehab.module.execution.mapper.TreatExecutionMapper;
import com.yyt.rehab.module.fee.service.FeeService;
import com.yyt.rehab.module.order.entity.HisOrder;
import com.yyt.rehab.module.order.entity.TreatItem;
import com.yyt.rehab.module.order.mapper.HisOrderMapper;
import com.yyt.rehab.module.order.mapper.TreatItemMapper;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.mapper.RehabPatientMapper;
import com.yyt.rehab.module.schedule.entity.TreatSchedule;
import com.yyt.rehab.module.schedule.mapper.TreatScheduleMapper;
import com.yyt.rehab.module.system.service.RefDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 治疗执行 (5.x): 同步治疗说明为治疗记录, 批量执行, 日程拆分, 轮组/同组/值班,
 * 执行后回写医嘱使用次数并触发计费。
 */
@Service
@RequiredArgsConstructor
public class ExecutionService {

    private final TreatExecutionMapper executionMapper;
    private final TreatScheduleMapper scheduleMapper;
    private final HisOrderMapper orderMapper;
    private final TreatItemMapper itemMapper;
    private final RehabPatientMapper patientMapper;
    private final RefDataService refDataService;
    private final FeeService feeService;

    @Transactional(rollbackFor = Exception.class)
    public Long execute(Long scheduleId, String treatRecord, Long therapistId, Integer splitCount,
                        String groupType, String nextAction, Integer patientSign) {
        TreatSchedule sch = scheduleMapper.selectById(scheduleId);
        if (sch == null) throw new BizException("排程不存在");
        if ("EXECUTED".equals(sch.getStatus())) throw new BizException("该排程已执行");

        TreatExecution ex = new TreatExecution();
        ex.setScheduleId(scheduleId);
        ex.setPatientId(sch.getPatientId());
        ex.setTherapistId(therapistId != null ? therapistId : sch.getTherapistId());
        ex.setItemId(sch.getItemId());
        ex.setExecuteTime(LocalDateTime.now());
        ex.setExecStatus("DONE");
        // 5.1 无特殊情况同步治疗说明作为治疗记录
        ex.setTreatRecord(StringUtils.hasText(treatRecord) ? treatRecord : sch.getTreatDesc());
        ex.setSplitCount(splitCount == null ? 1 : splitCount);
        ex.setGroupType(groupType);
        ex.setNextAction(nextAction);
        ex.setPatientSign(patientSign == null ? 0 : patientSign);
        executionMapper.insert(ex);

        sch.setStatus("EXECUTED");
        scheduleMapper.updateById(sch);

        // 回写医嘱使用次数
        if (sch.getOrderId() != null) {
            HisOrder order = orderMapper.selectById(sch.getOrderId());
            if (order != null) {
                order.setUsedTimes((order.getUsedTimes() == null ? 0 : order.getUsedTimes()) + 1);
                orderMapper.updateById(order);
            }
        }
        // 触发计费
        feeService.generateForExecution(ex.getId(), sch.getPatientId(), sch.getItemId(), 1);
        return ex.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public int batchExecute(List<Long> scheduleIds) {
        int n = 0;
        for (Long id : scheduleIds) {
            TreatSchedule sch = scheduleMapper.selectById(id);
            if (sch != null && !"EXECUTED".equals(sch.getStatus())) {
                execute(id, null, null, 1, null, null, 0);
                n++;
            }
        }
        return n;
    }

    public void markUndone(Long scheduleId, String remark) {
        TreatSchedule sch = scheduleMapper.selectById(scheduleId);
        if (sch == null) throw new BizException("排程不存在");
        TreatExecution ex = new TreatExecution();
        ex.setScheduleId(scheduleId);
        ex.setPatientId(sch.getPatientId());
        ex.setTherapistId(sch.getTherapistId());
        ex.setItemId(sch.getItemId());
        ex.setExecuteTime(LocalDateTime.now());
        ex.setExecStatus("UNDONE");
        ex.setRemark(remark);
        executionMapper.insert(ex);
    }

    public void updateRecord(Long executionId, String treatRecord) {
        TreatExecution ex = new TreatExecution();
        ex.setId(executionId);
        ex.setTreatRecord(treatRecord);
        executionMapper.updateById(ex);
    }

    public Page<TreatExecution> page(Integer current, Integer size, Long patientId, Long therapistId,
                                     String execStatus, LocalDate date) {
        Page<TreatExecution> page = executionMapper.selectPage(new Page<>(current, size),
                Wrappers.<TreatExecution>lambdaQuery()
                        .eq(patientId != null, TreatExecution::getPatientId, patientId)
                        .eq(therapistId != null, TreatExecution::getTherapistId, therapistId)
                        .eq(StringUtils.hasText(execStatus), TreatExecution::getExecStatus, execStatus)
                        .apply(date != null, "date(execute_time) = {0}", date)
                        .orderByDesc(TreatExecution::getExecuteTime));
        enrich(page.getRecords());
        return page;
    }

    public List<TreatExecution> listByPatient(Long patientId) {
        List<TreatExecution> list = executionMapper.selectList(Wrappers.<TreatExecution>lambdaQuery()
                .eq(TreatExecution::getPatientId, patientId)
                .orderByDesc(TreatExecution::getExecuteTime));
        enrich(list);
        return list;
    }

    private void enrich(List<TreatExecution> list) {
        if (list.isEmpty()) return;
        Map<Long, String> users = refDataService.userNameMap();
        Map<Long, TreatItem> items = itemMapper.selectList(null).stream()
                .collect(Collectors.toMap(TreatItem::getId, i -> i, (a, b) -> a));
        Map<Long, RehabPatient> patients = patientMapper.selectBatchIds(
                        list.stream().map(TreatExecution::getPatientId).filter(java.util.Objects::nonNull).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(RehabPatient::getId, p -> p, (a, b) -> a));
        for (TreatExecution ex : list) {
            ex.setTherapistName(users.get(ex.getTherapistId()));
            TreatItem it = items.get(ex.getItemId());
            if (it != null) ex.setItemName(it.getItemName());
            RehabPatient p = patients.get(ex.getPatientId());
            if (p != null) ex.setPatientName(p.getName());
        }
    }

    public long countToday() {
        return executionMapper.selectCount(Wrappers.<TreatExecution>lambdaQuery()
                .eq(TreatExecution::getExecStatus, "DONE")
                .apply("date(execute_time) = curdate()"));
    }
}
