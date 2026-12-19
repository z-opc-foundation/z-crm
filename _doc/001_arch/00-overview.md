# z-crm 架构总览

## 1. 模块划分

| 模块 | 职责 | 关键类 |
|------|------|--------|
| `z-crm-core` | 领域模型、Mapper、业务服务 | `CrmCustomerDO` / `CrmContactDO` / `CrmOpportunityDO` / `CrmFollowRecordDO` + 4 个 `*Mapper` + 4 个 `*ServiceImpl` + `CrmBusinessException` |
| `z-crm-web` | REST 接口、数据源装配、自动配置、异常透传 | `CustomerController` / `ContactController` / `OpportunityController` / `FollowRecordController` / `DashboardController`；`CrmModuleDataSource`；`CrmAutoConfiguration`；`CrmExceptionAdvice`；`AutoConfiguration.imports` |
| `z-crm-admin` | 可执行管理端（fat jar 含前端静态资源） | `ZCrmAdminApplication`；`CrmWebMvcConfig`（SPA 回落 `/z-crm/**`）；`application.yml`（8084） |
| `_frontend/z-crm-component` | 可复用 React 组件包 `@yuku123/z-crm-component` | `CRMApp`、`Dashboard`、`CustomerList`、`ContactList`、`OpportunityList`、`FollowList`、`ComponentDoc`、`services/api.ts` |
| `_frontend/z-crm-suit` | 独立运行壳 `@yuku123/z-crm-suit`（private） | `App`、`pages-manifest`、`LoginPage`、`HomePage` |

## 2. 装配方式

- 所有业务 bean（4 个 ServiceImpl、5 个 Controller、Advice、Config）通过 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 以 FQCN 显式注册，**刻意不用 `@ComponentScan`**（避免宿主双注册）。
- 数据源：`CrmModuleDataSource extends ModuleDataSourceTemplate`，`buildDataSource(env, "crm")` 读 `z.base.db.crm.*`（回落 `z.base.db.default.*`）；`@MapperScan(basePackages="com.zifang.z.crm.core.domain.mapper", sqlSessionFactoryRef="sqlSessionFactoryCrm")`。
- `z-crm-admin` 的 `application.yml` 排除 `DataSourceAutoConfiguration`、`DataSourceTransactionManagerAutoConfiguration`、`DruidDataSourceAutoConfigure`、`MybatisPlusAutoConfiguration` 四项自动装配。
- 写路径不依赖数据库默认值：`createTime/updateTime` 在 Service 层手工赋值；ID 由 `@TableId(type=IdType.AUTO)` 回填。

## 3. 领域模型

- **客户 CrmCustomerDO** (`z_crm_customer`)：name、industry、level(A/B/C)、status(POTENTIAL/ACTIVE/INACTIVE/LOST)、owner、phone、email、address、remark。
- **联系人 CrmContactDO** (`z_crm_contact`)：customerId、name、title、phone、email、isPrimary(1/0)、remark。
- **商机 CrmOpportunityDO** (`z_crm_opportunity`)：name、customerId、amount、stage、probability、expectedCloseDate、owner、remark。
- **跟进记录 CrmFollowRecordDO** (`z_crm_follow_record`)：targetType(CUSTOMER|OPPORTUNITY)、targetId、channel、content、owner、followTime、nextFollowTime。

## 4. 业务校验

- 客户名称必填；新建缺省 `status=POTENTIAL`、`level=B`。
- 删除客户：存在联系人/商机 → 抛 `CrmBusinessException`（400）；否则清理其 CUSTOMER 跟进记录后删除。
- 联系人/商机/跟进对象必须存在；商机阶段必须在枚举内；跟进 `content` 必填，`followTime` 缺省取当前时间。
- 业务异常经 `CrmExceptionAdvice`（`@Order(HIGHEST_PRECEDENCE)`）转为 `Result.fail(msg).code(code)`，HTTP 200 + 信封 `success=false`。

## 5. 前端

- `CRMApp` 按 `pathname` 推导挂载前缀（正则 `/(?:z-)?crm(?=\/|$)`），切相对段 `switch` 分发；进模块先探 `dashboardApi.stats()`，后端不可达时给出提示（`/docs` 除外）。
- 接口层走 `createRequest`（@yuku123/z-frontend-common）：自动解包 `{code,data,message}`、附带 `Authorization: Bearer`。
- 构建：`z-crm-admin` 的 `frontend-maven-plugin` 安装 node v22.14.0 → `npm run build`（先构组件包再构 suit）→ `maven-resources-plugin` 把 `dist/` 复制进 `target/classes/static/` → `spring-boot-maven-plugin repackage`。
