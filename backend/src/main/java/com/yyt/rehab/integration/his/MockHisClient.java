package com.yyt.rehab.integration.his;

import com.yyt.rehab.integration.his.dto.HisChargeResult;
import com.yyt.rehab.integration.his.dto.HisOrderDTO;
import com.yyt.rehab.integration.his.dto.HisPatientDTO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 模拟 HIS。返回固定的"HIS当前状态"数据集(含种子之外的新增患者/医嘱),
 * 用于演示数据对接与实时同步、消除信息孤岛。
 */
@Component
public class MockHisClient implements HisClient {

    private final AtomicInteger orderSeq = new AtomicInteger(1000);

    @Override
    public List<HisPatientDTO> fetchPatients() {
        List<HisPatientDTO> list = new ArrayList<>();
        list.add(patient("HIS-P0001", "ZY20260001", "陈建国", "男", 62, 2L, "01-12", "脑梗死恢复期(右侧偏瘫)", "STROKE", "INPATIENT", 3L));
        list.add(patient("HIS-P0002", "ZY20260002", "刘秀兰", "女", 58, 2L, "01-15", "脑出血恢复期(左侧偏瘫)", "STROKE", "INPATIENT", 3L));
        list.add(patient("HIS-P0003", "ZY20260003", "王援朝", "男", 45, 3L, "02-03", "颈髓损伤(不全瘫)", "SCI", "INPATIENT", 4L));
        list.add(patient("HIS-P0004", "ZY20260004", "张丽娟", "女", 34, 4L, "03-08", "颅脑损伤术后(言语障碍)", "TBI", "INPATIENT", 5L));
        list.add(patient("HIS-P0005", "MZ20260005", "赵明", "男", 28, 2L, "-", "右膝关节术后", "FRACTURE", "OUTPATIENT", 3L));
        // HIS 侧新增患者(演示同步带入)
        list.add(patient("HIS-P0006", "ZY20260006", "孙桂芳", "女", 67, 2L, "01-18", "脑卒中恢复期", "STROKE", "INPATIENT", 3L));
        list.add(patient("HIS-P0007", "HZ20260007", "周国强", "男", 52, 3L, "外-呼吸科", "重症肺炎康复(会诊)", "OTHER", "CONSULT", 4L));
        return list;
    }

    @Override
    public List<HisOrderDTO> fetchOrders() {
        List<HisOrderDTO> list = new ArrayList<>();
        // 与种子一致的本科医嘱(幂等同步) + HIS 侧新增
        list.add(order("O-0001", "HIS-P0001", "LONG", "偏瘫肢体综合训练", "HIS-PT001", 20, 3, "INPATIENT", "TREAT"));
        list.add(order("O-0002", "HIS-P0001", "LONG", "中频脉冲电治疗", "HIS-PHY001", 15, 2, "INPATIENT", "TREAT"));
        list.add(order("O-0006", "HIS-P0003", "LONG", "作业疗法训练", "HIS-OT001", 30, 5, "INPATIENT", "TREAT"));
        list.add(order("O-0008", "HIS-P0004", "LONG", "言语训练", "HIS-ST001", 30, 2, "INPATIENT", "TREAT"));
        // 新增患者的医嘱
        list.add(order("O-0101", "HIS-P0006", "LONG", "偏瘫肢体综合训练", "HIS-PT001", 20, 0, "INPATIENT", "TREAT"));
        list.add(order("O-0102", "HIS-P0006", "LONG", "平衡功能训练", "HIS-PT003", 20, 0, "INPATIENT", "TREAT"));
        list.add(order("O-0103", "HIS-P0007", "TEMP", "气压治疗", "HIS-PHY003", 1, 0, "CONSULT", "TREAT"));
        return list;
    }

    @Override
    public HisChargeResult pushCharge(String hisPatientId, String hisCode, BigDecimal amount, int times, boolean refund) {
        // 模拟 HIS 收费接口: 约 80% 成功, 其余返回可溯源的失败原因(6.7)
        int r = ThreadLocalRandom.current().nextInt(100);
        if (r < 80) {
            return HisChargeResult.ok("HIS-ACK-" + System.currentTimeMillis());
        }
        String[] reasons = {
                "患者医保额度不足",
                "HIS收费项目未匹配(编码:" + hisCode + ")",
                "患者账户余额不足",
                "HIS接口超时",
                "该项目当日已达医保限次"
        };
        return HisChargeResult.fail(reasons[r % reasons.length]);
    }

    @Override
    public String createOrder(HisOrderDTO order) {
        return "O-REV-" + orderSeq.incrementAndGet();
    }

    private HisPatientDTO patient(String hid, String no, String name, String gender, int age, Long deptId,
                                  String bed, String diag, String disease, String source, Long charge) {
        HisPatientDTO p = new HisPatientDTO();
        p.setHisPatientId(hid);
        p.setPatientNo(no);
        p.setName(name);
        p.setGender(gender);
        p.setAge(age);
        p.setDeptId(deptId);
        p.setBedNo(bed);
        p.setDiagnosis(diag);
        p.setDiseaseType(disease);
        p.setSource(source);
        p.setAdmitTime(LocalDateTime.now().minusDays(age % 7 + 1));
        p.setStatus("IN_HOSPITAL");
        p.setMainChargeId(charge);
        return p;
    }

    private HisOrderDTO order(String oid, String hpid, String type, String name, String code,
                              int total, int used, String source, String orderClass) {
        HisOrderDTO o = new HisOrderDTO();
        o.setHisOrderId(oid);
        o.setHisPatientId(hpid);
        o.setOrderType(type);
        o.setOrderName(name);
        o.setHisCode(code);
        o.setDosage("1次");
        o.setFreq("qd");
        o.setTotalTimes(total);
        o.setUsedTimes(used);
        o.setDoctorName("孙医生");
        o.setOrderTime(LocalDateTime.now().minusDays(2));
        o.setSource(source);
        o.setOrderClass(orderClass);
        o.setStatus("VALID");
        return o;
    }
}
