# z-crm-component

z-crm 客户关系管理（CRM）前端组件包：客户 / 联系人 / 商机 / 跟进记录 / 总览看板。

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
| 组件文档 | `docs` | 本文件渲染页（不依赖后端） |

---

## 二、导出面

```ts
// 主入口
import CRMApp from '@yuku123/z-crm-component';          // 默认导出，自持相对子路由
import { CRMApp, configureCrm, customerApi, contactApi, opportunityApi, followApi, dashboardApi } from '@yuku123/z-crm-component';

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
自动携带 `localStorage.token` 作为 `Authorization: Bearer`，401 时跳登录。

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
| GET | `/api/crm/dashboard/stats` | 总览统计（含 stages） |
