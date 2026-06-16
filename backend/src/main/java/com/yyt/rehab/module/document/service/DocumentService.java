package com.yyt.rehab.module.document.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yyt.rehab.common.exception.BizException;
import com.yyt.rehab.common.security.LoginUser;
import com.yyt.rehab.common.security.SecurityUtils;
import com.yyt.rehab.module.document.entity.RehabDocument;
import com.yyt.rehab.module.document.mapper.RehabDocumentMapper;
import com.yyt.rehab.module.execution.entity.TreatExecution;
import com.yyt.rehab.module.execution.mapper.TreatExecutionMapper;
import com.yyt.rehab.module.order.entity.TreatItem;
import com.yyt.rehab.module.order.mapper.TreatItemMapper;
import com.yyt.rehab.module.patient.entity.RehabPatient;
import com.yyt.rehab.module.patient.mapper.RehabPatientMapper;
import com.yyt.rehab.module.system.service.RefDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 康复电子文书 (7.x)。7.1 自动生成结构化治疗记录, 转为符合医保规范的康复电子文书。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final RehabDocumentMapper docMapper;
    private final TreatExecutionMapper executionMapper;
    private final TreatItemMapper itemMapper;
    private final RehabPatientMapper patientMapper;
    private final RefDataService refDataService;
    private final ObjectMapper objectMapper;

    /** 7.1: 从治疗执行自动生成结构化治疗记录 + 医保规范文书 */
    public Long generate(Long patientId, String stage) {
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
            row.put("date", e.getExecuteTime() == null ? "" : e.getExecuteTime().format(DT));
            row.put("itemName", it == null ? "" : it.getItemName());
            row.put("times", 1);
            row.put("minutes", it == null ? "" : it.getStdMinutes());
            row.put("therapist", users.get(e.getTherapistId()));
            row.put("record", e.getTreatRecord() == null ? "" : e.getTreatRecord());
            rows.add(row);
        }

        Map<String, Object> content = new LinkedHashMap<>();
        content.put("patientNo", p.getPatientNo());
        content.put("name", p.getName());
        content.put("diagnosis", p.getDiagnosis());
        content.put("stage", stage);
        content.put("rows", rows);

        RehabDocument doc = new RehabDocument();
        doc.setPatientId(patientId);
        doc.setDocType("INSURANCE");
        doc.setTitle(p.getName() + " 康复治疗记录(医保)");
        doc.setStage(stage);
        try {
            doc.setContentJson(objectMapper.writeValueAsString(content));
        } catch (Exception ex) {
            log.warn("结构化内容序列化失败", ex);
        }
        doc.setRenderHtml(renderHtml(p, stage, rows));
        LoginUser lu = SecurityUtils.getLoginUser();
        doc.setTherapistId(lu == null ? null : lu.getUserId());
        doc.setStatus("DRAFT");
        docMapper.insert(doc);
        return doc.getId();
    }

    private String renderHtml(RehabPatient p, String stage, List<Map<String, Object>> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='ins-doc'>");
        sb.append("<h2 style='text-align:center'>康复治疗记录单</h2>");
        sb.append("<p>姓名: ").append(p.getName()).append(" &nbsp; 病历号: ").append(p.getPatientNo())
          .append(" &nbsp; 床号: ").append(p.getBedNo() == null ? "" : p.getBedNo()).append("</p>");
        sb.append("<p>诊断: ").append(p.getDiagnosis() == null ? "" : p.getDiagnosis())
          .append(" &nbsp; 阶段: ").append(stageText(stage)).append("</p>");
        sb.append("<table border='1' cellspacing='0' cellpadding='6' style='width:100%;border-collapse:collapse;font-size:13px'>");
        sb.append("<tr style='background:#f2f6fc'><th>治疗时间</th><th>治疗项目</th><th>次数</th><th>治疗时长(分)</th><th>治疗师</th><th>治疗记录/特殊反应</th></tr>");
        for (Map<String, Object> r : rows) {
            sb.append("<tr>")
              .append("<td>").append(r.get("date")).append("</td>")
              .append("<td>").append(r.get("itemName")).append("</td>")
              .append("<td style='text-align:center'>").append(r.get("times")).append("</td>")
              .append("<td style='text-align:center'>").append(r.get("minutes")).append("</td>")
              .append("<td>").append(r.get("therapist") == null ? "" : r.get("therapist")).append("</td>")
              .append("<td>").append(r.get("record")).append("</td>")
              .append("</tr>");
        }
        sb.append("</table>");
        sb.append("<p style='text-align:right;margin-top:20px'>治疗师签名: ________ &nbsp;&nbsp; 日期: ________</p>");
        sb.append("</div>");
        return sb.toString();
    }

    private String stageText(String stage) {
        if ("ADMIT".equals(stage)) return "入院";
        if ("MID".equals(stage)) return "中期";
        if ("DISCHARGE".equals(stage)) return "出院";
        return stage == null ? "" : stage;
    }

    public Page<RehabDocument> page(Integer current, Integer size, Long patientId, String docType, String status) {
        Page<RehabDocument> page = docMapper.selectPage(new Page<>(current, size),
                Wrappers.<RehabDocument>lambdaQuery()
                        .eq(patientId != null, RehabDocument::getPatientId, patientId)
                        .eq(StringUtils.hasText(docType), RehabDocument::getDocType, docType)
                        .eq(StringUtils.hasText(status), RehabDocument::getStatus, status)
                        .orderByDesc(RehabDocument::getCreateTime));
        if (!page.getRecords().isEmpty()) {
            Map<Long, String> pm = patientMapper.selectBatchIds(
                            page.getRecords().stream().map(RehabDocument::getPatientId).collect(Collectors.toSet()))
                    .stream().collect(Collectors.toMap(RehabPatient::getId, RehabPatient::getName, (a, b) -> a));
            page.getRecords().forEach(d -> d.setPatientName(pm.get(d.getPatientId())));
        }
        return page;
    }

    public RehabDocument detail(Long id) {
        RehabDocument d = docMapper.selectById(id);
        if (d == null) throw new BizException("文书不存在");
        return d;
    }

    public void sign(Long id) {
        RehabDocument d = docMapper.selectById(id);
        if (d == null) throw new BizException("文书不存在");
        LoginUser lu = SecurityUtils.getLoginUser();
        RehabDocument u = new RehabDocument();
        u.setId(id);
        u.setStatus("SIGNED");
        u.setSigner(lu == null ? null : lu.getRealName());
        u.setSignTime(LocalDateTime.now());
        docMapper.updateById(u);
    }

    public void archive(Long id) {
        RehabDocument u = new RehabDocument();
        u.setId(id);
        u.setStatus("ARCHIVED");
        docMapper.updateById(u);
    }

    public void remove(Long id) {
        docMapper.deleteById(id);
    }
}
