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

const request = createRequest({ baseURL: '/api' });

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
