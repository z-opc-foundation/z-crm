import React, { useEffect, useState } from 'react';
import { Button, Card, DatePicker, Form, Input, InputNumber, message, Modal, Popconfirm, Select, Space, Table, Tag } from 'antd';
import { DEFAULT_PAGINATION, EmptyState, ErrorState, LoadingState } from '@yuku123/z-frontend-common/ui';
import { PlusOutlined, ReloadOutlined, RiseOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { CrudModal, errText } from '../spec';
import { customerApi, opportunityApi } from '../services/api';

export const OPPORTUNITY_STAGES: Record<string, { label: string; color: string }> = {
    LEAD: { label: '线索', color: 'default' },
    QUALIFIED: { label: '已验证', color: 'blue' },
    PROPOSAL: { label: '方案', color: 'cyan' },
    NEGOTIATION: { label: '谈判', color: 'orange' },
    WON: { label: '赢单', color: 'success' },
    LOST: { label: '输单', color: 'error' },
};

const STAGE_OPTIONS = Object.entries(OPPORTUNITY_STAGES).map(([value, v]) => ({ value, label: v.label }));

/** 商机管理：路径 /z-crm/opportunities */
const OpportunityList: React.FC = () => {
    const [rows, setRows] = useState<any[]>([]);
    const [customers, setCustomers] = useState<any[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [modalOpen, setModalOpen] = useState(false);
    const [editing, setEditing] = useState<any>(null);
    const [filters, setFilters] = useState<{ keyword?: string; customerId?: number; stage?: string }>({});
    const hasFilter = Object.values(filters).some((v) => v !== undefined && v !== null && v !== '');
    const [filterEpoch, setFilterEpoch] = useState(0);
    const clearFilters = () => {
        setFilters({});
        setFilterEpoch((n) => n + 1);
    };
    const [form] = Form.useForm();

    const load = async () => {
        setLoading(true);
        try {
            const data = await opportunityApi.list({
                keyword: filters.keyword || undefined,
                customerId: filters.customerId,
                stage: filters.stage || undefined,
            });
            setRows(Array.isArray(data) ? data : []);
            setError(null);
        } catch (e: any) {
            setError(errText(e));
        } finally {
            setLoading(false);
        }
    };

    const loadCustomers = async () => {
        try {
            const data = await customerApi.list();
            setCustomers(Array.isArray(data) ? data : []);
        } catch {
            setCustomers([]);
            message.warning('客户下拉数据加载失败，列表仍可查看');
        }
    };

    useEffect(() => {
        load();
    }, [filters]);

    useEffect(() => {
        loadCustomers();
    }, []);

    const customerName = (id: number) => customers.find((c) => c.id === id)?.name || `#${id}`;

    const handleAdd = () => {
        setEditing(null);
        form.resetFields();
        form.setFieldsValue({ stage: 'LEAD', customerId: filters.customerId });
        setModalOpen(true);
    };

    const handleEdit = (r: any) => {
        setEditing(r);
        form.resetFields();
        form.setFieldsValue({
            ...r,
            expectedCloseDate: r.expectedCloseDate ? dayjs(r.expectedCloseDate) : undefined,
        });
        setModalOpen(true);
    };

    const handleSave = async () => {
        try {
            const v = await form.validateFields();
            const payload = {
                ...v,
                expectedCloseDate: v.expectedCloseDate ? v.expectedCloseDate.format('YYYY-MM-DD') : undefined,
            };
            if (editing) {
                await opportunityApi.update(editing.id, payload);
                message.success('更新成功');
            } else {
                await opportunityApi.add(payload);
                message.success('新增成功');
            }
            setModalOpen(false);
            load();
        } catch (e: any) {
            if (e?.errorFields) return;
            Modal.error({ title: '保存失败', content: errText(e) });
        }
    };

    const handleDelete = async (id: number) => {
        try {
            await opportunityApi.remove(id);
            message.success('删除成功');
            load();
        } catch (e: any) {
            Modal.error({ title: '删除失败', content: errText(e) });
        }
    };

    const customerOptions = customers.map((c) => ({ value: c.id, label: c.name }));

    return (
        <div>
            <Card
                title={<Space><RiseOutlined /> 商机管理</Space>}
                extra={
                    <Space wrap>
                        <Input.Search
                            allowClear
                            placeholder="搜商机名称"
                            style={{ width: 180 }}
                            onSearch={(v) => setFilters((f) => ({ ...f, keyword: v }))}
                        />
                        <Select key={filterEpoch}
                            allowClear
                            showSearch
                            optionFilterProp="label"
                            placeholder="按客户筛选"
                            style={{ width: 180 }}
                            options={customerOptions}
                            onChange={(v) => setFilters((f) => ({ ...f, customerId: v }))}
                        />
                        <Select key={filterEpoch}
                            allowClear
                            placeholder="阶段"
                            style={{ width: 110 }}
                            options={STAGE_OPTIONS}
                            onChange={(v) => setFilters((f) => ({ ...f, stage: v }))}
                        />
                        <Button icon={<ReloadOutlined />} loading={loading} onClick={load}>刷新</Button>
                        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增</Button>
                    </Space>
                }
            >
                {error ? (
                    <ErrorState title="加载失败" description={error} onRetry={load} />
                ) : loading && rows.length === 0 ? (
                    <LoadingState variant="table" rows={6} />
                ) : (
                <Table
                    rowKey="id"
                    size="small"
                    scroll={{ x: 'max-content' }}
                    dataSource={rows}
                    loading={loading}
                    pagination={{ ...DEFAULT_PAGINATION, pageSize: 20, showSizeChanger: true}}
                    locale={{ emptyText: hasFilter ? (
                        <EmptyState
                            title="没有匹配的记录"
                            description="换个筛选条件试试，或清空过滤查看全部。"
                            actionText="清空过滤"
                            onAction={clearFilters}
                        />
                    ) : (
                        <EmptyState
                            title="还没有商机"
                            description="从一条线索开始跟踪"
                            actionText="新增商机"
                            onAction={handleAdd}
                        />
                    ) }}
                    columns={[
                        { title: 'ID', dataIndex: 'id', width: 60 },
                        { title: '商机名称', dataIndex: 'name', width: 200 },
                        { title: '所属客户', dataIndex: 'customerId', width: 160, render: (id) => customerName(id) },
                        {
                            title: '预计金额', dataIndex: 'amount', width: 130,
                            render: (v) => (v != null ? Number(v).toFixed(2) : '—'),
                        },
                        {
                            title: '阶段', dataIndex: 'stage', width: 100,
                            render: (s) => {
                                const cfg = OPPORTUNITY_STAGES[s];
                                return cfg ? <Tag color={cfg.color}>{cfg.label}</Tag> : (s || '—');
                            },
                        },
                        { title: '概率', dataIndex: 'probability', width: 80, render: (v) => (v != null ? `${v}%` : '—') },
                        { title: '预计成交', dataIndex: 'expectedCloseDate', width: 120, render: (t) => (t ? String(t).slice(0, 10) : '—') },
                        { title: '负责人', dataIndex: 'owner', width: 100, render: (t) => t || '—' },
                        {
                            title: '操作', width: 140, fixed: 'right',
                            render: (_, r) => (
                                <Space>
                                    <Button type="link" size="small" onClick={() => handleEdit(r)}>编辑</Button>
                                    <Popconfirm
                                        title={`删除商机「${r.name}」？`}
                                        description="删除后不可恢复。" okText="删除"
                                        okButtonProps={{ danger: true }}
                                        cancelText="取消"
                                        onConfirm={() => handleDelete(r.id)}
                                    >
                                        <Button type="link" size="small" danger>删除</Button>
                                    </Popconfirm>
                                </Space>
                            ),
                        },
                    ]}
                />
                )}
            </Card>

            <CrudModal form={form} title={editing ? '编辑商机' : '新增商机'} open={modalOpen} onClose={() => setModalOpen(false)} onOk={handleSave} width={580}>
                <Form form={form} layout="vertical">
                    <Form.Item name="name" label="商机名称" rules={[{ required: true, message: '请输入商机名称' }]}>
                        <Input placeholder="如: 年度框架合作协议" />
                    </Form.Item>
                    <Form.Item name="customerId" label="所属客户" rules={[{ required: true, message: '请选择所属客户' }]}>
                        <Select showSearch optionFilterProp="label" placeholder="选择客户" options={customerOptions} />
                    </Form.Item>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="amount" label="预计金额">
                            <InputNumber min={0} precision={2} style={{ width: 160 }} />
                        </Form.Item>
                        <Form.Item name="stage" label="阶段">
                            <Select style={{ width: 130 }} options={STAGE_OPTIONS} />
                        </Form.Item>
                        <Form.Item name="probability" label="概率 (%)">
                            <InputNumber min={0} max={100} style={{ width: 110 }} />
                        </Form.Item>
                    </Space>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="expectedCloseDate" label="预计成交日期">
                            <DatePicker style={{ width: 180 }} />
                        </Form.Item>
                        <Form.Item name="owner" label="负责人">
                            <Input placeholder="负责人" />
                        </Form.Item>
                    </Space>
                    <Form.Item name="remark" label="备注">
                        <Input.TextArea rows={2} />
                    </Form.Item>
                </Form>
            </CrudModal>
        </div>
    );
};

export default OpportunityList;
