import React, { useEffect, useState } from 'react';
import { Card, Col, Row, Statistic, Table, Tag, Button, Space } from 'antd';
import {
    TeamOutlined,
    ContactsOutlined,
    RiseOutlined,
    DollarOutlined,
    PlusOutlined,
    ReloadOutlined,
    UserAddOutlined,
    FileDoneOutlined,
    AccountBookOutlined,
    CheckSquareOutlined,
    CustomerServiceOutlined,
} from '@ant-design/icons';
import { EmptyState } from '@yuku123/z-frontend-common/ui';
import { useNavigate } from 'react-router-dom';
import { dashboardApi } from '../services/api';
import { useCrmBase } from '../crmBase';

const STATUS_LABEL: Record<string, string> = {
    POTENTIAL: '潜在客户',
    ACTIVE: '活跃客户',
    INACTIVE: '沉默客户',
    LOST: '流失客户',
};
const STATUS_COLOR: Record<string, string> = {
    POTENTIAL: 'default',
    ACTIVE: 'success',
    INACTIVE: 'warning',
    LOST: 'error',
};
const STAGE_LABEL: Record<string, string> = {
    LEAD: '线索',
    QUALIFIED: '已验证',
    PROPOSAL: '方案',
    NEGOTIATION: '谈判',
    WON: '赢单',
    LOST: '输单',
};
const CHANNEL_LABEL: Record<string, string> = {
    CALL: '电话',
    MEETING: '会议',
    EMAIL: '邮件',
    NOTE: '备注',
    VISIT: '拜访',
};

const num = (v: any) => Number(v) || 0;

/** CRM 总览看板：路径 /z-crm/dashboard */
const Dashboard: React.FC = () => {
    const navigate = useNavigate();
    const base = useCrmBase();
    const [stats, setStats] = useState<any>(null);
    const [loading, setLoading] = useState(true);
    const [loadError, setLoadError] = useState<string | null>(null);

    const load = async () => {
        setLoading(true);
        setLoadError(null);
        try {
            const data = await dashboardApi.stats();
            setStats(data || {});
        } catch (e: any) {
            setLoadError(e?.message || '加载失败');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        load();
    }, []);

    if (loadError) {
        return (
            <Card>
                <EmptyState title="总览加载失败" description={loadError}
                            actionText="重试" onAction={load} />
            </Card>
        );
    }

    if (loading || !stats) {
        return <Card loading />;
    }

    const byStatus: Record<string, number> = stats.byStatus || {};
    const byLevel: Record<string, number> = stats.byLevel || {};
    const byIndustry: Record<string, number> = stats.byIndustry || {};
    const stages: Record<string, { count?: number; amount?: number }> = stats.stages || {};

    return (
        <div>
            <Row gutter={16} style={{ marginBottom: 16 }}>
                <Col span={6}>
                    <Card>
                        <Statistic title="客户总数" value={num(stats.totalCustomers)} prefix={<TeamOutlined />} />
                    </Card>
                </Col>
                <Col span={6}>
                    <Card>
                        <Statistic title="联系人" value={num(stats.totalContacts)} prefix={<ContactsOutlined />} />
                    </Card>
                </Col>
                <Col span={6}>
                    <Card>
                        <Statistic title="商机总数 / 进行中"
                                   value={num(stats.totalOpportunities)}
                                   suffix={`/ ${num(stats.openOpportunities)}`}
                                   prefix={<RiseOutlined />} />
                    </Card>
                </Col>
                <Col span={6}>
                    <Card>
                        <Statistic title="赢单金额" value={num(stats.wonAmount)}
                                   precision={2}
                                   prefix={<DollarOutlined />} />
                    </Card>
                </Col>
            </Row>

            <Row gutter={16} style={{ marginBottom: 16 }}>
                <Col span={4}>
                    <Card>
                        <Statistic title="线索 / 已转化" value={num(stats.totalLeads)}
                                   suffix={`/ ${num(stats.convertedLeads)}`}
                                   prefix={<UserAddOutlined />} />
                    </Card>
                </Col>
                <Col span={5}>
                    <Card>
                        <Statistic title="合同总额 / 执行中" value={num(stats.contractAmount)}
                                   precision={2}
                                   suffix={`/ ${num(stats.activeContractAmount)}`}
                                   prefix={<FileDoneOutlined />} />
                    </Card>
                </Col>
                <Col span={5}>
                    <Card>
                        <Statistic title="已回款 / 待回款" value={num(stats.receivedPaymentAmount)}
                                   precision={2}
                                   suffix={`/ ${num(stats.pendingPaymentAmount)}`}
                                   prefix={<AccountBookOutlined />} />
                    </Card>
                </Col>
                <Col span={5}>
                    <Card>
                        <Statistic title="任务 / 待办" value={num(stats.totalTasks)}
                                   suffix={`/ ${num(stats.pendingTasks)}`}
                                   prefix={<CheckSquareOutlined />} />
                    </Card>
                </Col>
                <Col span={5}>
                    <Card>
                        <Statistic title="工单 / 未关闭" value={num(stats.totalTickets)}
                                   suffix={`/ ${num(stats.openTickets)}`}
                                   prefix={<CustomerServiceOutlined />} />
                    </Card>
                </Col>
            </Row>

            <Row gutter={16} style={{ marginBottom: 16 }}>
                <Col span={8}>
                    <Card title="客户状态分布">
                        <Space direction="vertical" style={{ width: '100%' }}>
                            {Object.keys(STATUS_LABEL).map((k) => (
                                <div key={k} style={{ display: 'flex', justifyContent: 'space-between' }}>
                                    <Tag color={STATUS_COLOR[k]}>{STATUS_LABEL[k]}</Tag>
                                    <span style={{ fontWeight: 600 }}>{num(byStatus[k])}</span>
                                </div>
                            ))}
                        </Space>
                    </Card>
                </Col>
                <Col span={8}>
                    <Card title="客户等级分布">
                        <Table
                            size="small"
                            rowKey="key"
                            pagination={false}
                            dataSource={Object.entries(byLevel).map(([key, value]) => ({ key, value }))}
                            locale={{ emptyText: <EmptyState title="暂无数据" /> }}
                            columns={[
                                { title: '等级', dataIndex: 'key', render: (t) => <Tag color="blue">{t}</Tag> },
                                { title: '客户数', dataIndex: 'value', render: (v) => num(v) },
                            ]}
                        />
                    </Card>
                </Col>
                <Col span={8}>
                    <Card title="行业分布">
                        <Table
                            size="small"
                            rowKey="key"
                            pagination={false}
                            dataSource={Object.entries(byIndustry).map(([key, value]) => ({ key, value }))}
                            locale={{ emptyText: <EmptyState title="暂无数据" /> }}
                            columns={[
                                { title: '行业', dataIndex: 'key' },
                                { title: '客户数', dataIndex: 'value', render: (v) => num(v) },
                            ]}
                        />
                    </Card>
                </Col>
            </Row>

            <Row gutter={16}>
                <Col span={10}>
                    <Card title="商机阶段分布">
                        <Table
                            size="small"
                            rowKey="key"
                            pagination={false}
                            dataSource={Object.keys(STAGE_LABEL).map((k) => ({
                                key: k,
                                label: STAGE_LABEL[k],
                                count: stages[k]?.count ?? 0,
                                amount: stages[k]?.amount ?? 0,
                            }))}
                            columns={[
                                { title: '阶段', dataIndex: 'label', render: (t) => <Tag>{t}</Tag> },
                                { title: '数量', dataIndex: 'count', render: (v) => num(v) },
                                { title: '金额', dataIndex: 'amount', render: (v) => num(v).toFixed(2) },
                            ]}
                        />
                    </Card>
                </Col>
                <Col span={14}>
                    <Card
                        title="最近跟进记录"
                        extra={
                            <Space>
                                <Button icon={<ReloadOutlined />} onClick={load}>刷新</Button>
                                <Button type="primary" icon={<PlusOutlined />}
                                        onClick={() => navigate(`${base}/follows`)}>去跟进</Button>
                            </Space>
                        }
                    >
                        <Table
                            size="small"
                            rowKey="id"
                            pagination={false}
                            dataSource={stats.recentFollowRecords || []}
                            locale={{ emptyText: <EmptyState title="还没有跟进记录" /> }}
                            columns={[
                                {
                                    title: '时间', dataIndex: 'followTime', width: 160,
                                    render: (t) => t || '-',
                                },
                                {
                                    title: '方式', dataIndex: 'channel', width: 80,
                                    render: (c) => <Tag>{CHANNEL_LABEL[c] || c || '-'}</Tag>,
                                },
                                {
                                    title: '对象', dataIndex: 'targetType', width: 120,
                                    render: (t, r: any) => `${t === 'OPPORTUNITY' ? '商机' : '客户'}#${r.targetId}`,
                                },
                                { title: '内容', dataIndex: 'content', ellipsis: true },
                                { title: '跟进人', dataIndex: 'owner', width: 90, render: (t) => t || '-' },
                            ]}
                        />
                    </Card>
                </Col>
            </Row>
        </div>
    );
};

export default Dashboard;
