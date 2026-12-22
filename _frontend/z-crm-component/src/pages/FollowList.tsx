import React, { useEffect, useState } from 'react';
import { Button, Card, Form, Input, message, Modal, Popconfirm, Radio, Select, Space, Table, Tag } from 'antd';
import { DEFAULT_PAGINATION, EmptyState, ErrorState, LoadingState } from '@yuku123/z-frontend-common/ui';
import { MessageOutlined, PlusOutlined, ReloadOutlined } from '@ant-design/icons';
import { CrudModal, errText } from '../spec';
import { customerApi, followApi, opportunityApi } from '../services/api';

const CHANNEL_OPTIONS = [
    { value: 'CALL', label: '电话' },
    { value: 'MEETING', label: '会议' },
    { value: 'EMAIL', label: '邮件' },
    { value: 'NOTE', label: '备注' },
    { value: 'VISIT', label: '拜访' },
];
const CHANNEL_LABEL: Record<string, string> = Object.fromEntries(CHANNEL_OPTIONS.map((o) => [o.value, o.label]));

/** 跟进记录：路径 /z-crm/follows */
const FollowList: React.FC = () => {
    const [rows, setRows] = useState<any[]>([]);
    const [customers, setCustomers] = useState<any[]>([]);
    const [opportunities, setOpportunities] = useState<any[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [modalOpen, setModalOpen] = useState(false);
    const [editing, setEditing] = useState<any>(null);
    const [filters, setFilters] = useState<{ targetType?: string; targetId?: number }>({});
    const hasFilter = Object.values(filters).some((v) => v !== undefined && v !== null && v !== '');
    const [filterEpoch, setFilterEpoch] = useState(0);
    const clearFilters = () => {
        setFilters({});
        setFilterEpoch((n) => n + 1);
    };
    const [form] = Form.useForm();
    const targetType = Form.useWatch('targetType', form);

    const load = async () => {
        setLoading(true);
        try {
            const data = await followApi.list({
                targetType: filters.targetType || undefined,
                targetId: filters.targetId,
            });
            setRows(Array.isArray(data) ? data : []);
            setError(null);
        } catch (e: any) {
            setError(errText(e));
        } finally {
            setLoading(false);
        }
    };

    const loadTargets = async () => {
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
        loadTargets();
    }, []);

    const targetLabel = (type: string, id: number) => {
        if (type === 'OPPORTUNITY') {
            const o = opportunities.find((x) => x.id === id);
            return o ? `商机: ${o.name}` : `商机 #${id}`;
        }
        const c = customers.find((x) => x.id === id);
        return c ? `客户: ${c.name}` : `客户 #${id}`;
    };

    const handleAdd = () => {
        setEditing(null);
        form.resetFields();
        form.setFieldsValue({ targetType: 'CUSTOMER', channel: 'NOTE' });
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
                await followApi.update(editing.id, v);
                message.success('更新成功');
            } else {
                await followApi.add(v);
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
            await followApi.remove(id);
            message.success('删除成功');
            load();
        } catch (e: any) {
            Modal.error({ title: '删除失败', content: errText(e) });
        }
    };

    const targetOptions = (type: string) =>
        (type === 'OPPORTUNITY' ? opportunities : customers).map((x) => ({ value: x.id, label: x.name }));

    return (
        <div>
            <Card
                title={<Space><MessageOutlined /> 跟进记录</Space>}
                extra={
                    <Space wrap>
                        <Select key={filterEpoch}
                            allowClear
                            placeholder="对象类型"
                            style={{ width: 120 }}
                            options={[{ value: 'CUSTOMER', label: '客户' }, { value: 'OPPORTUNITY', label: '商机' }]}
                            onChange={(v) => setFilters((f) => ({ ...f, targetType: v, targetId: undefined }))}
                        />
                        <Select key={filterEpoch}
                            allowClear
                            showSearch
                            optionFilterProp="label"
                            placeholder="按对象筛选"
                            style={{ width: 200 }}
                            options={targetOptions(filters.targetType || 'CUSTOMER')}
                            onChange={(v) => setFilters((f) => ({ ...f, targetId: v }))}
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
                            title="还没有跟进记录"
                            description="记录每一次客户沟通"
                            actionText="新增跟进"
                            onAction={handleAdd}
                        />
                    ) }}
                    columns={[
                        { title: 'ID', dataIndex: 'id', width: 60 },
                        {
                            title: '跟进对象', width: 220,
                            render: (_, r) => targetLabel(r.targetType, r.targetId),
                        },
                        {
                            title: '方式', dataIndex: 'channel', width: 90,
                            render: (c) => <Tag>{CHANNEL_LABEL[c] || c || '—'}</Tag>,
                        },
                        { title: '跟进内容', dataIndex: 'content', ellipsis: true },
                        { title: '跟进人', dataIndex: 'owner', width: 100, render: (t) => t || '—' },
                        { title: '跟进时间', dataIndex: 'followTime', width: 170, render: (t) => t || '—' },
                        {
                            title: '操作', width: 140, fixed: 'right',
                            render: (_, r) => (
                                <Space>
                                    <Button type="link" size="small" onClick={() => handleEdit(r)}>编辑</Button>
                                    <Popconfirm
                                        title={`删除跟进记录 #${r.id}？`}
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

            <CrudModal form={form} title={editing ? '编辑跟进记录' : '新增跟进记录'} open={modalOpen} onClose={() => setModalOpen(false)} onOk={handleSave} width={560}>
                <Form form={form} layout="vertical">
                    <Form.Item name="targetType" label="对象类型" rules={[{ required: true }]}>
                        <Radio.Group
                            options={[{ value: 'CUSTOMER', label: '客户' }, { value: 'OPPORTUNITY', label: '商机' }]}
                            onChange={() => form.setFieldValue('targetId', undefined)}
                        />
                    </Form.Item>
                    <Form.Item name="targetId" label="跟进对象" rules={[{ required: true, message: '请选择跟进对象' }]}>
                        <Select showSearch optionFilterProp="label" placeholder="选择对象"
                                options={targetOptions(targetType || 'CUSTOMER')} />
                    </Form.Item>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="channel" label="跟进方式">
                            <Select style={{ width: 130 }} options={CHANNEL_OPTIONS} />
                        </Form.Item>
                        <Form.Item name="owner" label="跟进人">
                            <Input placeholder="跟进人" />
                        </Form.Item>
                    </Space>
                    <Form.Item name="content" label="跟进内容" rules={[{ required: true, message: '请输入跟进内容' }]}>
                        <Input.TextArea rows={3} placeholder="记录本次沟通要点" />
                    </Form.Item>
                </Form>
            </CrudModal>
        </div>
    );
};

export default FollowList;
