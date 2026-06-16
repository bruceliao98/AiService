package com.yyt.rehab.module.assessment.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yyt.rehab.common.exception.BizException;
import com.yyt.rehab.common.security.SecurityUtils;
import com.yyt.rehab.module.assessment.dto.AdlEvaluationResult;
import com.yyt.rehab.module.assessment.dto.AssessSubmitRequest;
import com.yyt.rehab.module.assessment.entity.AssessRecord;
import com.yyt.rehab.module.assessment.entity.AssessRecordDetail;
import com.yyt.rehab.module.assessment.entity.AssessScale;
import com.yyt.rehab.module.assessment.entity.AssessScaleItem;
import com.yyt.rehab.module.assessment.mapper.AssessRecordDetailMapper;
import com.yyt.rehab.module.assessment.mapper.AssessRecordMapper;
import com.yyt.rehab.module.assessment.mapper.AssessScaleItemMapper;
import com.yyt.rehab.module.assessment.mapper.AssessScaleMapper;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.mapper.RehabPatientMapper;
import com.yyt.rehab.common.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 康复评定 (3.x)。量表电子化、评估记录、多疗程对比, 3.4 ADL 智能评估。
 */
@Service
@RequiredArgsConstructor
public class AssessmentService {

    private static final BigDecimal MASTER_RATIO = new BigDecimal("0.6");
    private static final BigDecimal LADDER_GAP = new BigDecimal("2.0");

    private final AssessScaleMapper scaleMapper;
    private final AssessScaleItemMapper itemMapper;
    private final AssessRecordMapper recordMapper;
    private final AssessRecordDetailMapper detailMapper;
    private final RehabPatientMapper patientMapper;

    public List<AssessScale> scales(String category, String keyword) {
        return scaleMapper.selectList(Wrappers.<AssessScale>lambdaQuery()
                .eq(AssessScale::getStatus, 1)
                .eq(StringUtils.hasText(category), AssessScale::getCategory, category)
                .like(StringUtils.hasText(keyword), AssessScale::getScaleName, keyword)
                .orderByDesc(AssessScale::getPinned).orderByAsc(AssessScale::getId));
    }

    public List<AssessScaleItem> scaleItems(Long scaleId) {
        return itemMapper.selectList(Wrappers.<AssessScaleItem>lambdaQuery()
                .eq(AssessScaleItem::getScaleId, scaleId).orderByAsc(AssessScaleItem::getSeq));
    }

    @Transactional(rollbackFor = Exception.class)
    public Long submit(AssessSubmitRequest req) {
        AssessScale scale = scaleMapper.selectById(req.getScaleId());
        if (scale == null) throw new BizException("量表不存在");
        Map<Long, AssessScaleItem> items = scaleItems(req.getScaleId()).stream()
                .collect(Collectors.toMap(AssessScaleItem::getId, i -> i));

        BigDecimal total = BigDecimal.ZERO;
        for (AssessSubmitRequest.DetailInput d : req.getDetails()) {
            if (d.getScore() != null) total = total.add(d.getScore());
        }

        AssessRecord record = new AssessRecord();
        record.setPatientId(req.getPatientId());
        record.setScaleId(req.getScaleId());
        record.setScaleName(scale.getScaleName());
        record.setStage(req.getStage());
        record.setTotalScore(total);
        record.setConclusion(req.getConclusion());
        record.setAssessTime(LocalDateTime.now());
        record.setStatus("SUBMIT");
        LoginUser lu = SecurityUtils.getLoginUser();
        record.setAssessorId(lu == null ? null : lu.getUserId());
        record.setAssessorName(lu == null ? null : lu.getRealName());
        if ("ADL".equals(scale.getScaleType())) {
            AdlEvaluationResult adl = evaluateAdl(req.getScaleId(), req.getDetails());
            record.setAbilityValue(adl.getAbilityValue());
            if (!StringUtils.hasText(record.getConclusion())) record.setConclusion(adl.getSuggestion());
        }
        recordMapper.insert(record);

        for (AssessSubmitRequest.DetailInput d : req.getDetails()) {
            AssessScaleItem item = items.get(d.getScaleItemId());
            AssessRecordDetail det = new AssessRecordDetail();
            det.setRecordId(record.getId());
            det.setScaleItemId(d.getScaleItemId());
            det.setItemName(item == null ? null : item.getItemName());
            det.setScore(d.getScore());
            det.setOptionLabel(d.getOptionLabel());
            det.setDifficulty(item == null ? null : item.getAdlDifficulty());
            detailMapper.insert(det);
        }
        return record.getId();
    }

    /** 3.4 ADL 智能评估: 计算能力值, 条目难度匹配, 生成阶梯式方案 */
    public AdlEvaluationResult evaluateAdl(Long scaleId, List<AssessSubmitRequest.DetailInput> details) {
        Map<Long, AssessScaleItem> items = scaleItems(scaleId).stream()
                .collect(Collectors.toMap(AssessScaleItem::getId, i -> i));
        AdlEvaluationResult result = new AdlEvaluationResult();
        List<AdlEvaluationResult.ItemAnalysis> analyses = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal ability = BigDecimal.ZERO;

        for (AssessSubmitRequest.DetailInput d : details) {
            AssessScaleItem item = items.get(d.getScaleItemId());
            if (item == null) continue;
            BigDecimal score = d.getScore() == null ? BigDecimal.ZERO : d.getScore();
            total = total.add(score);
            BigDecimal max = item.getMaxScore() == null || item.getMaxScore().signum() == 0
                    ? BigDecimal.ONE : item.getMaxScore();
            double ratio = score.divide(max, 4, RoundingMode.HALF_UP).doubleValue();
            BigDecimal diff = item.getAdlDifficulty() == null ? BigDecimal.ZERO : item.getAdlDifficulty();

            AdlEvaluationResult.ItemAnalysis a = new AdlEvaluationResult.ItemAnalysis();
            a.setScaleItemId(item.getId());
            a.setItemName(item.getItemName());
            a.setScore(score);
            a.setMaxScore(item.getMaxScore());
            a.setDifficulty(diff);
            a.setScoreRatio(ratio);
            analyses.add(a);

            // 能力值 = 患者能基本完成(ratio>=0.6)的条目中的最高难度
            if (ratio >= MASTER_RATIO.doubleValue() && diff.compareTo(ability) > 0) {
                ability = diff;
            }
        }

        BigDecimal ladderCeil = ability.add(LADDER_GAP);
        List<AdlEvaluationResult.ItemAnalysis> targets = new ArrayList<>();
        for (AdlEvaluationResult.ItemAnalysis a : analyses) {
            if (a.getScoreRatio() >= MASTER_RATIO.doubleValue()) {
                a.setStatus("MASTERED");
            } else if (a.getDifficulty().compareTo(ladderCeil) <= 0) {
                a.setStatus("TARGET");
                targets.add(a);
            } else {
                a.setStatus("TOO_HARD");
            }
        }
        targets.sort((x, y) -> x.getDifficulty().compareTo(y.getDifficulty()));

        result.setTotalScore(total);
        result.setAbilityValue(ability);
        result.setLevel(adlLevel(total));
        result.setItems(analyses);
        result.setLadderPlan(targets.stream().map(AdlEvaluationResult.ItemAnalysis::getItemName).collect(Collectors.toList()));
        String plan = targets.isEmpty()
                ? "患者各项基本掌握或暂无适配的进阶训练项,建议维持并巩固现有能力。"
                : "当前能力值 " + ability + "。建议按阶梯顺序优先训练: " + String.join(" → ", result.getLadderPlan());
        result.setSuggestion(plan);
        return result;
    }

    private String adlLevel(BigDecimal total) {
        int t = total.intValue();
        if (t >= 95) return "良(基本自理)";
        if (t >= 60) return "中度依赖";
        if (t >= 40) return "重度依赖";
        return "完全依赖";
    }

    public List<AssessRecord> records(Long patientId, Long scaleId) {
        List<AssessRecord> list = recordMapper.selectList(Wrappers.<AssessRecord>lambdaQuery()
                .eq(patientId != null, AssessRecord::getPatientId, patientId)
                .eq(scaleId != null, AssessRecord::getScaleId, scaleId)
                .orderByDesc(AssessRecord::getAssessTime));
        if (!list.isEmpty()) {
            Map<Long, String> pm = patientMapper.selectBatchIds(
                            list.stream().map(AssessRecord::getPatientId).collect(Collectors.toSet()))
                    .stream().collect(Collectors.toMap(RehabPatient::getId, RehabPatient::getName, (a, b) -> a));
            list.forEach(r -> r.setPatientName(pm.get(r.getPatientId())));
        }
        return list;
    }

    public AssessRecord recordDetail(Long id) {
        AssessRecord r = recordMapper.selectById(id);
        if (r == null) throw new BizException("评估记录不存在");
        r.setDetails(detailMapper.selectList(Wrappers.<AssessRecordDetail>lambdaQuery()
                .eq(AssessRecordDetail::getRecordId, id)));
        return r;
    }

    /** 3.12 多疗程对比 */
    public List<AssessRecord> compare(Long patientId, Long scaleId) {
        return recordMapper.selectList(Wrappers.<AssessRecord>lambdaQuery()
                .eq(AssessRecord::getPatientId, patientId)
                .eq(AssessRecord::getScaleId, scaleId)
                .orderByAsc(AssessRecord::getAssessTime));
    }
}
