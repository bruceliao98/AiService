-- =====================================================================
-- HealthVcan 康复信息平台 V5.0  数据库结构
-- 上海宏康医院  /  南京医养通软件有限公司
-- MySQL 8.0  utf8mb4
-- =====================================================================
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================ 系统/权限 ============================
CREATE TABLE IF NOT EXISTS sys_dept (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    dept_name   VARCHAR(100) NOT NULL COMMENT '科室/治疗组名称',
    dept_type   VARCHAR(20)  DEFAULT 'DEPT' COMMENT 'DEPT科室/GROUP治疗组',
    parent_id   BIGINT       DEFAULT 0 COMMENT '上级',
    sort        INT          DEFAULT 0,
    status      TINYINT      DEFAULT 1 COMMENT '1启用0停用',
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室/治疗组';

CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    username    VARCHAR(50)  NOT NULL COMMENT '登录名',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt密码',
    real_name   VARCHAR(50)  NOT NULL COMMENT '姓名',
    user_type   VARCHAR(20)  DEFAULT 'THERAPIST' COMMENT 'ADMIN/THERAPIST_LEADER/THERAPIST/DOCTOR/NURSE',
    title       VARCHAR(50)  COMMENT '职称',
    dept_id     BIGINT       COMMENT '所属科室/治疗组',
    phone       VARCHAR(20),
    avatar      VARCHAR(255),
    status      TINYINT      DEFAULT 1,
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

CREATE TABLE IF NOT EXISTS sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    role_code   VARCHAR(50)  NOT NULL,
    role_name   VARCHAR(50)  NOT NULL,
    remark      VARCHAR(255),
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色';

CREATE TABLE IF NOT EXISTS sys_user_role (
    id      BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色';

CREATE TABLE IF NOT EXISTS sys_dict (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    dict_type   VARCHAR(50)  NOT NULL COMMENT '字典类型',
    dict_code   VARCHAR(50)  NOT NULL COMMENT '字典编码',
    dict_label  VARCHAR(100) NOT NULL COMMENT '显示名',
    sort        INT          DEFAULT 0,
    status      TINYINT      DEFAULT 1,
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_type (dict_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字典';

-- ============================ 患者 ============================
CREATE TABLE IF NOT EXISTS rehab_patient (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    patient_no    VARCHAR(50)  NOT NULL COMMENT '病历号',
    name          VARCHAR(50)  NOT NULL,
    gender        VARCHAR(10)  COMMENT '男/女',
    age           INT,
    birth_date    DATE,
    dept_id       BIGINT       COMMENT '康复科室/治疗组',
    bed_no        VARCHAR(20)  COMMENT '床号',
    diagnosis     VARCHAR(500) COMMENT '诊断',
    disease_type  VARCHAR(50)  COMMENT '病种',
    source        VARCHAR(20)  DEFAULT 'INPATIENT' COMMENT 'INPATIENT本科/OUTPATIENT门诊/CONSULT会诊/OTHER_WARD外病区',
    admit_time    DATETIME     COMMENT '入院时间',
    discharge_time DATETIME    COMMENT '出院时间',
    status        VARCHAR(20)  DEFAULT 'IN_HOSPITAL' COMMENT 'IN_HOSPITAL在院/DISCHARGED出院',
    main_charge_id BIGINT      COMMENT '主要负责人(治疗师)',
    his_patient_id VARCHAR(50) COMMENT 'HIS患者ID',
    sync_time     DATETIME     COMMENT '最近同步时间',
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_patient_no (patient_no),
    KEY idx_name (name),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='康复患者';

CREATE TABLE IF NOT EXISTS patient_assignment (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    patient_id  BIGINT NOT NULL,
    therapist_id BIGINT NOT NULL,
    role_type   VARCHAR(30) COMMENT 'MAIN主要负责人/GROUP_LEADER治疗组负责人/FIRST_DIAG首诊治疗师/BED_MANAGER管床治疗师',
    treat_group VARCHAR(50) COMMENT '治疗组',
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_patient (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者负责人分配';

-- ============================ 查房 (1.7) ============================
CREATE TABLE IF NOT EXISTS ward_round (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    round_no    VARCHAR(50)  COMMENT '查房单号',
    round_date  DATE         NOT NULL,
    dept_id     BIGINT,
    leader_id   BIGINT       COMMENT '查房负责人',
    title       VARCHAR(100) COMMENT '查房主题',
    status      VARCHAR(20)  DEFAULT 'PLAN' COMMENT 'PLAN计划/DOING进行中/DONE已完成',
    remark      VARCHAR(500),
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='查房计划';

CREATE TABLE IF NOT EXISTS ward_round_detail (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    round_id    BIGINT NOT NULL,
    patient_id  BIGINT NOT NULL,
    seq         INT    DEFAULT 0 COMMENT '查房顺序',
    round_record TEXT  COMMENT '查房记录',
    finished    TINYINT DEFAULT 0,
    finish_time DATETIME,
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_round (round_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='查房明细';

-- ============================ 治疗项目字典 ============================
CREATE TABLE IF NOT EXISTS treat_item (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    item_code   VARCHAR(50)  NOT NULL,
    item_name   VARCHAR(100) NOT NULL,
    category    VARCHAR(50)  COMMENT '类别:PT/OT/ST/物理因子...',
    is_manual   TINYINT      DEFAULT 1 COMMENT '1手工0非手工(器械)',
    std_minutes INT          DEFAULT 30 COMMENT '标准时长(分钟)',
    price       DECIMAL(10,2) DEFAULT 0 COMMENT '单价',
    his_code    VARCHAR(50)  COMMENT 'HIS收费编码',
    status      TINYINT      DEFAULT 1,
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_item_code (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='治疗项目字典';

-- ============================ 医嘱 ============================
CREATE TABLE IF NOT EXISTS his_order (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    his_order_id VARCHAR(50) COMMENT 'HIS医嘱ID',
    patient_id   BIGINT NOT NULL,
    order_type   VARCHAR(20) DEFAULT 'LONG' COMMENT 'LONG长嘱/TEMP临嘱',
    order_name   VARCHAR(200) NOT NULL,
    his_code     VARCHAR(50)  COMMENT 'HIS项目编码',
    dosage       VARCHAR(50)  COMMENT '剂量',
    freq         VARCHAR(50)  COMMENT '频次',
    total_times  INT          DEFAULT 0 COMMENT '总次数',
    used_times   INT          DEFAULT 0 COMMENT '已使用次数',
    doctor_name  VARCHAR(50)  COMMENT '开嘱医生',
    order_time   DATETIME     COMMENT '开嘱时间',
    source       VARCHAR(20)  DEFAULT 'INPATIENT' COMMENT '来源',
    order_class  VARCHAR(20)  DEFAULT 'TREAT' COMMENT 'TREAT治疗医嘱/ASSESS评定医嘱',
    status       VARCHAR(20)  DEFAULT 'VALID' COMMENT 'VALID有效/STOP停止/CANCEL作废',
    matched      TINYINT      DEFAULT 0 COMMENT '是否已匹配治疗项目',
    remark       VARCHAR(500) COMMENT '医嘱备注(同步治疗说明)',
    sync_time    DATETIME,
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_patient (patient_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='康复医嘱';

CREATE TABLE IF NOT EXISTS order_item_rule (
    id        BIGINT NOT NULL AUTO_INCREMENT,
    his_code  VARCHAR(50) NOT NULL COMMENT 'HIS医嘱编码',
    item_id   BIGINT NOT NULL COMMENT '匹配的治疗项目',
    times     INT DEFAULT 1 COMMENT '一条医嘱对应项目次数',
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_his_code (his_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医嘱-治疗项目匹配规则';

CREATE TABLE IF NOT EXISTS order_item_match (
    id        BIGINT NOT NULL AUTO_INCREMENT,
    order_id  BIGINT NOT NULL,
    item_id   BIGINT NOT NULL,
    times     INT DEFAULT 1,
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医嘱匹配结果';

-- ============================ 评定/量表 ============================
CREATE TABLE IF NOT EXISTS assess_scale (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    scale_code  VARCHAR(50)  NOT NULL,
    scale_name  VARCHAR(150) NOT NULL,
    category    VARCHAR(50)  COMMENT '成人/儿童/...',
    scale_type  VARCHAR(20)  DEFAULT 'SCORE' COMMENT 'SCORE评分量表/ADL/CUSTOM',
    total_score DECIMAL(10,2) COMMENT '满分',
    pinned      TINYINT      DEFAULT 0 COMMENT '置顶',
    version     VARCHAR(20)  DEFAULT 'v1',
    status      TINYINT      DEFAULT 1,
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_scale_code (scale_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评定量表';

CREATE TABLE IF NOT EXISTS assess_scale_item (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    scale_id     BIGINT NOT NULL,
    item_code    VARCHAR(50),
    item_name    VARCHAR(200) NOT NULL,
    seq          INT DEFAULT 0,
    max_score    DECIMAL(10,2) DEFAULT 0,
    options_json TEXT COMMENT '选项[{label,score}]',
    adl_difficulty DECIMAL(10,2) COMMENT 'ADL条目难度值(3.4)',
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_scale (scale_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='量表条目';

CREATE TABLE IF NOT EXISTS assess_record (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    patient_id  BIGINT NOT NULL,
    scale_id    BIGINT NOT NULL,
    scale_name  VARCHAR(150),
    stage       VARCHAR(20) COMMENT 'ADMIT入院/MID中期/DISCHARGE出院',
    total_score DECIMAL(10,2) COMMENT '总分',
    ability_value DECIMAL(10,2) COMMENT 'ADL能力值(3.4)',
    conclusion  VARCHAR(500),
    assessor_id BIGINT,
    assessor_name VARCHAR(50),
    assess_time DATETIME,
    status      VARCHAR(20) DEFAULT 'DRAFT' COMMENT 'DRAFT草稿/SUBMIT已提交/SIGNED已签名',
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_patient (patient_id),
    KEY idx_scale (scale_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评估记录';

CREATE TABLE IF NOT EXISTS assess_record_detail (
    id            BIGINT NOT NULL AUTO_INCREMENT,
    record_id     BIGINT NOT NULL,
    scale_item_id BIGINT NOT NULL,
    item_name     VARCHAR(200),
    score         DECIMAL(10,2),
    option_label  VARCHAR(100),
    difficulty    DECIMAL(10,2) COMMENT '该条目ADL难度值快照',
    remark        VARCHAR(255),
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_record (record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评估明细';

-- ============================ 治疗室/排班 ============================
CREATE TABLE IF NOT EXISTS treat_room (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    room_code   VARCHAR(50) NOT NULL,
    room_name   VARCHAR(100) NOT NULL,
    dept_id     BIGINT,
    capacity    INT DEFAULT 1 COMMENT '容量',
    status      TINYINT DEFAULT 1,
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_room_code (room_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='治疗室';

CREATE TABLE IF NOT EXISTS treat_schedule (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    patient_id   BIGINT NOT NULL,
    therapist_id BIGINT NOT NULL,
    room_id      BIGINT,
    item_id      BIGINT NOT NULL,
    order_id     BIGINT COMMENT '来源医嘱',
    order_type   VARCHAR(20) DEFAULT 'LONG' COMMENT '长嘱/临嘱',
    schedule_date DATE NOT NULL,
    start_time   VARCHAR(5) COMMENT 'HH:mm',
    end_time     VARCHAR(5),
    duration     INT DEFAULT 30 COMMENT '时长(分钟)',
    simple_period VARCHAR(10) COMMENT 'AM上午/PM下午(简化排程)',
    treat_desc   VARCHAR(500) COMMENT '治疗说明',
    status       VARCHAR(20) DEFAULT 'SCHEDULED' COMMENT 'SCHEDULED已排/EXECUTED已执行/CANCELED取消',
    is_manual    TINYINT COMMENT '手工/非手工快照',
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_date (schedule_date),
    KEY idx_therapist (therapist_id),
    KEY idx_patient (patient_id),
    KEY idx_room (room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='治疗排程';

-- ============================ 执行 ============================
CREATE TABLE IF NOT EXISTS treat_execution (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    schedule_id  BIGINT NOT NULL,
    patient_id   BIGINT NOT NULL,
    therapist_id BIGINT NOT NULL COMMENT '实际执行人',
    item_id      BIGINT NOT NULL,
    execute_time DATETIME,
    exec_status  VARCHAR(20) DEFAULT 'DONE' COMMENT 'DONE已做/UNDONE未做',
    treat_record TEXT COMMENT '治疗记录',
    split_count  INT DEFAULT 1 COMMENT '拆分人数(多人平分)',
    group_type   VARCHAR(20) COMMENT 'ROTATE轮组/SAME同组/DUTY值班',
    next_action  VARCHAR(20) COMMENT 'END结束/STAY转本科/TRANSFER转他科',
    patient_sign TINYINT DEFAULT 0 COMMENT '患者签字',
    remark       VARCHAR(500),
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_schedule (schedule_id),
    KEY idx_patient (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='治疗执行';

-- ============================ 费用 ============================
CREATE TABLE IF NOT EXISTS fee_record (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    patient_id   BIGINT NOT NULL,
    execution_id BIGINT,
    item_id      BIGINT NOT NULL,
    item_name    VARCHAR(100),
    times        INT DEFAULT 1,
    amount       DECIMAL(10,2) DEFAULT 0,
    fee_type     VARCHAR(20) DEFAULT 'CHARGE' COMMENT 'CHARGE计费/REFUND退费',
    refund_count INT DEFAULT 0 COMMENT '退费次数',
    refund_remark VARCHAR(255) COMMENT '退费备注',
    push_status  VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING待推送/SUCCESS成功/FAIL失败',
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_patient (patient_id),
    KEY idx_push (push_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='治疗费用';

CREATE TABLE IF NOT EXISTS fee_push_log (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    fee_record_id BIGINT NOT NULL,
    patient_id   BIGINT,
    push_type    VARCHAR(20) COMMENT 'CHARGE/REFUND',
    push_status  VARCHAR(20) COMMENT 'SUCCESS/FAIL',
    fail_reason  VARCHAR(500) COMMENT '失败原因(6.7溯源)',
    his_response VARCHAR(500),
    push_time    DATETIME,
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_fee (fee_record_id),
    KEY idx_status (push_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='费用推送日志';

-- ============================ 电子文书 ============================
CREATE TABLE IF NOT EXISTS rehab_document (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    patient_id  BIGINT NOT NULL,
    doc_type    VARCHAR(30) COMMENT 'TREAT_RECORD治疗记录/INSURANCE医保文书/...',
    title       VARCHAR(150),
    stage       VARCHAR(20),
    content_json TEXT COMMENT '结构化内容',
    render_html  MEDIUMTEXT COMMENT '渲染HTML',
    therapist_id BIGINT,
    status      VARCHAR(20) DEFAULT 'DRAFT' COMMENT 'DRAFT草稿/SIGNED已签名/ARCHIVED归档',
    signer      VARCHAR(50),
    sign_time   DATETIME,
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_patient (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='康复电子文书';

-- ============================ 医保 ============================
CREATE TABLE IF NOT EXISTS insurance_limit (
    id            BIGINT NOT NULL AUTO_INCREMENT,
    item_code     VARCHAR(50) COMMENT '治疗项目编码',
    item_name     VARCHAR(100),
    insurance_date DATE COMMENT '医保起始日期',
    limit_amount  DECIMAL(10,2) COMMENT '限额',
    limit_times   INT COMMENT '限次',
    is_self_pay   TINYINT DEFAULT 0 COMMENT '是否自费',
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_item (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医保限额';

-- ============================ 门诊/会诊 ============================
CREATE TABLE IF NOT EXISTS rehab_appointment (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    patient_id   BIGINT NOT NULL,
    therapist_id BIGINT,
    item_id      BIGINT,
    appoint_date DATE,
    appoint_time VARCHAR(5),
    status       VARCHAR(20) DEFAULT 'BOOKED' COMMENT 'BOOKED已预约/ARRIVED已到/DONE完成/CANCEL取消',
    remark       VARCHAR(255),
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_patient (patient_id),
    KEY idx_date (appoint_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门诊预约';

CREATE TABLE IF NOT EXISTS rehab_consultation (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    patient_id   BIGINT NOT NULL,
    from_dept_id BIGINT COMMENT '申请科室',
    from_dept_name VARCHAR(100),
    to_dept_id   BIGINT COMMENT '康复科',
    apply_reason VARCHAR(500),
    apply_time   DATETIME,
    assigned_therapist_id BIGINT COMMENT '分配治疗师',
    status       VARCHAR(20) DEFAULT 'APPLY' COMMENT 'APPLY申请/ASSIGNED已分配/DOING治疗中/DONE完成',
    create_time DATETIME, create_by BIGINT, update_time DATETIME, update_by BIGINT,
    deleted     TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_patient (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会诊';

SET FOREIGN_KEY_CHECKS = 1;
