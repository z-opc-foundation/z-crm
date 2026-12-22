import React, { useEffect, useState } from 'react';
import { Button, Card, Form, Input, message, Modal, Popconfirm, Select, Space, Table, Tag } from 'antd';
import { DEFAULT_PAGINATION, EmptyState, ErrorState, LoadingState } from '@yuku123/z-frontend-common/ui';
import { PlusOutlined, ReloadOutlined, TeamOutlined } from '@ant-design/icons';
import { CrudModal, errText } from '../spec';
import { customerApi } from '../services/api';

export const CUSTOMER_STATUS: Record<string, { label: string; color: string }> = {
    POTENTIAL: { label: '潜在客户', color: 'default' },
    ACTIVE: { label: '活跃客户', color: 'success' },
    INACTIVE: { label: '沉默客户', color: 'warning' },
    LOST: { label: '流失客户', color: 'error' },
};

/** 客户管理：路径 /z-crm/customers */
const CustomerList: React.FC = () => {
    const [rows, setRows] = useState<any[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [modalOpen, setModalOpen] = useState(false);
    const [editing, setEditing] = useState<any>(null);
    const [filters, setFilters] = useState<{ keyword?: string; status?: string; level?: string }>({});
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
            const data = await customerApi.list({
                keyword: filters.keyword || undefined,
                status: filters.status || undefined,
                level: filters.level || undefined,
            });
            setRows(Array.isArray(data) ? data : []);
            setError(null);
        } catch (e: any) {
            setError(errText(e));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        load();
    }, [filters]);

    const handleAdd = () => {
        setEditing(null);
        form.resetFields();
        form.setFieldsValue({ status: 'POTENTIAL', level: 'B' });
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
                await customerApi.update(editing.id, v);
                message.success('更新成功');
            } else {
                await customerApi.add(v);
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
            await customerApi.remove(id);
            message.success('删除成功');
            load();
        } catch (e: any) {
            Modal.error({ title: '删除失败', content: errText(e) });
        }
    };

    return (
        <div>
            <Card
                title={<Space><TeamOutlined /> 客户管理</Space>}
                extra={
                    <Space wrap>
                        <Input.Search
                            allowClear
                            placeholder="搜名称 / 行业 / 电话"
                            style={{ width: 220 }}
                            onSearch={(v) => setFilters((f) => ({ ...f, keyword: v }))}
                        />
                        <Select key={filterEpoch}
                            allowClear
                            placeholder="状态"
                            style={{ width: 120 }}
                            options={Object.entries(CUSTOMER_STATUS).map(([value, v]) => ({ value, label: v.label }))}
                            onChange={(v) => setFilters((f) => ({ ...f, status: v }))}
                        />
                        <Select key={filterEpoch}
                            allowClear
                            placeholder="等级"
                            style={{ width: 100 }}
                            options={['A', 'B', 'C'].map((v) => ({ value: v, label: `${v} 级` }))}
                            onChange={(v) => setFilters((f) => ({ ...f, level: v }))}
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
                    locale={{
                        emptyText: hasFilter ? (
                        <EmptyState
                            title="没有匹配的记录"
                            description="换个筛选条件试试，或清空过滤查看全部。"
                            actionText="清空过滤"
                            onAction={clearFilters}
                        />
                    ) : (
                        <EmptyState
                            title="还没有客户"
                            description="点击右上角「新增客户」开始建档"
                            actionText="新增客户"
                            onAction={handleAdd}
                        />
                    ),
                    }}
                    columns={[
                        { title: 'ID', dataIndex: 'id', width: 60 },
                        { title: '客户名称', dataIndex: 'name', width: 180 },
                        { title: '行业', dataIndex: 'industry', width: 120, render: (t) => t || '—' },
                        {
                            title: '等级', dataIndex: 'level', width: 80,
                            render: (t) => t ? <Tag color={t === 'A' ? 'red' : t === 'B' ? 'blue' : 'default'}>{t}</Tag> : '—',
                        },
                        {
                            title: '状态', dataIndex: 'status', width: 100,
                            render: (s) => {
                                const cfg = CUSTOMER_STATUS[s];
                                return cfg ? <Tag color={cfg.color}>{cfg.label}</Tag> : (s || '—');
                            },
                        },
                        { title: '负责人', dataIndex: 'owner', width: 100, render: (t) => t || '—' },
                        { title: '电话', dataIndex: 'phone', width: 140, render: (t) => t || '—' },
                        { title: '邮箱', dataIndex: 'email', width: 180, ellipsis: true, render: (t) => t || '—' },
                        {
                            title: '操作', width: 140, fixed: 'right',
                            render: (_, r) => (
                                <Space>
                                    <Button type="link" size="small" onClick={() => handleEdit(r)}>编辑</Button>
                                    <Popconfirm
                                        title={`删除客户「${r.name}」？`}
                                        description="客户下仍有联系人/商机时无法删除。"
                                        okText="删除"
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

            <CrudModal form={form} title={editing ? '编辑客户' : '新增客户'} open={modalOpen} onClose={() => setModalOpen(false)} onOk={handleSave} width={560}>
                <Form form={form} layout="vertical">
                    <Form.Item name="name" label="客户名称" rules={[{ required: true, message: '请输入客户名称' }]}>
                        <Input placeholder="如: 某某科技有限公司" />
                    </Form.Item>
                    <Form.Item name="industry" label="所属行业">
                        <Input placeholder="如: 软件 / 制造 / 零售" />
                    </Form.Item>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="level" label="等级">
                            <Select style={{ width: 140 }} options={['A', 'B', 'C'].map((v) => ({ value: v, label: `${v} 级` }))} />
                        </Form.Item>
                        <Form.Item name="status" label="状态">
                            <Select style={{ width: 140 }}
                                    options={Object.entries(CUSTOMER_STATUS).map(([value, v]) => ({ value, label: v.label }))} />
                        </Form.Item>
                        <Form.Item name="owner" label="负责人">
                            <Input placeholder="负责人" />
                        </Form.Item>
                    </Space>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="phone" label="电话">
                            <Input placeholder="联系电话" />
                        </Form.Item>
                        <Form.Item name="email" label="邮箱">
                            <Input placeholder="联系邮箱" />
                        </Form.Item>
                    </Space>
                    <Form.Item name="address" label="地址">
                        <Input placeholder="联系地址" />
                    </Form.Item>
                    <Form.Item name="remark" label="备注">
                        <Input.TextArea rows={2} />
                    </Form.Item>
                </Form>
            </CrudModal>
        </div>
    );
};

export default CustomerList;
