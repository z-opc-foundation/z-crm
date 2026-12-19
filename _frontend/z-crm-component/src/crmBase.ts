import React, { createContext, useContext } from 'react';
import { useLocation } from 'react-router-dom';

/**
 * 从当前 pathname 反推本组件的挂载前缀（如 /z-crm 或 /product/crm）。
 */
export function crmBase(pathname: string): string {
    const m = pathname.match(/^(.*?)\/(?:z-)?crm(?=\/|$)/);
    return m ? m[0] : '';
}

export const CrmBaseContext = createContext<string | null>(null);

/** 页面内导航统一从 {@link useCrmBase} 取挂载前缀。 */
export function useCrmBase(): string {
    const ctx = useContext(CrmBaseContext);
    const { pathname } = useLocation();
    return ctx ?? crmBase(pathname);
}

export function CrmBaseProvider({ base, children }: { base: string; children: React.ReactNode }) {
    return React.createElement(CrmBaseContext.Provider, { value: base }, children);
}
