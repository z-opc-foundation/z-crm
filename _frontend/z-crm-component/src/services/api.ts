/**
 * z-crm API client。
 *
 * 统一走 @yuku123/z-frontend-common 的 createRequest：
 * - 自动解包后端 Result 信封 {code, data, message}（code===200 返回 data，否则 reject）
 * - 自动携带 localStorage.token 作为 Authorization: Bearer
 * - 401 时清 token 并跳登录
 *
 * 默认 baseURL = '/api'（suit 通过 vite proxy 转到 z-crm-admin），
 * 可用 configureCrm({ apiBase }) 覆写。
 */
import { createRequest } from '@yuku123/z-frontend-common';

// 挂载前缀随 BASE_URL（默认 '/'，或宿主子路径）；401 时回跳本模块登录页而不是默认 /login
const PREFIX = (import.meta.env.BASE_URL || '/').replace(/\/$/, '');
const request = createRequest({ baseURL: '/api', unauthorizedRedirect: `${PREFIX}/z-crm/login` });

export function configureCrm(config?: { apiBase?: string }) {
    if (config && config.apiBase !== undefined) {
        request.defaults.baseURL = config.apiBase;
    }
}

export interface CrmCustomer {
    id?: number;
    name: string;
    industry?: string;
    level?: string;
    status?: string;
    owner?: string;
    phone?: string;
    email?: string;
    address?: string;
    remark?: string;
    createTime?: string;
    updateTime?: string;
}

export interface CrmContact {
    id?: number;
    customerId: number;
    name: string;
    title?: string;
    phone?: string;
    email?: string;
    isPrimary?: number;
    remark?: string;
}

export interface CrmOpportunity {
    id?: number;
    name: string;
    customerId: number;
    amount?: number;
    stage?: string;
    probability?: number;
    expectedCloseDate?: string;
    owner?: string;
    remark?: string;
}

export interface CrmFollowRecord {
    id?: number;
    targetType?: string;
    targetId: number;
    channel?: string;
    content: string;
    owner?: string;
    followTime?: string;
    nextFollowTime?: string;
}

export const customerApi = {
    list: (params?: { keyword?: string; status?: string; level?: string; owner?: string }) =>
        request.get('/crm/customer/list', { params }),
    get: (id: number) => request.get('/crm/customer/get', { params: { id } }),
    add: (data: CrmCustomer) => request.post('/crm/customer/add', data),
    update: (id: number, data: Partial<CrmCustomer>) =>
        request.post('/crm/customer/update', data, { params: { id } }),
    remove: (id: number) => request.post('/crm/customer/delete', null, { params: { id } }),
    stats: () => request.get('/crm/customer/stats'),
};

export const contactApi = {
    list: (params?: { customerId?: number; keyword?: string }) =>
        request.get('/crm/contact/list', { params }),
    get: (id: number) => request.get('/crm/contact/get', { params: { id } }),
    add: (data: CrmContact) => request.post('/crm/contact/add', data),
    update: (id: number, data: Partial<CrmContact>) =>
        request.post('/crm/contact/update', data, { params: { id } }),
    remove: (id: number) => request.post('/crm/contact/delete', null, { params: { id } }),
};

export const opportunityApi = {
    list: (params?: { keyword?: string; customerId?: number; stage?: string; owner?: string }) =>
        request.get('/crm/opportunity/list', { params }),
    get: (id: number) => request.get('/crm/opportunity/get', { params: { id } }),
    add: (data: CrmOpportunity) => request.post('/crm/opportunity/add', data),
    update: (id: number, data: Partial<CrmOpportunity>) =>
        request.post('/crm/opportunity/update', data, { params: { id } }),
    remove: (id: number) => request.post('/crm/opportunity/delete', null, { params: { id } }),
    statsByStage: () => request.get('/crm/opportunity/stats-by-stage'),
};

export const followApi = {
    list: (params?: { targetType?: string; targetId?: number }) =>
        request.get('/crm/follow/list', { params }),
    get: (id: number) => request.get('/crm/follow/get', { params: { id } }),
    add: (data: CrmFollowRecord) => request.post('/crm/follow/add', data),
    update: (id: number, data: Partial<CrmFollowRecord>) =>
        request.post('/crm/follow/update', data, { params: { id } }),
    remove: (id: number) => request.post('/crm/follow/delete', null, { params: { id } }),
};

export const dashboardApi = {
    stats: () => request.get('/crm/dashboard/stats'),
};

export default request;

// ===================== 扩展板块：线索 / 合同 / 回款 / 任务 / 工单 =====================

export interface CrmLead {
    id?: number;
    name: string;
    company?: string;
    phone?: string;
    email?: string;
    source?: string;
    status?: string;
    owner?: string;
    convertedCustomerId?: number;
    remark?: string;
}

export interface CrmContract {
    id?: number;
    contractNo?: string;
    title: string;
    customerId: number;
    opportunityId?: number;
    amount?: number;
    signDate?: string;
    startDate?: string;
    endDate?: string;
    status?: string;
    owner?: string;
    remark?: string;
}

export interface CrmPayment {
    id?: number;
    paymentNo?: string;
    contractId: number;
    customerId?: number;
    amount: number;
    paymentDate?: string;
    method?: string;
    status?: string;
    invoiceNo?: string;
    owner?: string;
    remark?: string;
}

export interface CrmTask {
    id?: number;
    title: string;
    taskType?: string;
    relatedType?: string;
    relatedId?: number;
    dueTime?: string;
    owner?: string;
    status?: string;
    completedTime?: string;
    remark?: string;
}

export interface CrmTicket {
    id?: number;
    ticketNo?: string;
    customerId: number;
    title: string;
    content?: string;
    priority?: string;
    status?: string;
    assignee?: string;
    resolution?: string;
    closedTime?: string;
}

export const leadApi = {
    list: (params?: { keyword?: string; status?: string; source?: string; owner?: string }) =>
        request.get('/crm/lead/list', { params }),
    get: (id: number) => request.get('/crm/lead/get', { params: { id } }),
    add: (data: CrmLead) => request.post('/crm/lead/add', data),
    update: (id: number, data: Partial<CrmLead>) =>
        request.post('/crm/lead/update', data, { params: { id } }),
    remove: (id: number) => request.post('/crm/lead/delete', null, { params: { id } }),
    convert: (id: number, contact?: Record<string, any>) =>
        request.post('/crm/lead/convert', contact || null, { params: { id } }),
};

export const contractApi = {
    list: (params?: { keyword?: string; customerId?: number; status?: string }) =>
        request.get('/crm/contract/list', { params }),
    get: (id: number) => request.get('/crm/contract/get', { params: { id } }),
    add: (data: CrmContract) => request.post('/crm/contract/add', data),
    update: (id: number, data: Partial<CrmContract>) =>
        request.post('/crm/contract/update', data, { params: { id } }),
    remove: (id: number) => request.post('/crm/contract/delete', null, { params: { id } }),
    changeStatus: (id: number, status: string) =>
        request.post('/crm/contract/change-status', null, { params: { id, status } }),
    paymentSummary: (contractId: number) =>
        request.get('/crm/contract/payment-summary', { params: { contractId } }),
};

export const paymentApi = {
    list: (params?: { contractId?: number; customerId?: number; status?: string }) =>
        request.get('/crm/payment/list', { params }),
    get: (id: number) => request.get('/crm/payment/get', { params: { id } }),
    add: (data: CrmPayment) => request.post('/crm/payment/add', data),
    update: (id: number, data: Partial<CrmPayment>) =>
        request.post('/crm/payment/update', data, { params: { id } }),
    remove: (id: number) => request.post('/crm/payment/delete', null, { params: { id } }),
    confirm: (id: number) => request.post('/crm/payment/confirm', null, { params: { id } }),
    contractSummary: (contractId: number) =>
        request.get('/crm/payment/contract-summary', { params: { contractId } }),
};

export const taskApi = {
    list: (params?: { status?: string; owner?: string; relatedType?: string; relatedId?: number }) =>
        request.get('/crm/task/list', { params }),
    get: (id: number) => request.get('/crm/task/get', { params: { id } }),
    add: (data: CrmTask) => request.post('/crm/task/add', data),
    update: (id: number, data: Partial<CrmTask>) =>
        request.post('/crm/task/update', data, { params: { id } }),
    remove: (id: number) => request.post('/crm/task/delete', null, { params: { id } }),
    complete: (id: number) => request.post('/crm/task/complete', null, { params: { id } }),
};

export const ticketApi = {
    list: (params?: { keyword?: string; customerId?: number; status?: string; priority?: string }) =>
        request.get('/crm/ticket/list', { params }),
    get: (id: number) => request.get('/crm/ticket/get', { params: { id } }),
    add: (data: CrmTicket) => request.post('/crm/ticket/add', data),
    update: (id: number, data: Partial<CrmTicket>) =>
        request.post('/crm/ticket/update', data, { params: { id } }),
    remove: (id: number) => request.post('/crm/ticket/delete', null, { params: { id } }),
    resolve: (id: number, resolution: string) =>
        request.post('/crm/ticket/resolve', null, { params: { id, resolution } }),
    close: (id: number) => request.post('/crm/ticket/close', null, { params: { id } }),
};
