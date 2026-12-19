import type { ComponentType, ReactNode } from 'react'
import {
    AccountBookOutlined,
    CheckSquareOutlined,
    ContactsOutlined,
    CustomerServiceOutlined,
    DashboardOutlined,
    FileDoneOutlined,
    HomeOutlined,
    MessageOutlined,
    ReadOutlined,
    RiseOutlined,
    TeamOutlined,
    UserAddOutlined,
} from '@ant-design/icons'
import HomePage from './HomePage'
import { routes } from '@yuku123/z-crm-component/pages'

export interface MenuItem { key: string; label: string; icon: ReactNode; desc?: string }
export interface RouteEntry { path: string; Component: ComponentType }

const P = import.meta.env.BASE_URL.replace(/\/$/, '')
export const menuItems: MenuItem[] = [
    { key: `${P}/z-crm/home`, label: '首页', icon: <HomeOutlined /> },
    { key: `${P}/z-crm/dashboard`, label: 'CRM 总览', icon: <DashboardOutlined />, desc: '客户/商机/跟进统计总览' },
    { key: `${P}/z-crm/customers`, label: '客户管理', icon: <TeamOutlined />, desc: '客户资料与等级状态维护' },
    { key: `${P}/z-crm/contacts`, label: '联系人', icon: <ContactsOutlined />, desc: '客户联系人维护' },
    { key: `${P}/z-crm/opportunities`, label: '商机管理', icon: <RiseOutlined />, desc: '商机阶段与金额跟踪' },
    { key: `${P}/z-crm/follows`, label: '跟进记录', icon: <MessageOutlined />, desc: '客户/商机跟进记录' },
    { key: `${P}/z-crm/leads`, label: '线索管理', icon: <UserAddOutlined />, desc: '线索录入、跟进与转客户' },
    { key: `${P}/z-crm/contracts`, label: '合同管理', icon: <FileDoneOutlined />, desc: '合同签署、状态流转与回款明细' },
    { key: `${P}/z-crm/payments`, label: '回款管理', icon: <AccountBookOutlined />, desc: '回款计划与确认收款' },
    { key: `${P}/z-crm/tasks`, label: '任务待办', icon: <CheckSquareOutlined />, desc: '销售任务与待办事项' },
    { key: `${P}/z-crm/tickets`, label: '售后工单', icon: <CustomerServiceOutlined />, desc: '客户售后服务工单流转' },
    // 组件文档恒为末项
    { key: `${P}/z-crm/docs`, label: '组件文档', icon: <ReadOutlined />, desc: '本组件包说明' },
]

export const routeTable: RouteEntry[] = [
    { path: `${P}/z-crm/home`, Component: HomePage },
    { path: `${P}/z-crm/*`, Component: routes[0].Component },
]

export const LOGIN_PATH = `${P}/z-crm/login`
