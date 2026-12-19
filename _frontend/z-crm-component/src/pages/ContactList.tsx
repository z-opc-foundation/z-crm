import React, { useEffect, useState } from 'react';
import { Button, Card, Form, Input, message, Modal, Popconfirm, Select, Space, Table, Tag } from 'antd';
import { DEFAULT_PAGINATION, EmptyState } from '@yuku123/z-frontend-common/ui';
import { ContactsOutlined, PlusOutlined, ReloadOutlined } from '@ant-design/icons';
import { contactApi, customerApi } from '../services/api';

/** 联系人管理：路径 /z-crm/contacts */
const ContactList: React.FC = () => {
    const [rows, setRows] = useState<any[]>([]);
    const [customers, setCustomers] = useState<any[]>([]);
    const [loading, setLoading] = useState(false);
    const [modalOpen, setModalOpen] = useState(false);
    const [editing, setEditing] = useState<any>(null);
    const [filters, setFilters] = useState<{ customerId?: number; keyword?: string }>({});
    const [form] = Form.useForm();

    const load = async () => {
        setLoading(true);
        try {
            const data = await contactApi.list({
                customerId: filters.customerId,
                keyword: filters.keyword || undefined,
            });
            setRows(Array.isArray(data) ? data : []);
        } catch (e: any) {
            message.error('加载失败: ' + (e?.message || e));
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
        form.setFieldsValue({ isPrimary: 0, customerId: filters.customerId });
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
                await contactApi.update(editing.id, v);
                message.success('更新成功');
            } else {
                await contactApi.add(v);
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
            await contactApi.remove(id);
            message.success('删除成功');
            load();
        } catch (e: any) {
            message.error('删除失败: ' + (e?.message || e));
        }
    };

    const customerOptions = customers.map((c) => ({ value: c.id, label: c.name }));

    return (
        <div>
            <Card
                title={<Space><ContactsOutlined /> 联系人</Space>}
                extra={
                    <Space wrap>
                        <Select
                            allowClear
                            showSearch
                            optionFilterProp="label"
                            placeholder="按客户筛选"
                            style={{ width: 200 }}
                            options={customerOptions}
                            onChange={(v) => setFilters((f) => ({ ...f, customerId: v }))}
                        />
                        <Input.Search
                            allowClear
                            placeholder="搜姓名 / 电话 / 邮箱"
                            style={{ width: 220 }}
                            onSearch={(v) => setFilters((f) => ({ ...f, keyword: v }))}
                        />
                        <Button icon={<ReloadOutlined />} onClick={load}>刷新</Button>
                        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增联系人</Button>
                    </Space>
                }
            >
                <Table
                    rowKey="id"
                    dataSource={rows}
                    loading={loading}
                    pagination={{ ...DEFAULT_PAGINATION, pageSize: 20 }}
                    locale={{ emptyText: <EmptyState title="还没有联系人" description="先建客户，再给客户添加联系人" /> }}
                    columns={[
                        { title: 'ID', dataIndex: 'id', width: 60 },
                        { title: '所属客户', dataIndex: 'customerId', width: 180, render: (id) => customerName(id) },
                        {
                            title: '姓名', dataIndex: 'name', width: 120,
                            render: (t, r: any) => (
                                <Space>{t}{r.isPrimary === 1 && <Tag color="gold">主要</Tag>}</Space>
                            ),
                        },
                        { title: '职位', dataIndex: 'title', width: 120, render: (t) => t || '-' },
                        { title: '电话', dataIndex: 'phone', width: 140, render: (t) => t || '-' },
                        { title: '邮箱', dataIndex: 'email', width: 180, ellipsis: true, render: (t) => t || '-' },
                        { title: '备注', dataIndex: 'remark', ellipsis: true, render: (t) => t || '-' },
                        {
                            title: '操作', width: 140, fixed: 'right',
                            render: (_, r) => (
                                <Space>
                                    <Button type="link" size="small" onClick={() => handleEdit(r)}>编辑</Button>
                                    <Popconfirm
                                        title="确认删除该联系人？"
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
            </Card>

            <Modal title={editing ? '编辑联系人' : '新增联系人'} open={modalOpen}
                   onCancel={() => setModalOpen(false)} onOk={handleSave} destroyOnHidden width={560}>
                <Form form={form} layout="vertical">
                    <Form.Item name="customerId" label="所属客户" rules={[{ required: true, message: '请选择所属客户' }]}>
                        <Select showSearch optionFilterProp="label" placeholder="选择客户"
                                options={customerOptions} />
                    </Form.Item>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="name" label="姓名" rules={[{ required: true, message: '请输入姓名' }]}>
                            <Input placeholder="联系人姓名" />
                        </Form.Item>
                        <Form.Item name="title" label="职位">
                            <Input placeholder="如: CTO / 采购经理" />
                        </Form.Item>
                        <Form.Item name="isPrimary" label="主要联系人">
                            <Select style={{ width: 110 }}
                                    options={[{ value: 1, label: '是' }, { value: 0, label: '否' }]} />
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
                    <Form.Item name="remark" label="备注">
                        <Input.TextArea rows={2} />
                    </Form.Item>
                </Form>
            </Modal>
        </div>
    );
};

export default ContactList;
