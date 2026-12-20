# z-crm-component

z-crm 客户关系管理（CRM）前端组件包：客户 / 联系人 / 商机 / 跟进记录 / 线索 / 合同 / 回款 / 任务 / 工单 / 总览看板。

- **npm 包名**：`@yuku123/z-crm-component`
- **宿主接入**：`z-crm-suit`（独立壳）或其他主壳挂 `@yuku123/z-crm-component/pages`
- **后端**：z-crm-core / z-crm-web 的 `/api/crm/**`，组件自带本域接口调用，前缀由 `configureCrm` 注入

---

## 一、能力概览

| 页面 | 路由（相对 `/z-crm/*`） | 能力 |
|------|------------------------|------|
| CRM 总览 | `dashboard` | 客户/联系人/商机/跟进记录统计、状态/等级/行业分布、商机阶段金额、最近跟进 |
| 客户管理 | `customers` | 客户 CRUD + 关键字/状态/等级筛选 |
| 联系人 | `contacts` | 联系人 CRUD + 按客户筛选 + 主要联系人标记 |
| 商机管理 | `opportunities` | 商机 CRUD + 阶段/金额/概率/预计成交日期 + 按客户/阶段筛选 |
| 跟进记录 | `follows` | 跟进记录 CRUD（对象为客户或商机，方式 CALL/MEETING/EMAIL/NOTE/VISIT） |
| 线索管理 | `leads` | 线索 CRUD + 状态/来源筛选 + 一键转客户（可选同时生成主要联系人） |
| 合同管理 | `contracts` | 合同 CRUD + 状态流转（草稿→生效→完成 / 终止）+ 详情查看回款明细 |
| 回款管理 | `payments` | 回款计划 CRUD + 确认收款（自动激活草稿合同）+ 按合同汇总 |
| 任务待办 | `tasks` | 任务 CRUD + 关联对象 + 到期时间 + 完成标记 |
| 售后工单 | `tickets` | 工单 CRUD + 优先级/状态筛选 + 解决（填处理结果）+ 关闭 |
| 组件文档 | `docs` | 本文件渲染页（不依赖后端） |

---

## 二、导出面

```ts
// 主入口
import CRMApp from '@yuku123/z-crm-component';          // 默认导出，自持相对子路由
import { CRMApp, configureCrm, customerApi, contactApi, opportunityApi, followApi, dashboardApi, leadApi, contractApi, paymentApi, taskApi, ticketApi } from '@yuku123/z-crm-component';

// 宿主组装面（suit / 主壳用）
import { routes, configureCrm } from '@yuku123/z-crm-component/pages';
import { CRM_SUB_MENU } from '@yuku123/z-crm-component/menu';
```

`routes` 是单元素 manifest：

```ts
[{ path: '/z-crm/*', title: 'CRM 客户管理', order: 880, Component: CRMApp }]
```

宿主只需挂 `/z-crm/*` 一条路由，`CRMApp` 内部再用相对路径分发到各子页。

---

## 三、配置

```ts
import { configureCrm } from '@yuku123/z-crm-component/pages';

configureCrm({ apiBase: '/api' });   // 默认即 '/api'
```

请求层走 `@yuku123/z-frontend-common` 的 `createRequest`：自动解包 `{code, data, message}`、
自动携带 `localStorage.token` 作为 `Authorization: Bearer`，HTTP 401 时清登录态并跳回 `/z-crm/login`（`createRequest` 的 `unauthorizedRedirect` 按 `BASE_URL` 前缀配置）。登录页走真实后端 `POST /api/auth/login`（返回 `{token, user}`），无 mock 登录开关。

宿主只需把 `/api` 反代到 z-crm-admin（默认端口 8084）。

---

## 四、后端接口一览

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/crm/customer/list` | 客户列表（keyword/status/level/owner） |
| GET | `/api/crm/customer/get` | 客户详情 |
| POST | `/api/crm/customer/add` | 新建客户 |
| POST | `/api/crm/customer/update` | 更新客户 |
| POST | `/api/crm/customer/delete` | 删除客户（有联系人/商机时拒绝） |
| GET | `/api/crm/customer/stats` | 客户分布统计 |
| GET | `/api/crm/contact/list` | 联系人列表（customerId/keyword） |
| POST | `/api/crm/contact/add` / `update` / `delete` | 联系人维护 |
| GET | `/api/crm/opportunity/list` | 商机列表（keyword/customerId/stage/owner） |
| POST | `/api/crm/opportunity/add` / `update` / `delete` | 商机维护 |
| GET | `/api/crm/opportunity/stats-by-stage` | 商机阶段汇总 |
| GET | `/api/crm/follow/list` | 跟进记录列表（targetType/targetId） |
| POST | `/api/crm/follow/add` / `update` / `delete` | 跟进记录维护 |
| GET | `/api/crm/dashboard/stats` | 总览统计（含 stages 及线索/合同/回款/任务/工单计数） |
| GET | `/api/crm/lead/list` / `get` | 线索列表（keyword/status/source/owner）/ 详情 |
| POST | `/api/crm/lead/add` / `update` / `delete` / `convert` | 线索维护 / 转客户（可选带联系人 JSON） |
| GET | `/api/crm/contract/list` / `get` / `payment-summary` | 合同列表（keyword/customerId/status）/ 详情 / 回款明细 |
| POST | `/api/crm/contract/add` / `update` / `delete` / `change-status` | 合同维护 / 状态流转（?id&status） |
| GET | `/api/crm/payment/list` / `get` / `contract-summary` | 回款列表（contractId/customerId/status）/ 详情 / 合同回款汇总 |
| POST | `/api/crm/payment/add` / `update` / `delete` / `confirm` | 回款维护 / 确认收款（?id） |
| GET | `/api/crm/task/list` / `get` | 任务列表（status/owner/relatedType/relatedId）/ 详情 |
| POST | `/api/crm/task/add` / `update` / `delete` / `complete` | 任务维护 / 标记完成（?id） |
| GET | `/api/crm/ticket/list` / `get` | 工单列表（keyword/customerId/status/priority）/ 详情 |
| POST | `/api/crm/ticket/add` / `update` / `delete` / `resolve` / `close` | 工单维护 / 解决（?id&resolution）/ 关闭（?id） |

---

## 五、品牌

- 品牌名：z-crm 客户管理
- 主色：`#2563eb`（蓝），渐变 `#2563eb → #7c3aed`（蓝紫）
- 图标：`_frontend/z-crm-suit/public/icon.png`（1024×1024 真 PNG，圆角方形渐变底 + 白色双人/爱心图形）
- 接线：`AppLayout appIcon={{ icon: <img src="/icon.png" ... />, color: '#2563eb', label: 'z-crm 客户管理' }}`
- 前端遵循 lead《008_前端开发规范》：四态（`LoadingState` / `ErrorState` / 空态三档）、列表分页统一走 `DEFAULT_PAGINATION`、新建/编辑统一走 `CrudModal`（防误关 / 未保存确认 / 提交 loading）、失败统一 `Modal.error`。
