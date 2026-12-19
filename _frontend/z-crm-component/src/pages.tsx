import type { ComponentType } from 'react';
import CRMApp from './CRMApp';

export { configureCrm } from './services/api';
export { default as ComponentDoc } from './pages/ComponentDoc';
/** 主壳接线用的统一名（与 ComponentDoc 指向同一组件）。 */
export { default as ComponentDocPage } from './pages/ComponentDoc';
/** 本组件包版本（宿主版本号走这里，不硬编码）。 */
export { version as componentVersion } from '../package.json';

export interface DomainRoute {
    path: string;
    title: string;
    order?: number;
    icon?: ComponentType;
    Component: ComponentType;
}

export const routes: DomainRoute[] = [
    { path: '/z-crm/*', title: 'CRM 客户管理', order: 880, Component: CRMApp },
];

export const appMeta = { title: 'z-crm 客户管理', short: 'z-crm' };

export const menuItems = [
    { key: '/z-crm', label: 'CRM 客户管理' },
];

// 子页菜单清单的真相在 ./menu（零依赖入口），这里只做再导出。
export { CRM_SUB_MENU, type CrmSubMenuItem } from './menu';
