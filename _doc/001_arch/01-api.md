# z-crm API 一览

所有接口统一返回 `Result` 信封：`{ "code": 200, "success": true, "message": null, "data": ... }`；业务错误返回 HTTP 200 + `success=false`、`code=400`（或 404）。

## 客户 `/api/crm/customer`

| 方法 | 路径 | 参数 | 返回 |
|------|------|------|------|
| GET | `/list` | query: keyword, status, level, owner（均可选） | `CrmCustomerDO[]` |
| GET | `/get` | query: id | `CrmCustomerDO` |
| POST | `/add` | body: `CrmCustomerDO` | `CrmCustomerDO`（含回填 id） |
| POST | `/update` | query: id; body: 待更新字段 | `CrmCustomerDO` |
| POST | `/delete` | query: id | `Boolean`（有联系人/商机/合同/回款/工单时失败） |
| GET | `/stats` | - | 客户分布统计 Map |

## 联系人 `/api/crm/contact`

| 方法 | 路径 | 参数 | 返回 |
|------|------|------|------|
| GET | `/list` | query: customerId, keyword（可选） | `CrmContactDO[]` |
| GET | `/get` | query: id | `CrmContactDO` |
| POST | `/add` | body: `CrmContactDO` | `CrmContactDO` |
| POST | `/update` | query: id; body: 待更新字段 | `CrmContactDO` |
| POST | `/delete` | query: id | `Boolean` |

## 商机 `/api/crm/opportunity`

| 方法 | 路径 | 参数 | 返回 |
|------|------|------|------|
| GET | `/list` | query: keyword, customerId, stage, owner（可选） | `CrmOpportunityDO[]` |
| GET | `/get` | query: id | `CrmOpportunityDO` |
| POST | `/add` | body: `CrmOpportunityDO` | `CrmOpportunityDO` |
| POST | `/update` | query: id; body: 待更新字段 | `CrmOpportunityDO` |
| POST | `/delete` | query: id | `Boolean` |
| GET | `/stats-by-stage` | - | `{STAGE: {count, amount}}` |

## 跟进记录 `/api/crm/follow`

| 方法 | 路径 | 参数 | 返回 |
|------|------|------|------|
| GET | `/list` | query: targetType, targetId（可选） | `CrmFollowRecordDO[]` |
| GET | `/get` | query: id | `CrmFollowRecordDO` |
| POST | `/add` | body: `CrmFollowRecordDO` | `CrmFollowRecordDO` |
| POST | `/update` | query: id; body: 待更新字段 | `CrmFollowRecordDO` |
| POST | `/delete` | query: id | `Boolean` |

## 总览 `/api/crm/dashboard`

| 方法 | 路径 | 返回 |
|------|------|------|
| GET | `/stats` | `{ totalCustomers, byStatus, byLevel, byIndustry, totalOpportunities, openOpportunities, totalOpportunityAmount, wonAmount, totalContacts, totalFollowRecords, recentFollowRecords[], stages }` |


## 线索 `/api/crm/lead`

| 方法 | 路径 | 参数 | 返回 |
|------|------|------|------|
| GET | `/list` | query: keyword, status, source, owner（可选） | `CrmLeadDO[]` |
| GET | `/get` | query: id | `CrmLeadDO` |
| POST | `/add` / `/update` / `/delete` | body / query: id | `CrmLeadDO` / `Boolean` |
| POST | `/convert` | query: id; body(可选): `CrmContactDO`（name/title/phone/email） | `{lead, customer, contact}` |

## 合同 `/api/crm/contract`

| 方法 | 路径 | 参数 | 返回 |
|------|------|------|------|
| GET | `/list` | query: keyword, customerId, status（可选） | `CrmContractDO[]` |
| GET | `/get` | query: id | `CrmContractDO` |
| GET | `/payment-summary` | query: contractId | `CrmPaymentDO[]` |
| POST | `/add` / `/update` / `/delete` | body / query: id | `CrmContractDO` / `Boolean` |
| POST | `/change-status` | query: id, status | `CrmContractDO` |

## 回款 `/api/crm/payment`

| 方法 | 路径 | 参数 | 返回 |
|------|------|------|------|
| GET | `/list` | query: contractId, customerId, status（可选） | `CrmPaymentDO[]` |
| GET | `/get` | query: id | `CrmPaymentDO` |
| GET | `/contract-summary` | query: contractId | `{contractId, contractAmount, receivedAmount, pendingAmount, unpaidAmount, paymentCount}` |
| POST | `/add` / `/update` / `/delete` | body / query: id | `CrmPaymentDO` / `Boolean` |
| POST | `/confirm` | query: id | `CrmPaymentDO`（状态 → RECEIVED） |

## 任务 `/api/crm/task`

| 方法 | 路径 | 参数 | 返回 |
|------|------|------|------|
| GET | `/list` | query: status, owner, relatedType, relatedId（可选） | `CrmTaskDO[]` |
| GET | `/get` | query: id | `CrmTaskDO` |
| POST | `/add` / `/update` / `/delete` | body / query: id | `CrmTaskDO` / `Boolean` |
| POST | `/complete` | query: id | `CrmTaskDO`（状态 → DONE） |

## 售后工单 `/api/crm/ticket`

| 方法 | 路径 | 参数 | 返回 |
|------|------|------|------|
| GET | `/list` | query: keyword, customerId, status, priority（可选） | `CrmTicketDO[]` |
| GET | `/get` | query: id | `CrmTicketDO` |
| POST | `/add` / `/update` / `/delete` | body / query: id | `CrmTicketDO` / `Boolean` |
| POST | `/resolve` | query: id, resolution | `CrmTicketDO`（状态 → RESOLVED） |
| POST | `/close` | query: id | `CrmTicketDO`（状态 → CLOSED） |

## 总览扩展字段

`/api/crm/dashboard/stats` 在原有字段上追加：
`totalLeads, convertedLeads, totalContracts, contractAmount, activeContractAmount, totalPayments, receivedPaymentAmount, pendingPaymentAmount, totalTasks, pendingTasks, doneTasks, totalTickets, openTickets`。
