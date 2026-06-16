-- =====================================================================
-- HealthVcan 康复信息平台  种子数据
-- 说明: 用户密码初始为明文 123456, 应用启动时由 DataInitializer 自动加密
-- =====================================================================
SET NAMES utf8mb4;

-- ---------------- 科室/治疗组 ----------------
INSERT INTO sys_dept (id, dept_name, dept_type, parent_id, sort) VALUES
 (1,'康复医学科','DEPT',0,1),
 (2,'PT治疗组','GROUP',1,1),
 (3,'OT治疗组','GROUP',1,2),
 (4,'ST言语治疗组','GROUP',1,3),
 (5,'物理因子治疗组','GROUP',1,4);

-- ---------------- 角色 ----------------
INSERT INTO sys_role (id, role_code, role_name, remark) VALUES
 (1,'ADMIN','系统管理员','全部权限'),
 (2,'THERAPIST_LEADER','治疗师长','统一排程/管理'),
 (3,'THERAPIST','治疗师','排程执行评定'),
 (4,'DOCTOR','医生','开嘱/查看');

-- ---------------- 用户(密码明文123456, 启动自动加密) ----------------
INSERT INTO sys_user (id, username, password, real_name, user_type, title, dept_id, phone, status) VALUES
 (1,'admin','123456','系统管理员','ADMIN','-',1,'13900000000',1),
 (2,'zhangll','123456','张组长','THERAPIST_LEADER','主管治疗师',2,'13900000002',1),
 (3,'litherapist','123456','李治疗师','THERAPIST','治疗师',2,'13900000003',1),
 (4,'wangtherapist','123456','王治疗师','THERAPIST','治疗师',3,'13900000004',1),
 (5,'zhaotherapist','123456','赵治疗师','THERAPIST','治疗师',4,'13900000005',1),
 (6,'doctorsun','123456','孙医生','DOCTOR','副主任医师',1,'13900000006',1);

INSERT INTO sys_user_role (user_id, role_id) VALUES
 (1,1),(2,2),(3,3),(4,3),(5,3),(6,4);

-- ---------------- 数据字典 ----------------
INSERT INTO sys_dict (dict_type, dict_code, dict_label, sort) VALUES
 ('disease_type','STROKE','脑卒中',1),
 ('disease_type','SCI','脊髓损伤',2),
 ('disease_type','TBI','颅脑损伤',3),
 ('disease_type','FRACTURE','骨折术后',4),
 ('disease_type','CP','脑瘫',5),
 ('item_category','PT','物理治疗(PT)',1),
 ('item_category','OT','作业治疗(OT)',2),
 ('item_category','ST','言语治疗(ST)',3),
 ('item_category','PHY','物理因子治疗',4);

-- ---------------- 治疗项目字典 ----------------
INSERT INTO treat_item (id, item_code, item_name, category, is_manual, std_minutes, price, his_code, status) VALUES
 (1,'PT001','偏瘫肢体综合训练','PT',1,40,56.00,'HIS-PT001',1),
 (2,'PT002','关节松动训练','PT',1,30,38.00,'HIS-PT002',1),
 (3,'PT003','平衡功能训练','PT',1,30,42.00,'HIS-PT003',1),
 (4,'OT001','作业疗法训练','OT',1,30,45.00,'HIS-OT001',1),
 (5,'OT002','日常生活动作训练(ADL)','OT',1,30,40.00,'HIS-OT002',1),
 (6,'ST001','言语训练','ST',1,30,50.00,'HIS-ST001',1),
 (7,'ST002','吞咽功能训练','ST',1,30,48.00,'HIS-ST002',1),
 (8,'PHY001','中频脉冲电治疗','PHY',0,20,25.00,'HIS-PHY001',1),
 (9,'PHY002','蜡疗','PHY',0,30,30.00,'HIS-PHY002',1),
 (10,'PHY003','气压治疗','PHY',0,30,28.00,'HIS-PHY003',1);

-- ---------------- 治疗室 ----------------
INSERT INTO treat_room (id, room_code, room_name, dept_id, capacity) VALUES
 (1,'ROOM-PT','PT训练大厅',2,8),
 (2,'ROOM-OT','OT作业治疗室',3,6),
 (3,'ROOM-ST','ST言语治疗室',4,4),
 (4,'ROOM-PHY','物理因子治疗室',5,10);

-- ---------------- 医嘱→项目匹配规则 ----------------
INSERT INTO order_item_rule (his_code, item_id, times) VALUES
 ('HIS-PT001',1,1),('HIS-PT002',2,1),('HIS-PT003',3,1),
 ('HIS-OT001',4,1),('HIS-OT002',5,1),
 ('HIS-ST001',6,1),('HIS-ST002',7,1),
 ('HIS-PHY001',8,1),('HIS-PHY002',9,1),('HIS-PHY003',10,1);

-- ---------------- 评定量表 ----------------
INSERT INTO assess_scale (id, scale_code, scale_name, category, scale_type, total_score, pinned, version) VALUES
 (1,'BARTHEL','改良Barthel指数(MBI)','成人','ADL',100,1,'v1'),
 (2,'FMA-U','Fugl-Meyer运动功能评定(上肢)','成人','SCORE',66,1,'v1'),
 (3,'MMSE','简易精神状态检查(MMSE)','成人','SCORE',30,0,'v1'),
 (4,'BERG','Berg平衡量表','成人','SCORE',56,0,'v1'),
 (5,'WISC-CP','儿童粗大运动功能(GMFM简版)','儿童','SCORE',100,0,'v1');

-- Barthel(MBI) 10条目, 含ADL难度值(3.4 ADL智能评估)
INSERT INTO assess_scale_item (scale_id, item_code, item_name, seq, max_score, adl_difficulty, options_json) VALUES
 (1,'B01','进食',1,10,2.1,'[{"label":"完全依赖","score":0},{"label":"需大量帮助","score":2},{"label":"需部分帮助","score":5},{"label":"基本独立","score":8},{"label":"完全独立","score":10}]'),
 (1,'B02','洗澡',2,5,4.5,'[{"label":"依赖","score":0},{"label":"部分帮助","score":1},{"label":"独立","score":5}]'),
 (1,'B03','修饰',3,5,3.0,'[{"label":"依赖","score":0},{"label":"部分帮助","score":3},{"label":"独立","score":5}]'),
 (1,'B04','穿衣',4,10,4.0,'[{"label":"完全依赖","score":0},{"label":"需帮助","score":5},{"label":"独立","score":10}]'),
 (1,'B05','控制大便',5,10,3.5,'[{"label":"失禁","score":0},{"label":"偶尔失禁","score":5},{"label":"能控制","score":10}]'),
 (1,'B06','控制小便',6,10,3.6,'[{"label":"失禁","score":0},{"label":"偶尔失禁","score":5},{"label":"能控制","score":10}]'),
 (1,'B07','如厕',7,10,4.2,'[{"label":"完全依赖","score":0},{"label":"需帮助","score":5},{"label":"独立","score":10}]'),
 (1,'B08','床椅转移',8,15,6.0,'[{"label":"完全依赖","score":0},{"label":"大量帮助","score":5},{"label":"少量帮助","score":10},{"label":"独立","score":15}]'),
 (1,'B09','平地行走',9,15,6.5,'[{"label":"不能","score":0},{"label":"需轮椅","score":5},{"label":"需帮助","score":10},{"label":"独立","score":15}]'),
 (1,'B10','上下楼梯',10,10,7.0,'[{"label":"不能","score":0},{"label":"需帮助","score":5},{"label":"独立","score":10}]');

-- ---------------- 医保限额 ----------------
INSERT INTO insurance_limit (item_code, item_name, insurance_date, limit_amount, limit_times, is_self_pay) VALUES
 ('PT001','偏瘫肢体综合训练','2026-01-01',NULL,48,0),
 ('OT001','作业疗法训练','2026-01-01',NULL,48,0),
 ('ST001','言语训练','2026-01-01',NULL,30,0),
 ('PHY002','蜡疗','2026-01-01',NULL,20,1);

-- ---------------- 患者(部分初始, 其余由MockHIS同步) ----------------
INSERT INTO rehab_patient (id, patient_no, name, gender, age, dept_id, bed_no, diagnosis, disease_type, source, admit_time, status, main_charge_id, his_patient_id) VALUES
 (1,'ZY20260001','陈建国','男',62,2,'01-12','脑梗死恢复期(右侧偏瘫)','STROKE','INPATIENT','2026-06-05 09:20:00','IN_HOSPITAL',3,'HIS-P0001'),
 (2,'ZY20260002','刘秀兰','女',58,2,'01-15','脑出血恢复期(左侧偏瘫)','STROKE','INPATIENT','2026-06-08 10:00:00','IN_HOSPITAL',3,'HIS-P0002'),
 (3,'ZY20260003','王援朝','男',45,3,'02-03','颈髓损伤(不全瘫)','SCI','INPATIENT','2026-06-10 14:30:00','IN_HOSPITAL',4,'HIS-P0003'),
 (4,'ZY20260004','张丽娟','女',34,4,'03-08','颅脑损伤术后(言语障碍)','TBI','INPATIENT','2026-06-11 08:40:00','IN_HOSPITAL',5,'HIS-P0004'),
 (5,'MZ20260005','赵明','男',28,2,'-','右膝关节术后','FRACTURE','OUTPATIENT','2026-06-14 09:00:00','IN_HOSPITAL',3,'HIS-P0005');

INSERT INTO patient_assignment (patient_id, therapist_id, role_type, treat_group) VALUES
 (1,3,'MAIN','PT治疗组'),(1,3,'FIRST_DIAG','PT治疗组'),
 (2,3,'MAIN','PT治疗组'),
 (3,4,'MAIN','OT治疗组'),
 (4,5,'MAIN','ST言语治疗组'),
 (5,3,'MAIN','PT治疗组');

-- ---------------- 医嘱(本科 长/临 + 评定) ----------------
INSERT INTO his_order (his_order_id, patient_id, order_type, order_name, his_code, dosage, freq, total_times, used_times, doctor_name, order_time, source, order_class, status, matched) VALUES
 ('O-0001',1,'LONG','偏瘫肢体综合训练','HIS-PT001','1次','qd',20,3,'孙医生','2026-06-05 10:00:00','INPATIENT','TREAT','VALID',0),
 ('O-0002',1,'LONG','中频脉冲电治疗','HIS-PHY001','1次','qd',15,2,'孙医生','2026-06-05 10:00:00','INPATIENT','TREAT','VALID',0),
 ('O-0003',1,'TEMP','Barthel指数评定','HIS-ASSESS','1次','st',1,0,'孙医生','2026-06-05 10:05:00','INPATIENT','ASSESS','VALID',0),
 ('O-0004',2,'LONG','偏瘫肢体综合训练','HIS-PT001','1次','qd',20,1,'孙医生','2026-06-08 11:00:00','INPATIENT','TREAT','VALID',0),
 ('O-0005',2,'LONG','作业疗法训练','HIS-OT001','1次','qd',20,0,'孙医生','2026-06-08 11:00:00','INPATIENT','TREAT','VALID',0),
 ('O-0006',3,'LONG','作业疗法训练','HIS-OT001','1次','qd',30,5,'孙医生','2026-06-10 15:00:00','INPATIENT','TREAT','VALID',0),
 ('O-0007',3,'LONG','气压治疗','HIS-PHY003','1次','qd',15,3,'孙医生','2026-06-10 15:00:00','INPATIENT','TREAT','VALID',0),
 ('O-0008',4,'LONG','言语训练','HIS-ST001','1次','qd',30,2,'孙医生','2026-06-11 09:00:00','INPATIENT','TREAT','VALID',0),
 ('O-0009',4,'LONG','吞咽功能训练','HIS-ST002','1次','qd',30,2,'孙医生','2026-06-11 09:00:00','INPATIENT','TREAT','VALID',0),
 ('O-0010',5,'TEMP','关节松动训练','HIS-PT002','1次','st',1,0,'孙医生','2026-06-14 09:30:00','OUTPATIENT','TREAT','VALID',0);
