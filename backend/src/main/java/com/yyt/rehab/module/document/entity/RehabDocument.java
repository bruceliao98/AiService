package com.yyt.rehab.module.document.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rehab_document")
public class RehabDocument extends BaseEntity {
    private Long patientId;
    private String docType;
    private String title;
    private String stage;
    private String contentJson;
    private String renderHtml;
    private Long therapistId;
    private String status;
    private String signer;
    private LocalDateTime signTime;

    @TableField(exist = false)
    private String patientName;
}
