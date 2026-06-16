package com.yyt.rehab.module.schedule.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yyt.rehab.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("treat_room")
public class TreatRoom extends BaseEntity {
    private String roomCode;
    private String roomName;
    private Long deptId;
    private Integer capacity;
    private Integer status;
}
