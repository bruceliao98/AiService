package com.yyt.rehab.module.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yyt.rehab.common.exception.BizException;
import com.yyt.rehab.module.order.entity.HisOrder;
import com.yyt.rehab.module.order.entity.OrderItemMatch;
import com.yyt.rehab.module.order.entity.OrderItemRule;
import com.yyt.rehab.module.order.entity.TreatItem;
import com.yyt.rehab.module.order.mapper.HisOrderMapper;
import com.yyt.rehab.module.order.mapper.OrderItemMatchMapper;
import com.yyt.rehab.module.order.mapper.OrderItemRuleMapper;
import com.yyt.rehab.module.order.mapper.TreatItemMapper;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.mapper.RehabPatientMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 康复医嘱管理。包含 2.2 医嘱→治疗项目匹配、2.5 长嘱/临嘱汇总、2.6/2.7 医嘱查询统计。
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final HisOrderMapper orderMapper;
    private final TreatItemMapper itemMapper;
    private final OrderItemRuleMapper ruleMapper;
    private final OrderItemMatchMapper matchMapper;
    private final RehabPatientMapper patientMapper;

    public Page<HisOrder> page(Integer current, Integer size, Long patientId, String orderType,
                               String orderClass, String status, Integer matched, String keyword) {
        LambdaQueryWrapper<HisOrder> qw = Wrappers.<HisOrder>lambdaQuery()
                .eq(patientId != null, HisOrder::getPatientId, patientId)
                .eq(StringUtils.hasText(orderType), HisOrder::getOrderType, orderType)
                .eq(StringUtils.hasText(orderClass), HisOrder::getOrderClass, orderClass)
                .eq(StringUtils.hasText(status), HisOrder::getStatus, status)
                .eq(matched != null, HisOrder::getMatched, matched)
                .like(StringUtils.hasText(keyword), HisOrder::getOrderName, keyword)
                .orderByDesc(HisOrder::getOrderTime);
        Page<HisOrder> page = orderMapper.selectPage(new Page<>(current, size), qw);
        enrich(page.getRecords());
        return page;
    }

    private void enrich(List<HisOrder> orders) {
        if (orders.isEmpty()) return;
        Map<Long, RehabPatient> pm = patientMapper.selectBatchIds(
                        orders.stream().map(HisOrder::getPatientId).filter(java.util.Objects::nonNull).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(RehabPatient::getId, p -> p, (a, b) -> a));
        for (HisOrder o : orders) {
            RehabPatient p = pm.get(o.getPatientId());
            if (p != null) {
                o.setPatientName(p.getName());
                o.setPatientNo(p.getPatientNo());
            }
            o.setMatchedItems(matchedItems(o.getId()));
        }
    }

    public List<OrderItemMatch> matchedItems(Long orderId) {
        List<OrderItemMatch> list = matchMapper.selectList(Wrappers.<OrderItemMatch>lambdaQuery()
                .eq(OrderItemMatch::getOrderId, orderId));
        for (OrderItemMatch m : list) {
            TreatItem it = itemMapper.selectById(m.getItemId());
            if (it != null) {
                m.setItemName(it.getItemName());
                m.setIsManual(it.getIsManual());
                m.setPrice(it.getPrice());
            }
        }
        return list;
    }

    /** 2.2 / 2.5: 根据本院规则将医嘱匹配为治疗项目 */
    @Transactional(rollbackFor = Exception.class)
    public int match(Long orderId) {
        HisOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new BizException("医嘱不存在");
        // 清除旧匹配
        matchMapper.delete(Wrappers.<OrderItemMatch>lambdaQuery().eq(OrderItemMatch::getOrderId, orderId));
        List<OrderItemRule> rules = ruleMapper.selectList(Wrappers.<OrderItemRule>lambdaQuery()
                .eq(OrderItemRule::getHisCode, order.getHisCode()));
        if (rules.isEmpty()) {
            // 回退: 按名称匹配同名治疗项目
            TreatItem byName = itemMapper.selectOne(Wrappers.<TreatItem>lambdaQuery()
                    .eq(TreatItem::getItemName, order.getOrderName()).last("limit 1"));
            if (byName != null) {
                insertMatch(orderId, byName.getId(), 1);
            } else {
                order.setMatched(0);
                orderMapper.updateById(order);
                return 0;
            }
        } else {
            for (OrderItemRule rule : rules) {
                insertMatch(orderId, rule.getItemId(), rule.getTimes() == null ? 1 : rule.getTimes());
            }
        }
        order.setMatched(1);
        orderMapper.updateById(order);
        return 1;
    }

    private void insertMatch(Long orderId, Long itemId, Integer times) {
        OrderItemMatch m = new OrderItemMatch();
        m.setOrderId(orderId);
        m.setItemId(itemId);
        m.setTimes(times);
        matchMapper.insert(m);
    }

    /** 批量匹配某患者所有未匹配的有效治疗医嘱 */
    @Transactional(rollbackFor = Exception.class)
    public int matchAll(Long patientId) {
        List<HisOrder> orders = orderMapper.selectList(Wrappers.<HisOrder>lambdaQuery()
                .eq(patientId != null, HisOrder::getPatientId, patientId)
                .eq(HisOrder::getOrderClass, "TREAT")
                .eq(HisOrder::getStatus, "VALID")
                .eq(HisOrder::getMatched, 0));
        int n = 0;
        for (HisOrder o : orders) {
            n += match(o.getId());
        }
        return n;
    }

    /** 2.5 / 2.6: 按患者汇总长嘱/临嘱(已匹配为治疗项目), 供排程界面使用 */
    public Map<String, List<HisOrder>> patientSchedulable(Long patientId) {
        List<HisOrder> orders = orderMapper.selectList(Wrappers.<HisOrder>lambdaQuery()
                .eq(HisOrder::getPatientId, patientId)
                .eq(HisOrder::getOrderClass, "TREAT")
                .eq(HisOrder::getStatus, "VALID")
                .orderByDesc(HisOrder::getOrderType));
        enrich(orders);
        Map<String, List<HisOrder>> result = new LinkedHashMap<>();
        result.put("LONG", orders.stream().filter(o -> "LONG".equals(o.getOrderType())).collect(Collectors.toList()));
        result.put("TEMP", orders.stream().filter(o -> "TEMP".equals(o.getOrderType())).collect(Collectors.toList()));
        return result;
    }

    /** 2.3 / 2.4: 未匹配/变更提醒清单 */
    public List<HisOrder> unmatched() {
        List<HisOrder> list = orderMapper.selectList(Wrappers.<HisOrder>lambdaQuery()
                .eq(HisOrder::getOrderClass, "TREAT")
                .eq(HisOrder::getStatus, "VALID")
                .eq(HisOrder::getMatched, 0)
                .orderByDesc(HisOrder::getSyncTime));
        enrich(list);
        return list;
    }

    public List<TreatItem> items() {
        return itemMapper.selectList(Wrappers.<TreatItem>lambdaQuery()
                .eq(TreatItem::getStatus, 1).orderByAsc(TreatItem::getCategory));
    }

    public Map<String, Object> stat() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("total", orderMapper.selectCount(Wrappers.<HisOrder>lambdaQuery().eq(HisOrder::getStatus, "VALID")));
        m.put("unmatched", orderMapper.selectCount(Wrappers.<HisOrder>lambdaQuery()
                .eq(HisOrder::getOrderClass, "TREAT").eq(HisOrder::getStatus, "VALID").eq(HisOrder::getMatched, 0)));
        m.put("long", orderMapper.selectCount(Wrappers.<HisOrder>lambdaQuery()
                .eq(HisOrder::getStatus, "VALID").eq(HisOrder::getOrderType, "LONG")));
        m.put("temp", orderMapper.selectCount(Wrappers.<HisOrder>lambdaQuery()
                .eq(HisOrder::getStatus, "VALID").eq(HisOrder::getOrderType, "TEMP")));
        return m;
    }
}
