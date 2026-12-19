import React, { useEffect, useState } from 'react';
import { Button, Card, Form, Input, message, Modal, Popconfirm, Select, Space, Table, Tag } from 'antd';
import { DEFAULT_PAGINATION, EmptyState } from '@yuku123/z-frontend-common/ui';
import { PlusOutlined, ReloadOutlined, UserAddOutlined } from '@ant-design/icons';
import { leadApi } from '../services/api';

const STATUS: Record<string, { label: string; color: string }> = {
    NEW: { label: '新线索', color: 'default' },
    CONTACTED: { label: '已联系', color: 'blue' },
    QUALIFIED: { label: '已验证', color: 'cyan' },
    CONVERTED: { label: '已转化', color: 'success' },
    INVALID: { label: '无效', color: 'error' },
};
const SOURCE_OPTIONS = [
    { value: 'WEBSITE', label: '官网' },
    { value: 'REFERRAL', label: '转介绍' },
    { value: 'EXHIBITION', label: '展会' },
    { value: 'AD', label: '广告' },
    { value: 'OTHER', label: '其他' },
];

/** 线索管理：路径 /z-crm/leads（录入 -> 跟进 -> 转客户 + 联系人） */
const LeadList: React.FC = () => {
    const [rows, setRows] = useState<any[]>([]);
    const [loading, setLoading] = useState(false);
    const [modalOpen, setModalOpen] = useState(false);
    const [editing, setEditing] = useState<any>(null);
    const [convertOpen, setConvertOpen] = useState(false);
    const [convertLead, setConvertLead] = useState<any>(null);
    const [filters, setFilters] = useState<{ keyword?: string; status?: string; source?: string }>({});
    const [form] = Form.useForm();
    const [convertForm] = Form.useForm();

    const load = async () => {
        setLoading(true);
        try {
            const data = await leadApi.list({
                keyword: filters.keyword || undefined,
                status: filters.status || undefined,
                source: filters.source || undefined,
            });
            setRows(Array.isArray(data) ? data : []);
        } catch (e: any) {
            message.error('加载失败: ' + (e?.message || e));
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
        form.setFieldsValue({ status: 'NEW', source: 'WEBSITE' });
        setModalOpen(true);
    };

    const handleEdit = (r: any) => {
        setEditing(r);
        form.setFieldsValue(r);
        setModalOpen(true);
    };

    const handleSave = async () => {
        try {
            const v = await form.validateFields();
            if (editing) {
                await leadApi.update(editing.id, v);
                message.success('更新成功');
            } else {
                await leadApi.add(v);
                message.success('新增成功');
            }
            setModalOpen(false);
            load();
        } catch (e: any) {
            if (e?.errorFields) return;
            message.error('保存失败: ' + (e?.message || e));
        }
    };

    const handleDelete = async (id: number) => {
        try {
            await leadApi.remove(id);
            message.success('删除成功');
            load();
        } catch (e: any) {
            message.error('删除失败: ' + (e?.message || e));
        }
    };

    const openConvert = (r: any) => {
        setConvertLead(r);
        convertForm.resetFields();
        convertForm.setFieldsValue({ name: r.name, phone: r.phone, email: r.email });
        setConvertOpen(true);
    };

    const handleConvert = async () => {
        try {
            const v = await convertForm.validateFields();
            await leadApi.convert(convertLead.id, v.name ? v : undefined);
            message.success('线索已转化为客户');
            setConvertOpen(false);
            load();
        } catch (e: any) {
            if (e?.errorFields) return;
            message.error('转化失败: ' + (e?.message || e));
        }
    };

    return (
        <div>
            <Card
                title={<Space><UserAddOutlined /> 线索管理</Space>}
                extra={
                    <Space wrap>
                        <Input.Search allowClear placeholder="搜名称 / 公司 / 电话" style={{ width: 200 }}
                                      onSearch={(v) => setFilters((f) => ({ ...f, keyword: v }))} />
                        <Select allowClear placeholder="状态" style={{ width: 110 }}
                                options={Object.entries(STATUS).map(([value, v]) => ({ value, label: v.label }))}
                                onChange={(v) => setFilters((f) => ({ ...f, status: v }))} />
                        <Select allowClear placeholder="来源" style={{ width: 110 }} options={SOURCE_OPTIONS}
                                onChange={(v) => setFilters((f) => ({ ...f, source: v }))} />
                        <Button icon={<ReloadOutlined />} onClick={load}>刷新</Button>
                        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增线索</Button>
                    </Space>
                }
            >
                <Table
                    rowKey="id"
                    dataSource={rows}
                    loading={loading}
                    pagination={{ ...DEFAULT_PAGINATION, pageSize: 20 }}
                    locale={{ emptyText: <EmptyState title="还没有线索" description="录入线索并跟进，合格后一键转客户" /> }}
                    columns={[
                        { title: 'ID', dataIndex: 'id', width: 60 },
                        { title: '线索名称', dataIndex: 'name', width: 140 },
                        { title: '公司', dataIndex: 'company', width: 160, render: (t) => t || '-' },
                        { title: '电话', dataIndex: 'phone', width: 130, render: (t) => t || '-' },
                        { title: '邮箱', dataIndex: 'email', width: 180, render: (t) => t || '-' },
                        { title: '来源', dataIndex: 'source', width: 90, render: (s) => SOURCE_OPTIONS.find((o) => o.value === s)?.label || s || '-' },
                        { title: '状态', dataIndex: 'status', width: 90, render: (s) => <Tag color={STATUS[s]?.color}>{STATUS[s]?.label || s}</Tag> },
                        { title: '负责人', dataIndex: 'owner', width: 90, render: (t) => t || '-' },
                        {
                            title: '操作', width: 210, fixed: 'right',
                            render: (_, r) => (
                                <Space size={0}>
                                    {r.status !== 'CONVERTED' && r.status !== 'INVALID' && (
                                        <Popconfirm title="确认转化为客户？" description="将生成客户档案（可选同时生成联系人）"
                                                    okText="转化" cancelText="取消" onConfirm={() => openConvert(r)}>
                                            <Button type="link" size="small">转客户</Button>
                                        </Popconfirm>
                                    )}
                                    <Button type="link" size="small" onClick={() => handleEdit(r)}>编辑</Button>
                                    {r.status !== 'CONVERTED' && (
                                        <Popconfirm title="确认删除该线索？" okText="删除" okButtonProps={{ danger: true }}
                                                    cancelText="取消" onConfirm={() => handleDelete(r.id)}>
                                            <Button type="link" size="small" danger>删除</Button>
                                        </Popconfirm>
                                    )}
                                </Space>
                            ),
                        },
                    ]}
                />
            </Card>

            <Modal title={editing ? '编辑线索' : '新增线索'} open={modalOpen} onCancel={() => setModalOpen(false)}
                   onOk={handleSave} destroyOnHidden width={560}>
                <Form form={form} layout="vertical">
                    <Form.Item name="name" label="线索名称" rules={[{ required: true, message: '请输入线索名称' }]}>
                        <Input placeholder="联系人姓名或线索标题" />
                    </Form.Item>
                    <Form.Item name="company" label="公司名称">
                        <Input placeholder="公司名称" />
                    </Form.Item>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="phone" label="电话"><Input placeholder="电话" /></Form.Item>
                        <Form.Item name="email" label="邮箱"><Input placeholder="邮箱" /></Form.Item>
                    </Space>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="source" label="来源">
                            <Select style={{ width: 130 }} options={SOURCE_OPTIONS} />
                        </Form.Item>
                        <Form.Item name="status" label="状态">
                            <Select style={{ width: 130 }}
                                    options={Object.entries(STATUS).filter(([k]) => k !== 'CONVERTED')
                                        .map(([value, v]) => ({ value, label: v.label }))} />
                        </Form.Item>
                        <Form.Item name="owner" label="负责人"><Input placeholder="负责人" /></Form.Item>
                    </Space>
                    <Form.Item name="remark" label="备注">
                        <Input.TextArea rows={2} placeholder="备注" />
                    </Form.Item>
                </Form>
            </Modal>

            <Modal title="线索转客户" open={convertOpen} onCancel={() => setConvertOpen(false)}
                   onOk={handleConvert} destroyOnHidden width={480}>
                <Form form={convertForm} layout="vertical">
                    <Form.Item name="name" label="主要联系人姓名">
                        <Input placeholder="留空则不创建联系人" />
                    </Form.Item>
                    <Form.Item name="title" label="联系人职位">
                        <Input placeholder="如：采购经理" />
                    </Form.Item>
                    <Form.Item name="phone" label="联系人电话">
                        <Input />
                    </Form.Item>
                    <Form.Item name="email" label="联系人邮箱">
                        <Input />
                    </Form.Item>
                </Form>
            </Modal>
        </div>
    );
};

export default LeadList;
