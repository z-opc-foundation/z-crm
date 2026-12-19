import type { ComponentType, ReactNode } from 'react'
import {
    ContactsOutlined,
    DashboardOutlined,
    HomeOutlined,
    MessageOutlined,
    ReadOutlined,
    RiseOutlined,
    TeamOutlined,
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
    // 组件文档恒为末项
    { key: `${P}/z-crm/docs`, label: '组件文档', icon: <ReadOutlined />, desc: '本组件包说明' },
]

export const routeTable: RouteEntry[] = [
    { path: `${P}/z-crm/home`, Component: HomePage },
    { path: `${P}/z-crm/*`, Component: routes[0].Component },
]

export const LOGIN_PATH = `${P}/z-crm/login`
