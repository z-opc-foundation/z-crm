# z-crm

> 客户关系管理（CRM）—— 客户 / 联系人 / 商机 / 跟进记录 / 线索 / 合同 / 回款 / 任务 / 工单 9 表 + 总览统计，一个依赖拿到全套 `/api/crm/**` 与 `/z-crm/*` 前端面。

---

## 基本信息

| 字段 | 值 |
|------|-----|
| **仓库** | `z-crm`（根 POM `packaging=pom`，聚合 3 个模块：core / web / admin） |
| **Maven 坐标** | `io.github.yuku123:z-crm` / `:z-crm-core` / `:z-crm-web` / `:z-crm-admin` |
| **当前版本** | `1.0.0`（根 POM `<revision>` + `flatten-maven-plugin:1.7.3` oss 模式） |
| **父项目** | `io.github.yuku123:z-boot-parent:1.2.6`（`<relativePath/>`） |
| **Java / Spring** | Java 17 · Spring Boot 3.5.x（由父链下发） |
| **默认端口** | `8084`（`z-crm-admin` 可执行管理端）；前端 suit dev `3018` |
| **前端包** | `@yuku123/z-crm-component`（组件包）+ `@yuku123/z-crm-suit`（独立壳，private） |
| **License** | MIT |

---

## 能力清单

| 能力 | 类 | 说明 |
|------|----|------|
| 客户管理 | `CrmCustomerServiceImpl` · `CustomerController` | CRUD + keyword/status/level/owner 筛选；有联系人/商机/合同/回款/工单时拒绝删除；删除客户时清理其 CUSTOMER 跟进记录 |
| 联系人 | `CrmContactServiceImpl` · `ContactController` | CRUD + 按客户/关键字筛选；校验所属客户存在；主要联系人 `isPrimary` 置顶 |
| 商机管理 | `CrmOpportunityServiceImpl` · `OpportunityController` | CRUD + 阶段校验（LEAD/QUALIFIED/PROPOSAL/NEGOTIATION/WON/LOST）+ 按阶段汇总 **数量与金额** |
| 跟进记录 | `CrmFollowRecordServiceImpl` · `FollowRecordController` | CRUD（对象 CUSTOMER|OPPORTUNITY，方式 CALL/MEETING/EMAIL/NOTE/VISIT）；校验对象存在 |
| 线索管理 | `CrmLeadServiceImpl` · `LeadController` | CRUD + 状态/来源筛选；校验状态枚举；一键转客户（生成客户 + 可选主要联系人）；转化后不可删/不可重复转 |
| 合同管理 | `CrmContractServiceImpl` · `ContractController` | CRUD + 自动编号 `CT...`；状态流转仅允许 DRAFT→ACTIVE→COMPLETED 及 →TERMINATED；有回款记录时拒绝删除；回款明细查询 |
| 回款管理 | `CrmPaymentServiceImpl` · `PaymentController` | CRUD + 自动编号 `PM...`；确认收款（置 RECEIVED、补日期、自动激活草稿合同）；按合同汇总合同额/已回/待回/未回 |
| 任务待办 | `CrmTaskServiceImpl` · `TaskController` | CRUD + 关联对象（客户/商机/线索/合同）+ 完成标记（记录 completedTime） |
| 售后工单 | `CrmTicketServiceImpl` · `TicketController` | CRUD + 自动编号 `TK...`；优先级/状态筛选；解决（必填处理结果）→ 关闭（仅已解决可关） |
| 总览统计 | `CrmCustomerServiceImpl#stats` · `DashboardController` | 客户总数、状态/等级/行业分布、商机总数/进行中/总额/赢单额、联系人与跟进数、最近 5 条跟进、阶段汇总 `stages`，以及线索/合同/回款/任务/工单计数 |
| 模块装配 | `CrmAutoConfiguration` · `CrmModuleDataSource` · `AutoConfiguration.imports` | 宿主无需 `@ComponentScan`；`dataSourceCrm` + `sqlSessionFactoryCrm` + `@MapperScan`，走 `z.base.db.crm.*` |
| 异常透传 | `CrmExceptionAdvice` | 最高优先级 `@RestControllerAdvice`，`CrmBusinessException` 原样透传 code/message |

---

## 项目结构

```
z-crm/
├── pom.xml
├── z-crm-core/     # entity / mapper / service 接口与实现 / CrmBusinessException
├── z-crm-web/      # Controller + AutoConfiguration + DataSource + ExceptionAdvice + imports
├── z-crm-admin/    # ZCrmAdminApplication + CrmWebMvcConfig(SPA) + application.yml + H2 集成测试
├── _frontend/
│   ├── z-crm-component/   # @yuku123/z-crm-component（pages + menu + DOC）
│   └── z-crm-suit/        # 独立运行壳（dev 3018，/api → 8084），不发布
├── _doc/
│   ├── 001_arch/          # 架构与接口文档
│   └── 002_deploy/init/   # MySQL DDL
├── build-tools/           # safe-vite-plugin.mjs
├── Dockerfile
├── LICENSE (MIT)
├── push.sh
└── README.md
```

---

## 快速开始

### 1. 初始化数据库（MySQL 8）

```bash
mysql -h 127.0.0.1 -uroot -p -e "CREATE DATABASE IF NOT EXISTS z_crm DEFAULT CHARSET utf8mb4;"
mysql -h 127.0.0.1 -uroot -p z_crm < _doc/002_deploy/init/schema.sql
```

### 2. 构建（含前端打包进 fat jar）

```bash
# 需要 JDK 17 + Maven 3.9+
mvn -DskipTests package
java -jar z-crm-admin/target/z-crm-admin-1.0.0.jar
```

访问 `http://localhost:8084/z-crm/`。环境变量：`ZCRM_DB_HOST/PORT/NAME/USER/PASSWORD`（默认 `127.0.0.1:3306/z_crm root 空密码`）。

### 3. 本地开发

```bash
# 后端
mvn -pl z-crm-admin -am spring-boot:run -DskipTests   # 或 IDE 跑 ZCrmAdminApplication

# 前端（dev 代理 /api → localhost:8084）
cd _frontend/z-crm-component && npm install --registry=https://registry.npmjs.org && npm run build
cd ../z-crm-suit && npm install --registry=https://registry.npmjs.org && npx vite
# 访问 http://localhost:3018/z-crm/
```

suit 登录页为构建期 mock 门闩：`VITE_MOCK_USER=admin VITE_MOCK_PASSWORD=admin npx vite` 开启，未配置则恒不接受登录（待 SSO 接入）。

### 4. 测试

```bash
mvn test   # z-crm-admin 的 CrmIsolatedWriteChainTest：H2 内存库 + 真实 HTTP 全链路
```

---

## 接入宿主

```xml
<dependency>
  <groupId>io.github.yuku123</groupId>
  <artifactId>z-crm-web</artifactId>
  <version>1.0.0</version>
</dependency>
```

宿主 `application.yml` 配 `z.base.db.crm.*`（或回落 `z.base.db.default.*`）；业务 bean 由 `AutoConfiguration.imports` 以 FQCN 注册，不依赖 `@ComponentScan`。前端挂 `@yuku123/z-crm-component/pages` 的 `routes`（`/z-crm/*`），侧栏菜单引 `@yuku123/z-crm-component/menu` 的 `CRM_SUB_MENU`。

---

## License

[MIT](./LICENSE) © z-opc-foundation
