import React, { useEffect, useState } from 'react';
import { Button, Card, DatePicker, Form, Input, InputNumber, message, Modal, Popconfirm, Select, Space, Table, Tag } from 'antd';
import { DEFAULT_PAGINATION, EmptyState, ErrorState, LoadingState } from '@yuku123/z-frontend-common/ui';
import { FileDoneOutlined, PlusOutlined, ReloadOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { CrudModal, errText } from '../spec';
import { contractApi, customerApi, opportunityApi } from '../services/api';

const STATUS: Record<string, { label: string; color: string }> = {
    DRAFT: { label: '草稿', color: 'default' },
    ACTIVE: { label: '执行中', color: 'success' },
    COMPLETED: { label: '已完成', color: 'blue' },
    TERMINATED: { label: '已终止', color: 'error' },
};

/** 合同管理：路径 /z-crm/contracts（合同 CRUD + 状态流转 + 回款明细） */
const ContractList: React.FC = () => {
    const [rows, setRows] = useState<any[]>([]);
    const [customers, setCustomers] = useState<any[]>([]);
    const [opportunities, setOpportunities] = useState<any[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [modalOpen, setModalOpen] = useState(false);
    const [editing, setEditing] = useState<any>(null);
    const [detailOpen, setDetailOpen] = useState(false);
    const [detail, setDetail] = useState<any>(null);
    const [payments, setPayments] = useState<any[]>([]);
    const [filters, setFilters] = useState<{ keyword?: string; customerId?: number; status?: string }>({});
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
            const data = await contractApi.list({
                keyword: filters.keyword || undefined,
                customerId: filters.customerId,
                status: filters.status || undefined,
            });
            setRows(Array.isArray(data) ? data : []);
            setError(null);
        } catch (e: any) {
            setError(errText(e));
        } finally {
            setLoading(false);
        }
    };

    const loadMasters = async () => {
        try {
            const [cs, os] = await Promise.all([customerApi.list(), opportunityApi.list()]);
            setCustomers(Array.isArray(cs) ? cs : []);
            setOpportunities(Array.isArray(os) ? os : []);
        } catch {
            message.warning('下拉主数据加载失败，名称可能显示为编号');
        }
    };

    useEffect(() => {
        load();
    }, [filters]);
    useEffect(() => {
        loadMasters();
    }, []);

    const customerName = (id: number) => customers.find((c) => c.id === id)?.name || `#${id}`;

    const handleAdd = () => {
        setEditing(null);
        form.resetFields();
        setModalOpen(true);
    };

    const handleEdit = (r: any) => {
        setEditing(r);
        form.resetFields();
        form.setFieldsValue({
            ...r,
            signDate: r.signDate ? dayjs(r.signDate) : undefined,
            startDate: r.startDate ? dayjs(r.startDate) : undefined,
            endDate: r.endDate ? dayjs(r.endDate) : undefined,
        });
        setModalOpen(true);
    };

    const handleSave = async () => {
        try {
            const v = await form.validateFields();
            const payload = {
                ...v,
                signDate: v.signDate ? v.signDate.format('YYYY-MM-DD') : undefined,
                startDate: v.startDate ? v.startDate.format('YYYY-MM-DD') : undefined,
                endDate: v.endDate ? v.endDate.format('YYYY-MM-DD') : undefined,
            };
            if (editing) {
                await contractApi.update(editing.id, payload);
                message.success('更新成功');
            } else {
                await contractApi.add(payload);
                message.success('新增成功');
            }
            setModalOpen(false);
            load();
        } catch (e: any) {
            if (e?.errorFields) return;
            Modal.error({ title: '保存失败', content: errText(e) });
        }
    };

    const handleStatus = async (id: number, status: string) => {
        try {
            await contractApi.changeStatus(id, status);
            message.success('状态已更新');
            load();
        } catch (e: any) {
            Modal.error({ title: '操作失败', content: errText(e) });
        }
    };

    const handleDelete = async (id: number) => {
        try {
            await contractApi.remove(id);
            message.success('删除成功');
            load();
        } catch (e: any) {
            Modal.error({ title: '删除失败', content: errText(e) });
        }
    };

    const openDetail = async (id: number) => {
        try {
            const d = await contractApi.get(id);
            setDetail(d);
            const rows = await contractApi.paymentSummary(id);
            setPayments(Array.isArray(rows) ? rows : []);
            setDetailOpen(true);
        } catch (e: any) {
            Modal.error({ title: '加载详情失败', content: errText(e) });
        }
    };

    return (
        <div>
            <Card
                title={<Space><FileDoneOutlined /> 合同管理</Space>}
                extra={
                    <Space wrap>
                        <Input.Search key={filterEpoch} allowClear placeholder="搜编号 / 标题 / 负责人" style={{ width: 200 }}
                                      onSearch={(v) => setFilters((f) => ({ ...f, keyword: v }))} />
                        <Select key={filterEpoch} allowClear showSearch optionFilterProp="label" placeholder="客户" style={{ width: 160 }}
                                options={customers.map((c) => ({ value: c.id, label: c.name }))}
                                onChange={(v) => setFilters((f) => ({ ...f, customerId: v }))} />
                        <Select key={filterEpoch} allowClear placeholder="状态" style={{ width: 110 }}
                                options={Object.entries(STATUS).map(([value, v]) => ({ value, label: v.label }))}
                                onChange={(v) => setFilters((f) => ({ ...f, status: v }))} />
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
                            title="还没有合同"
                            description="从商机成交到合同回款全程可追溯"
                            actionText="新增合同"
                            onAction={handleAdd}
                        />
                    ) }}
                    columns={[
                        { title: 'ID', dataIndex: 'id', width: 60 },
                        { title: '合同编号', dataIndex: 'contractNo', width: 190 },
                        { title: '标题', dataIndex: 'title', ellipsis: true },
                        { title: '客户', dataIndex: 'customerId', width: 140, render: (id) => customerName(id) },
                        { title: '金额', dataIndex: 'amount', width: 110, render: (v) => Number(v ?? 0).toFixed(2) },
                        { title: '状态', dataIndex: 'status', width: 90, render: (s) => <Tag color={STATUS[s]?.color}>{STATUS[s]?.label || s}</Tag> },
                        { title: '负责人', dataIndex: 'owner', width: 90, render: (t) => t || '—' },
                        {
                            title: '操作', width: 260, fixed: 'right',
                            render: (_, r) => (
                                <Space size={0}>
                                    <Button type="link" size="small" onClick={() => openDetail(r.id)}>详情</Button>
                                    {r.status === 'DRAFT' && (
                                        <Popconfirm title={`生效合同「${r.contractNo || r.title}」？`} description="生效后合同进入执行期，计入执行中合同金额。" okText="生效" cancelText="取消" onConfirm={() => handleStatus(r.id, 'ACTIVE')}>
                                            <Button type="link" size="small">生效</Button>
                                        </Popconfirm>
                                    )}
                                    {r.status === 'ACTIVE' && (
                                        <Popconfirm title={`完成合同「${r.contractNo || r.title}」？`} description="完成后合同标记为已完成并结项。" okText="完成" cancelText="取消" onConfirm={() => handleStatus(r.id, 'COMPLETED')}>
                                            <Button type="link" size="small">完成</Button>
                                        </Popconfirm>
                                    )}
                                    {(r.status === 'DRAFT' || r.status === 'ACTIVE') && (
                                        <Popconfirm title={`终止合同「${r.contractNo || r.title}」？`} description="终止后合同不可再执行，请确认已与客户达成一致。" okText="终止" cancelText="取消" onConfirm={() => handleStatus(r.id, 'TERMINATED')}>
                                            <Button type="link" size="small" danger>终止</Button>
                                        </Popconfirm>
                                    )}
                                    <Button type="link" size="small" onClick={() => handleEdit(r)}>编辑</Button>
                                    <Popconfirm title={`删除合同「${r.contractNo || r.title}」？`} description="删除后不可恢复。" okText="删除" okButtonProps={{ danger: true }} cancelText="取消"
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

            <CrudModal form={form} title={editing ? '编辑合同' : '新增合同'} open={modalOpen} onClose={() => setModalOpen(false)} onOk={handleSave} width={600}>
                <Form form={form} layout="vertical">
                    <Form.Item name="title" label="合同标题" rules={[{ required: true, message: '请输入合同标题' }]}>
                        <Input placeholder="合同标题" />
                    </Form.Item>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="customerId" label="客户" rules={[{ required: true, message: '请选择客户' }]}>
                            <Select showSearch optionFilterProp="label" style={{ width: 180 }} placeholder="选择客户"
                                    options={customers.map((c) => ({ value: c.id, label: c.name }))} />
                        </Form.Item>
                        <Form.Item name="opportunityId" label="关联商机">
                            <Select allowClear showSearch optionFilterProp="label" style={{ width: 180 }} placeholder="可选"
                                    options={opportunities.map((o) => ({ value: o.id, label: o.name }))} />
                        </Form.Item>
                        <Form.Item name="amount" label="合同金额">
                            <InputNumber min={0} precision={2} style={{ width: 130 }} />
                        </Form.Item>
                    </Space>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="signDate" label="签订日期"><DatePicker /></Form.Item>
                        <Form.Item name="startDate" label="开始日期"><DatePicker /></Form.Item>
                        <Form.Item name="endDate" label="结束日期"><DatePicker /></Form.Item>
                    </Space>
                    <Form.Item name="owner" label="负责人"><Input placeholder="负责人" /></Form.Item>
                    <Form.Item name="remark" label="备注"><Input.TextArea rows={2} /></Form.Item>
                </Form>
            </CrudModal>

            <Modal title="合同详情" open={detailOpen} onCancel={() => setDetailOpen(false)} footer={null}
                   destroyOnHidden width={640}>
                {detail && (
                    <>
                        <div style={{ marginBottom: 12 }}>
                            编号：<b>{detail.contractNo}</b> · 标题：{detail.title} · 客户：{customerName(detail.customerId)} ·
                            金额：{Number(detail.amount ?? 0).toFixed(2)} ·
                            状态：{STATUS[detail.status]?.label || detail.status}
                        </div>
                        <Table
                            size="small"
                            rowKey="id"
                            scroll={{ x: 'max-content' }}
                            // 豁免 §2.2/§18.8：弹窗内明细表，不分页
                            pagination={false}
                            dataSource={payments}
                            locale={{ emptyText: <EmptyState title="暂无回款记录" /> }}
                            columns={[
                                { title: '回款单号', dataIndex: 'paymentNo' },
                                { title: '金额', dataIndex: 'amount', width: 110, render: (v) => Number(v ?? 0).toFixed(2) },
                                { title: '日期', dataIndex: 'paymentDate', width: 120, render: (t) => t || '—' },
                                { title: '方式', dataIndex: 'method', width: 90, render: (t) => t || '—' },
                                {
                                    title: '状态', dataIndex: 'status', width: 90,
                                    render: (s) => <Tag color={s === 'RECEIVED' ? 'success' : 'warning'}>{s === 'RECEIVED' ? '已回款' : '待回款'}</Tag>,
                                },
                            ]}
                        />
                    </>
                )}
            </Modal>
        </div>
    );
};

export default ContractList;
