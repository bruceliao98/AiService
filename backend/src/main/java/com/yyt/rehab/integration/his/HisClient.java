package com.yyt.rehab.integration.his;

import com.yyt.rehab.integration.his.dto.HisChargeResult;
import com.yyt.rehab.integration.his.dto.HisOrderDTO;
import com.yyt.rehab.integration.his.dto.HisPatientDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * HIS 对接抽象层。真实环境通过 HL7 / 集成平台 / WebService 实现,
 * 当前提供 MockHisClient 模拟实现以支持独立演示。
 */
public interface HisClient {

    /** 拉取康复相关患者(本科/门诊/外病区/会诊) */
    List<HisPatientDTO> fetchPatients();

    /** 拉取康复治疗/评定医嘱(长嘱/临嘱) */
    List<HisOrderDTO> fetchOrders();

    /** 向 HIS 推送收费(计费/退费) */
    HisChargeResult pushCharge(String hisPatientId, String hisCode, BigDecimal amount, int times, boolean refund);

    /** 反向生成 HIS 医嘱(2.10 医生在康复系统创建治疗项目) */
    String createOrder(HisOrderDTO order);
}
