import React, { useEffect, useState } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import Dashboard from './pages/Dashboard';
import CustomerList from './pages/CustomerList';
import ContactList from './pages/ContactList';
import OpportunityList from './pages/OpportunityList';
import FollowList from './pages/FollowList';
import LeadList from './pages/LeadList';
import ContractList from './pages/ContractList';
import PaymentList from './pages/PaymentList';
import TaskList from './pages/TaskList';
import TicketList from './pages/TicketList';
import ComponentDoc from './pages/ComponentDoc';
import { dashboardApi } from './services/api';
import { ErrorState, LoadingState } from '@yuku123/z-frontend-common/ui';
import { crmBase, CrmBaseProvider } from './crmBase';

/**
 * z-crm 客户关系管理路由. 路径: /z-crm/*
 *
 * 按挂载前缀切相对段自己分发（不用嵌套 <Routes>），两种宿主形态表现一致。
 * 进模块先探 dashboardApi.stats()，后端不可达时显示提示而不是刷屏 404；
 * /docs 只读编译期嵌入的 DOC.md，不探后端。
 */
const CRMApp: React.FC<{ mountPath?: string }> = ({ mountPath }) => {
    const [backend, setBackend] = useState<'checking' | 'ok' | 'missing'>('checking');
    const { pathname } = useLocation();
    const base = mountPath ?? crmBase(pathname);
    const isDocs = /\/docs\/?$/.test(pathname);

    const [probeEpoch, setProbeEpoch] = useState(0);

    useEffect(() => {
        if (isDocs) return;
        let cancelled = false;
        setBackend('checking');
        dashboardApi
            .stats()
            .then(() => {
                if (!cancelled) setBackend('ok');
            })
            .catch(() => {
                if (!cancelled) setBackend('missing');
            });
        return () => {
            cancelled = true;
        };
    }, [isDocs, probeEpoch]);

    let content: React.ReactNode;
    if (isDocs) {
        content = <ComponentDoc />;
    } else if (backend === 'checking') {
        content = <LoadingState variant="detail" rows={4} />;
    } else if (backend === 'missing') {
        content = (
            <ErrorState
                variant="full"
                title="z-crm 后端暂不可达"
                description="请确认 z-crm-admin 已启动（默认端口 8084），或稍后重试。"
                onRetry={() => setProbeEpoch((n) => n + 1)}
                retryText="重试连接"
            />
        );
    } else {
        const rel = (base && pathname.startsWith(base)
            ? pathname.slice(base.length)
            : '/dashboard'
        ).replace(/^\/+|\/+$/g, '');
        const [head] = rel.split('/');

        switch (head) {
            case '':
            case 'dashboard':
                content = <Dashboard />;
                break;
            case 'customers':
                content = <CustomerList />;
                break;
            case 'contacts':
                content = <ContactList />;
                break;
            case 'opportunities':
                content = <OpportunityList />;
                break;
            case 'follows':
                content = <FollowList />;
                break;
            case 'leads':
                content = <LeadList />;
                break;
            case 'contracts':
                content = <ContractList />;
                break;
            case 'payments':
                content = <PaymentList />;
                break;
            case 'tasks':
                content = <TaskList />;
                break;
            case 'tickets':
                content = <TicketList />;
                break;
            default:
                content = <Navigate to={`${base}/dashboard`} replace />;
        }
    }
    return <CrmBaseProvider base={base}>{content}</CrmBaseProvider>;
};

export default CRMApp;
