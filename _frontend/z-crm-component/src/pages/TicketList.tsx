import React, { useEffect, useState } from 'react';
import { Button, Card, Form, Input, message, Modal, Popconfirm, Select, Space, Table, Tag } from 'antd';
import { DEFAULT_PAGINATION, EmptyState, ErrorState, LoadingState } from '@yuku123/z-frontend-common/ui';
import { CustomerServiceOutlined, PlusOutlined, ReloadOutlined } from '@ant-design/icons';
import { CrudModal, errText } from '../spec';
import { customerApi, ticketApi } from '../services/api';

const STATUS: Record<string, { label: string; color: string }> = {
    OPEN: { label: '待处理', color: 'error' },
    PROCESSING: { label: '处理中', color: 'processing' },
    RESOLVED: { label: '已解决', color: 'success' },
    CLOSED: { label: '已关闭', color: 'default' },
};
const PRIORITY: Record<string, { label: string; color: string }> = {
    LOW: { label: '低', color: 'default' },
    MEDIUM: { label: '中', color: 'blue' },
    HIGH: { label: '高', color: 'orange' },
    URGENT: { label: '紧急', color: 'error' },
};

/** 售后工单：路径 /z-crm/tickets */
const TicketList: React.FC = () => {
    const [rows, setRows] = useState<any[]>([]);
    const [customers, setCustomers] = useState<any[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [modalOpen, setModalOpen] = useState(false);
    const [editing, setEditing] = useState<any>(null);
    const [resolveOpen, setResolveOpen] = useState(false);
    const [resolveTarget, setResolveTarget] = useState<any>(null);
    const [filters, setFilters] = useState<{ keyword?: string; customerId?: number; status?: string; priority?: string }>({});
    const hasFilter = Object.values(filters).some((v) => v !== undefined && v !== null && v !== '');
    const [filterEpoch, setFilterEpoch] = useState(0);
    const clearFilters = () => {
        setFilters({});
        setFilterEpoch((n) => n + 1);
    };
    const [form] = Form.useForm();
    const [resolveForm] = Form.useForm();

    const load = async () => {
        setLoading(true);
        try {
            const data = await ticketApi.list({
                keyword: filters.keyword || undefined,
                customerId: filters.customerId,
                status: filters.status || undefined,
                priority: filters.priority || undefined,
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
            message.warning('下拉主数据加载失败，名称可能显示为编号');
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
        form.setFieldsValue({ priority: 'MEDIUM', customerId: filters.customerId });
        setModalOpen(true);
    };

    const handleEdit = (r: any) => {
        setEditing(r);
        form.resetFields();
        form.setFieldsValue(r);
        setModalOpen(true);
    };

    const handleSave = async () => {
        try {
            const v = await form.validateFields();
            if (editing) {
                await ticketApi.update(editing.id, v);
                message.success('更新成功');
            } else {
                await ticketApi.add(v);
                message.success('新增成功');
            }
            setModalOpen(false);
            load();
        } catch (e: any) {
            if (e?.errorFields) return;
            Modal.error({ title: '保存失败', content: errText(e) });
        }
    };

    const openResolve = (r: any) => {
        setResolveTarget(r);
        resolveForm.resetFields();
        setResolveOpen(true);
    };

    const handleResolve = async () => {
        try {
            const v = await resolveForm.validateFields();
            await ticketApi.resolve(resolveTarget.id, v.resolution);
            message.success('工单已解决');
            setResolveOpen(false);
            load();
        } catch (e: any) {
            if (e?.errorFields) return;
            Modal.error({ title: '操作失败', content: errText(e) });
        }
    };

    const handleClose = async (id: number) => {
        try {
            await ticketApi.close(id);
            message.success('工单已关闭');
            load();
        } catch (e: any) {
            Modal.error({ title: '关闭失败', content: errText(e) });
        }
    };

    const handleDelete = async (id: number) => {
        try {
            await ticketApi.remove(id);
            message.success('删除成功');
            load();
        } catch (e: any) {
            Modal.error({ title: '删除失败', content: errText(e) });
        }
    };

    return (
        <div>
            <Card
                title={<Space><CustomerServiceOutlined /> 售后工单</Space>}
                extra={
                    <Space wrap>
                        <Input.Search key={filterEpoch} allowClear placeholder="搜工单号 / 标题 / 处理人" style={{ width: 210 }}
                                      onSearch={(v) => setFilters((f) => ({ ...f, keyword: v }))} />
                        <Select key={filterEpoch} allowClear showSearch optionFilterProp="label" placeholder="客户" style={{ width: 150 }}
                                options={customers.map((c) => ({ value: c.id, label: c.name }))}
                                onChange={(v) => setFilters((f) => ({ ...f, customerId: v }))} />
                        <Select key={filterEpoch} allowClear placeholder="状态" style={{ width: 110 }}
                                options={Object.entries(STATUS).map(([value, v]) => ({ value, label: v.label }))}
                                onChange={(v) => setFilters((f) => ({ ...f, status: v }))} />
                        <Select key={filterEpoch} allowClear placeholder="优先级" style={{ width: 100 }}
                                options={Object.entries(PRIORITY).map(([value, v]) => ({ value, label: v.label }))}
                                onChange={(v) => setFilters((f) => ({ ...f, priority: v }))} />
                        <Button icon={<ReloadOutlined />} loading={loading} onClick={load}>刷新</Button>
                        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新建工单</Button>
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
                            title="还没有工单"
                            description="记录客户售后请求并跟踪处理进度"
                            actionText="新建工单"
                            onAction={handleAdd}
                        />
                    ) }}
                    columns={[
                        { title: 'ID', dataIndex: 'id', width: 60 },
                        { title: '工单号', dataIndex: 'ticketNo', width: 180 },
                        { title: '客户', dataIndex: 'customerId', width: 130, render: (id) => customerName(id) },
                        { title: '标题', dataIndex: 'title', ellipsis: true },
                        { title: '优先级', dataIndex: 'priority', width: 80, render: (p) => <Tag color={PRIORITY[p]?.color}>{PRIORITY[p]?.label || p}</Tag> },
                        { title: '状态', dataIndex: 'status', width: 90, render: (s) => <Tag color={STATUS[s]?.color}>{STATUS[s]?.label || s}</Tag> },
                        { title: '处理人', dataIndex: 'assignee', width: 90, render: (t) => t || '—' },
                        {
                            title: '操作', width: 230, fixed: 'right',
                            render: (_, r) => (
                                <Space size={0}>
                                    {(r.status === 'OPEN' || r.status === 'PROCESSING') && (
                                        <Button type="link" size="small" onClick={() => openResolve(r)}>解决</Button>
                                    )}
                                    {r.status === 'RESOLVED' && (
                                        <Popconfirm title={`关闭工单「${r.ticketNo || r.title}」？`} description="关闭后工单不可再解决或修改，请确认客户问题已处理完毕。" okText="关闭" cancelText="取消" onConfirm={() => handleClose(r.id)}>
                                            <Button type="link" size="small">关闭</Button>
                                        </Popconfirm>
                                    )}
                                    <Button type="link" size="small" onClick={() => handleEdit(r)}>编辑</Button>
                                    <Popconfirm title={`删除工单「${r.ticketNo || r.title}」？`} description="删除后不可恢复。" okText="删除" okButtonProps={{ danger: true }} cancelText="取消"
                                                onConfirm={() => handleDelete(r.id)}>
                                        <Button type="link" size="small" danger>删除</Button>
                                    </Popconfirm>
                                </Space>
                            ),
                        },
                    ]}
                />
                )}
            </Card>

            <CrudModal form={form} title={editing ? '编辑工单' : '新建工单'} open={modalOpen} onClose={() => setModalOpen(false)} onOk={handleSave} width={560}>
                <Form form={form} layout="vertical">
                    <Form.Item name="customerId" label="客户" rules={[{ required: true, message: '请选择客户' }]}>
                        <Select showSearch optionFilterProp="label" placeholder="选择客户"
                                options={customers.map((c) => ({ value: c.id, label: c.name }))} />
                    </Form.Item>
                    <Form.Item name="title" label="标题" rules={[{ required: true, message: '请输入工单标题' }]}>
                        <Input placeholder="问题概要" />
                    </Form.Item>
                    <Form.Item name="content" label="问题描述"><Input.TextArea rows={3} /></Form.Item>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="priority" label="优先级">
                            <Select style={{ width: 120 }} options={Object.entries(PRIORITY).map(([value, v]) => ({ value, label: v.label }))} />
                        </Form.Item>
                        <Form.Item name="status" label="状态">
                            <Select style={{ width: 120 }} options={Object.entries(STATUS).map(([value, v]) => ({ value, label: v.label }))} />
                        </Form.Item>
                        <Form.Item name="assignee" label="处理人"><Input /></Form.Item>
                    </Space>
                    <Form.Item name="resolution" label="处理结果"><Input.TextArea rows={2} /></Form.Item>
                </Form>
            </CrudModal>

            <CrudModal form={resolveForm} title="解决工单" open={resolveOpen} onClose={() => setResolveOpen(false)} onOk={handleResolve} width={480}>
                <Form form={resolveForm} layout="vertical">
                    <Form.Item name="resolution" label="处理结果" rules={[{ required: true, message: '请填写处理结果' }]}>
                        <Input.TextArea rows={4} placeholder="说明问题原因与处理方案" />
                    </Form.Item>
                </Form>
            </CrudModal>
        </div>
    );
};

export default TicketList;
