import React, { useEffect, useState } from 'react';
import { Button, Card, Form, Input, InputNumber, message, Modal, Popconfirm, Select, Space, Table, Tag } from 'antd';
import { DEFAULT_PAGINATION, EmptyState, ErrorState, LoadingState } from '@yuku123/z-frontend-common/ui';
import { AccountBookOutlined, PlusOutlined, ReloadOutlined } from '@ant-design/icons';
import { CrudModal, errText } from '../spec';
import { contractApi, paymentApi } from '../services/api';

const STATUS: Record<string, { label: string; color: string }> = {
    PENDING: { label: '待回款', color: 'warning' },
    RECEIVED: { label: '已回款', color: 'success' },
};
const METHOD_OPTIONS = [
    { value: 'BANK', label: '银行转账' },
    { value: 'CASH', label: '现金' },
    { value: 'ALIPAY', label: '支付宝' },
    { value: 'WECHAT', label: '微信' },
    { value: 'OTHER', label: '其他' },
];

/** 回款管理：路径 /z-crm/payments（回款计划 / 确认收款 / 合同回款汇总） */
const PaymentList: React.FC = () => {
    const [rows, setRows] = useState<any[]>([]);
    const [contracts, setContracts] = useState<any[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [modalOpen, setModalOpen] = useState(false);
    const [editing, setEditing] = useState<any>(null);
    const [filters, setFilters] = useState<{ contractId?: number; status?: string }>({});
    const hasFilter = Object.values(filters).some((v) => v !== undefined && v !== null && v !== '');
    const [filterEpoch, setFilterEpoch] = useState(0);
    const clearFilters = () => {
        setFilters({});
        setFilterEpoch((n) => n + 1);
    };
    const [summary, setSummary] = useState<any>(null);
    const [form] = Form.useForm();

    const load = async () => {
        setLoading(true);
        try {
            const data = await paymentApi.list({
                contractId: filters.contractId,
                status: filters.status || undefined,
            });
            setRows(Array.isArray(data) ? data : []);
            setError(null);
            if (filters.contractId) {
                try {
                    setSummary(await paymentApi.contractSummary(filters.contractId));
                } catch {
                    setSummary(null);
                    message.warning('合同回款汇总加载失败，仅展示明细列表');
                }
            } else {
                setSummary(null);
            }
        } catch (e: any) {
            setError(errText(e));
        } finally {
            setLoading(false);
        }
    };

    const loadContracts = async () => {
        try {
            const data = await contractApi.list();
            setContracts(Array.isArray(data) ? data : []);
        } catch {
            message.warning('下拉主数据加载失败，名称可能显示为编号');
        }
    };

    useEffect(() => {
        load();
    }, [filters]);
    useEffect(() => {
        loadContracts();
    }, []);

    const contractLabel = (id: number) => {
        const c = contracts.find((x) => x.id === id);
        return c ? `${c.contractNo} ${c.title}` : `#${id}`;
    };

    const handleAdd = () => {
        setEditing(null);
        form.resetFields();
        form.setFieldsValue({ method: 'BANK', contractId: filters.contractId });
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
                await paymentApi.update(editing.id, v);
                message.success('更新成功');
            } else {
                await paymentApi.add(v);
                message.success('新增成功');
            }
            setModalOpen(false);
            load();
        } catch (e: any) {
            if (e?.errorFields) return;
            Modal.error({ title: '保存失败', content: errText(e) });
        }
    };

    const handleConfirm = async (id: number) => {
        try {
            await paymentApi.confirm(id);
            message.success('已确认收款');
            load();
        } catch (e: any) {
            Modal.error({ title: '确认失败', content: errText(e) });
        }
    };

    const handleDelete = async (id: number) => {
        try {
            await paymentApi.remove(id);
            message.success('删除成功');
            load();
        } catch (e: any) {
            Modal.error({ title: '删除失败', content: errText(e) });
        }
    };

    return (
        <div>
            <Card
                title={<Space><AccountBookOutlined /> 回款管理</Space>}
                extra={
                    <Space wrap>
                        <Select key={filterEpoch} allowClear showSearch optionFilterProp="label" placeholder="按合同筛选" style={{ width: 240 }}
                                options={contracts.map((c) => ({ value: c.id, label: `${c.contractNo} ${c.title}` }))}
                                onChange={(v) => setFilters((f) => ({ ...f, contractId: v }))} />
                        <Select key={filterEpoch} allowClear placeholder="状态" style={{ width: 110 }}
                                options={Object.entries(STATUS).map(([value, v]) => ({ value, label: v.label }))}
                                onChange={(v) => setFilters((f) => ({ ...f, status: v }))} />
                        <Button icon={<ReloadOutlined />} loading={loading} onClick={load}>刷新</Button>
                        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增</Button>
                    </Space>
                }
            >
                {summary && (
                    <div style={{ marginBottom: 12, padding: '8px 12px', background: '#f8fafc', borderRadius: 6 }}>
                        合同金额 <b>{Number(summary.contractAmount).toFixed(2)}</b> · 已回款 <b>{Number(summary.receivedAmount).toFixed(2)}</b> ·
                        待回款 <b>{Number(summary.pendingAmount).toFixed(2)}</b> · 未回款 <b>{Number(summary.unpaidAmount).toFixed(2)}</b>
                    </div>
                )}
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
                            title="还没有回款记录"
                            description="按合同登记回款计划并确认收款"
                            actionText="新增回款"
                            onAction={handleAdd}
                        />
                    ) }}
                    columns={[
                        { title: 'ID', dataIndex: 'id', width: 60 },
                        { title: '回款单号', dataIndex: 'paymentNo', width: 190 },
                        { title: '合同', dataIndex: 'contractId', render: (id) => contractLabel(id) },
                        { title: '金额', dataIndex: 'amount', width: 110, render: (v) => Number(v ?? 0).toFixed(2) },
                        { title: '回款日期', dataIndex: 'paymentDate', width: 120, render: (t) => t || '—' },
                        { title: '方式', dataIndex: 'method', width: 90, render: (m) => METHOD_OPTIONS.find((o) => o.value === m)?.label || m || '—' },
                        { title: '状态', dataIndex: 'status', width: 90, render: (s) => <Tag color={STATUS[s]?.color}>{STATUS[s]?.label || s}</Tag> },
                        { title: '发票号', dataIndex: 'invoiceNo', width: 120, render: (t) => t || '—' },
                        {
                            title: '操作', width: 200, fixed: 'right',
                            render: (_, r) => (
                                <Space size={0}>
                                    {r.status === 'PENDING' && (
                                        <Popconfirm title={`确认回款「${r.paymentNo || ('#' + r.id)}」收款？`} description="确认后状态变为已回款" okText="确认" cancelText="取消"
                                                    onConfirm={() => handleConfirm(r.id)}>
                                            <Button type="link" size="small">确认收款</Button>
                                        </Popconfirm>
                                    )}
                                    <Button type="link" size="small" onClick={() => handleEdit(r)}>编辑</Button>
                                    <Popconfirm title={`删除回款记录「${r.paymentNo || ('#' + r.id)}」？`} description="删除后不可恢复。" okText="删除" okButtonProps={{ danger: true }} cancelText="取消"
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

            <CrudModal form={form} title={editing ? '编辑回款' : '新增回款'} open={modalOpen} onClose={() => setModalOpen(false)} onOk={handleSave} width={520}>
                <Form form={form} layout="vertical">
                    <Form.Item name="contractId" label="合同" rules={[{ required: true, message: '请选择合同' }]}>
                        <Select showSearch optionFilterProp="label" placeholder="选择合同"
                                options={contracts.map((c) => ({ value: c.id, label: `${c.contractNo} ${c.title}` }))} />
                    </Form.Item>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="amount" label="回款金额" rules={[{ required: true, message: '请输入金额' }]}>
                            <InputNumber min={0.01} precision={2} style={{ width: 150 }} />
                        </Form.Item>
                        <Form.Item name="method" label="回款方式">
                            <Select style={{ width: 130 }} options={METHOD_OPTIONS} />
                        </Form.Item>
                        <Form.Item name="invoiceNo" label="发票号"><Input /></Form.Item>
                    </Space>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="owner" label="经办人"><Input /></Form.Item>
                        <Form.Item name="paymentDate" label="回款日期"><Input placeholder="YYYY-MM-DD" style={{ width: 140 }} /></Form.Item>
                    </Space>
                    <Form.Item name="remark" label="备注"><Input.TextArea rows={2} /></Form.Item>
                </Form>
            </CrudModal>
        </div>
    );
};

export default PaymentList;
