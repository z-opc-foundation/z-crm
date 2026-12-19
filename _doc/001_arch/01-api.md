# z-crm API 一览

所有接口统一返回 `Result` 信封：`{ "code": 200, "success": true, "message": null, "data": ... }`；业务错误返回 HTTP 200 + `success=false`、`code=400`（或 404）。

## 客户 `/api/crm/customer`

| 方法 | 路径 | 参数 | 返回 |
|------|------|------|------|
| GET | `/list` | query: keyword, status, level, owner（均可选） | `CrmCustomerDO[]` |
| GET | `/get` | query: id | `CrmCustomerDO` |
| POST | `/add` | body: `CrmCustomerDO` | `CrmCustomerDO`（含回填 id） |
| POST | `/update` | query: id; body: 待更新字段 | `CrmCustomerDO` |
| POST | `/delete` | query: id | `Boolean`（有联系人/商机时失败） |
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
