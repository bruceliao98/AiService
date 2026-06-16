# HealthVcan 康复信息平台 V5.0

上海宏康医院专业康复系统 · 南京医养通软件有限公司

一套面向康复医学科的信息化平台,覆盖患者、医嘱、评定、排程、执行、费用、文书、医保、报表、门诊、会诊、移动端共 12 个功能模块,与 HIS / 电子病历 / 集成平台数据对接。

---

## 技术栈

| 层 | 技术 |
|----|------|
| 后端 | Java 17 · Spring Boot 3.2 · MyBatis-Plus · Spring Security + JWT · Knife4j |
| 前端 | Vue 3 · Vite · Element Plus · Pinia · Vue Router · ECharts |
| 数据库 | MySQL 8 (utf8mb4) |
| 集成 | HisClient 抽象层 + MockHisClient(模拟 HIS,可替换为真实 HL7/集成平台适配) |

## 目录结构

```
AiService/
├── backend/        Spring Boot 后端
│   └── src/main/java/com/yyt/rehab/
│       ├── common/       统一响应/异常/安全(JWT+RBAC)/分页/MyBatis 配置
│       ├── integration/his/  HIS 对接抽象 + Mock 实现 + 定时同步
│       └── module/       业务模块(system/patient/order/schedule/execution/fee/...)
├── frontend/       Vue3 前端
│   └── src/{api,store,router,layout,views,styles}
├── sql/            schema.sql(建表) + data.sql(种子数据)
├── docs/           设计文档
└── tools/          Maven 发行版 + 构建/运行日志(本地辅助)
```

---

## 快速启动

### 前置条件
- JDK 17、Node.js 18+、MySQL 8(本机已验证:Java 17 / Node 24 / MySQL 8.0.45)
- 本仓库已内置 Maven 3.9.9 于 `tools/apache-maven-3.9.9`(本机无需全局 Maven)

### 1. 初始化数据库
```bash
mysql -uroot -p < sql/schema.sql      # 注意:schema 不含 create database
# 或先建库:
mysql -uroot -p -e "CREATE DATABASE rehab_db DEFAULT CHARACTER SET utf8mb4;"
mysql -uroot -p rehab_db < sql/schema.sql
mysql -uroot -p rehab_db < sql/data.sql
```
默认数据库连接:`localhost:3306/rehab_db`,用户 `root`,密码 `123456`
(可用环境变量覆盖:`DB_HOST/DB_PORT/DB_NAME/DB_USER/DB_PASSWORD`)

### 2. 启动后端 (端口 8080)
```bash
cd backend
../tools/apache-maven-3.9.9/bin/mvn spring-boot:run
# 或使用根目录脚本:  bash start-backend.sh
```
- 接口前缀:`/api`
- 接口文档(Knife4j):http://localhost:8080/api/doc.html
- 启动时 `DataInitializer` 会自动将种子明文密码加密为 BCrypt

### 3. 启动前端 (端口 5173)
```bash
cd frontend
npm install
npm run dev
# 或使用根目录脚本:  bash start-frontend.sh
```
访问 http://localhost:5173

### 演示账号(密码均为 `123456`)
| 账号 | 角色 | 姓名 |
|------|------|------|
| admin | 系统管理员 | 系统管理员 |
| zhangll | 治疗师长 | 张组长 |
| litherapist | 治疗师 | 李治疗师 |
| doctorsun | 医生 | 孙医生 |

---

## 已实现功能与 ▲ 评分项

### Phase 0 基础设施(已验证)
- 登录 / JWT / RBAC 角色权限、统一响应与异常、Swagger
- MySQL schema + 种子数据(用户/科室/字典/治疗项目/治疗室/量表/患者/医嘱)
- **MockHIS 集成**:定时(每 5 分钟)+ 手动同步患者与医嘱,幂等 upsert,消除信息孤岛(对应 1.1 / 2.1)

### Phase 1 核心临床闭环(已验证 端到端)
| 模块 | 关键能力 | ▲ |
|------|----------|----|
| M1 康复患者 | 卡片/列表、模糊搜索、负责人管理、康复档案、治疗记录时间线、**患者查房**(新建/排序/打印安排表/记录留档) | **1.7▲** |
| M2 康复医嘱 | HIS 同步、医嘱→治疗项目规则匹配、一键批量匹配、**长嘱/临嘱汇总**、未匹配提醒 | **2.5▲** |
| M4 治疗排班 | 多角度看板(治疗师/治疗室/患者)、**三方时间冲突检测**、手工/非手工区分、自动延续 | **4.1▲** |
| M5 治疗执行 | 同步治疗说明为记录、批量执行、未做标记、回写医嘱次数、自动触发计费、轮组/同组/拆分 | — |
| M6 治疗费用 | 计费/退费推送 HIS、**实时费用监控(成功/失败列表+失败溯源)**、今日对账、重推 | **6.7▲** |

### Phase 2/3 进阶模块(已完成)
| 模块 | 关键能力 | ▲ |
|------|----------|----|
| M3 康复评定 | 量表电子化录入、置顶分类、**ADL 智能评估**(测算患者能力值、条目难度匹配、阶梯式康复方案) | **3.4▲** |
| M7 康复电子文书 | **结构化治疗记录自动生成 → 医保规范文书**、查看/打印、签名归档 | **7.1▲** |
| M8 数据报表 | **治疗师工作量(区分手工/非手工)**、治疗项目分布、执行趋势(ECharts) | **8.4▲** |
| M11 医保风控 | 医保限额配置、**限额前置提醒**、**医保治疗记录单**(部位/次数/剂量/起止/特殊反应/签名) | **11.3▲** |
| M9 门诊治疗 | 门诊预约、签到、随到随治流转 | — |
| M10 会诊治疗 | 全院会诊登记、分配、**批量分配** | — |
| M12 移动终端 | **数字大屏**(公开免登录、实时治疗安排、自动刷新) | — |

> 全部 12 个模块均已实现并通过端到端验证。8 个 ▲ 评分项已全部落地:1.7 / 2.5 / 3.4 / 4.1 / 6.7 / 7.1 / 8.4 / 11.3。

> 上述模块的数据库表结构已在 `sql/schema.sql` 中预建,前端已留有菜单与占位页,后续按阶段补齐服务与界面。

---

## 设计说明
详见 `docs/系统设计说明.md`。
