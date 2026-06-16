package com.yyt.rehab.module.report.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yyt.rehab.module.execution.entity.TreatExecution;
import com.yyt.rehab.module.execution.mapper.TreatExecutionMapper;
import com.yyt.rehab.module.order.entity.TreatItem;
import com.yyt.rehab.module.order.mapper.TreatItemMapper;
import com.yyt.rehab.module.system.service.RefDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 康复数据报表 (8.x)。8.4 治疗师工作量统计(区分手工/非手工)。
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    private final TreatExecutionMapper executionMapper;
    private final TreatItemMapper itemMapper;
    private final RefDataService refDataService;

    /** 8.4 治疗师工作量(区分手工/非手工) */
    public List<Map<String, Object>> workload(LocalDate start, LocalDate end) {
        List<TreatExecution> execs = executionMapper.selectList(Wrappers.<TreatExecution>lambdaQuery()
                .eq(TreatExecution::getExecStatus, "DONE")
                .apply(start != null, "date(execute_time) >= {0}", start)
                .apply(end != null, "date(execute_time) <= {0}", end));
        Map<Long, TreatItem> items = itemMapper.selectList(null).stream()
                .collect(Collectors.toMap(TreatItem::getId, i -> i, (a, b) -> a));
        Map<Long, String> users = refDataService.userNameMap();

        Map<Long, int[]> agg = new LinkedHashMap<>(); // therapistId -> [manual, device]
        for (TreatExecution e : execs) {
            TreatItem it = items.get(e.getItemId());
            boolean manual = it != null && it.getIsManual() != null && it.getIsManual() == 1;
            agg.computeIfAbsent(e.getTherapistId(), k -> new int[2]);
            if (manual) agg.get(e.getTherapistId())[0]++;
            else agg.get(e.getTherapistId())[1]++;
        }
        List<Map<String, Object>> result = new ArrayList<>();
        agg.forEach((tid, arr) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("therapistId", tid);
            m.put("therapistName", users.get(tid));
            m.put("manual", arr[0]);
            m.put("device", arr[1]);
            m.put("total", arr[0] + arr[1]);
            result.add(m);
        });
        result.sort((a, b) -> (int) b.get("total") - (int) a.get("total"));
        return result;
    }

    /** 治疗项目分布 */
    public List<Map<String, Object>> itemStat(LocalDate start, LocalDate end) {
        List<TreatExecution> execs = executionMapper.selectList(Wrappers.<TreatExecution>lambdaQuery()
                .eq(TreatExecution::getExecStatus, "DONE")
                .apply(start != null, "date(execute_time) >= {0}", start)
                .apply(end != null, "date(execute_time) <= {0}", end));
        Map<Long, TreatItem> items = itemMapper.selectList(null).stream()
                .collect(Collectors.toMap(TreatItem::getId, i -> i, (a, b) -> a));
        Map<String, Integer> agg = new LinkedHashMap<>();
        for (TreatExecution e : execs) {
            TreatItem it = items.get(e.getItemId());
            String name = it == null ? "未知" : it.getItemName();
            agg.merge(name, 1, Integer::sum);
        }
        return agg.entrySet().stream().map(en -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", en.getKey());
            m.put("value", en.getValue());
            return m;
        }).collect(Collectors.toList());
    }

    /** 近 n 天执行趋势 */
    public Map<String, Object> trend(int days) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(days - 1L);
        List<TreatExecution> execs = executionMapper.selectList(Wrappers.<TreatExecution>lambdaQuery()
                .eq(TreatExecution::getExecStatus, "DONE")
                .apply("date(execute_time) >= {0}", start));
        Map<String, Long> byDate = execs.stream()
                .filter(e -> e.getExecuteTime() != null)
                .collect(Collectors.groupingBy(e -> e.getExecuteTime().toLocalDate().toString(),
                        LinkedHashMap::new, Collectors.counting()));
        List<String> dates = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            String d = start.plusDays(i).toString();
            dates.add(d);
            counts.add(byDate.getOrDefault(d, 0L));
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("dates", dates);
        m.put("counts", counts);
        return m;
    }
}
