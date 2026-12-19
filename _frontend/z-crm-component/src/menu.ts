/**
 * z-crm 子页菜单清单（纯数据、零依赖入口 dist/menu.js）。
 *
 * 宿主侧栏引用它不沾任何 React 代码；key 与 CRMApp 内 switch(head) 的分发段一一对应。
 */
export interface CrmSubMenuItem {
    /** 相对挂载前缀的子路径段（与 CRMApp 路由分发段一致） */
    key: string;
    label: string;
    title?: string;
}

export const CRM_SUB_MENU: CrmSubMenuItem[] = [
    { key: 'dashboard', label: 'CRM 总览', title: '客户/商机/跟进统计总览' },
    { key: 'customers', label: '客户管理', title: '客户资料与等级状态维护' },
    { key: 'contacts', label: '联系人', title: '客户联系人维护' },
    { key: 'opportunities', label: '商机管理', title: '商机阶段与金额跟踪' },
    { key: 'follows', label: '跟进记录', title: '客户/商机跟进记录' },
    { key: 'leads', label: '线索管理', title: '线索录入、跟进与转客户' },
    { key: 'contracts', label: '合同管理', title: '合同签署、状态流转与回款明细' },
    { key: 'payments', label: '回款管理', title: '回款计划与确认收款' },
    { key: 'tasks', label: '任务待办', title: '销售任务与待办事项' },
    { key: 'tickets', label: '售后工单', title: '客户售后服务工单流转' },
];
