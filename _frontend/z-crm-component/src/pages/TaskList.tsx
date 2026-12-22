import React, { useEffect, useState } from 'react';
import { Button, Card, Form, Input, message, Modal, Popconfirm, Select, Space, Table, Tag } from 'antd';
import { DEFAULT_PAGINATION, EmptyState, ErrorState, LoadingState } from '@yuku123/z-frontend-common/ui';
import { CheckSquareOutlined, PlusOutlined, ReloadOutlined } from '@ant-design/icons';
import { CrudModal, errText } from '../spec';
import { taskApi } from '../services/api';

const STATUS: Record<string, { label: string; color: string }> = {
    PENDING: { label: '待办', color: 'warning' },
    DONE: { label: '已完成', color: 'success' },
    CANCELLED: { label: '已取消', color: 'default' },
};
const TASK_TYPES = [
    { value: 'CALL', label: '电话' },
    { value: 'MEETING', label: '会议' },
    { value: 'VISIT', label: '拜访' },
    { value: 'EMAIL', label: '邮件' },
    { value: 'OTHER', label: '其他' },
];
const RELATED_TYPES = [
    { value: 'CUSTOMER', label: '客户' },
    { value: 'OPPORTUNITY', label: '商机' },
    { value: 'LEAD', label: '线索' },
    { value: 'CONTRACT', label: '合同' },
];

/** 任务/待办：路径 /z-crm/tasks */
const TaskList: React.FC = () => {
    const [rows, setRows] = useState<any[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [modalOpen, setModalOpen] = useState(false);
    const [editing, setEditing] = useState<any>(null);
    const [filters, setFilters] = useState<{ status?: string; owner?: string }>({});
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
            const data = await taskApi.list({
                status: filters.status || undefined,
                owner: filters.owner || undefined,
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
        form.setFieldsValue({ taskType: 'CALL', relatedType: 'CUSTOMER' });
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
                await taskApi.update(editing.id, v);
                message.success('更新成功');
            } else {
                await taskApi.add(v);
                message.success('新增成功');
            }
            setModalOpen(false);
            load();
        } catch (e: any) {
            if (e?.errorFields) return;
            Modal.error({ title: '保存失败', content: errText(e) });
        }
    };

    const handleComplete = async (id: number) => {
        try {
            await taskApi.complete(id);
            message.success('任务已完成');
            load();
        } catch (e: any) {
            Modal.error({ title: '操作失败', content: errText(e) });
        }
    };

    const handleDelete = async (id: number) => {
        try {
            await taskApi.remove(id);
            message.success('删除成功');
            load();
        } catch (e: any) {
            Modal.error({ title: '删除失败', content: errText(e) });
        }
    };

    return (
        <div>
            <Card
                title={<Space><CheckSquareOutlined /> 任务待办</Space>}
                extra={
                    <Space wrap>
                        <Input.Search key={filterEpoch} allowClear placeholder="按负责人筛选" style={{ width: 160 }}
                                      onSearch={(v) => setFilters((f) => ({ ...f, owner: v || undefined }))} />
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
                            title="还没有任务"
                            description="创建待办任务，到期提醒不遗漏"
                            actionText="新增任务"
                            onAction={handleAdd}
                        />
                    ) }}
                    columns={[
                        { title: 'ID', dataIndex: 'id', width: 60 },
                        { title: '任务标题', dataIndex: 'title', ellipsis: true },
                        { title: '类型', dataIndex: 'taskType', width: 80, render: (t) => TASK_TYPES.find((o) => o.value === t)?.label || t || '—' },
                        {
                            title: '关联对象', width: 140,
                            render: (_, r) => (r.relatedType ? `${RELATED_TYPES.find((o) => o.value === r.relatedType)?.label || r.relatedType} #${r.relatedId ?? ''}` : '—'),
                        },
                        { title: '负责人', dataIndex: 'owner', width: 90, render: (t) => t || '—' },
                        { title: '截止时间', dataIndex: 'dueTime', width: 170, render: (t) => t || '—' },
                        { title: '状态', dataIndex: 'status', width: 90, render: (s) => <Tag color={STATUS[s]?.color}>{STATUS[s]?.label || s}</Tag> },
                        {
                            title: '操作', width: 190, fixed: 'right',
                            render: (_, r) => (
                                <Space size={0}>
                                    {r.status === 'PENDING' && (
                                        <Popconfirm title={`将任务「${r.title}」标记为已完成？`} description="完成后任务标记为已完成，不可再编辑。" okText="完成" cancelText="取消" onConfirm={() => handleComplete(r.id)}>
                                            <Button type="link" size="small">完成</Button>
                                        </Popconfirm>
                                    )}
                                    <Button type="link" size="small" onClick={() => handleEdit(r)}>编辑</Button>
                                    <Popconfirm title={`删除任务「${r.title}」？`} description="删除后不可恢复。" okText="删除" okButtonProps={{ danger: true }} cancelText="取消"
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

            <CrudModal form={form} title={editing ? '编辑任务' : '新增任务'} open={modalOpen} onClose={() => setModalOpen(false)} onOk={handleSave} width={540}>
                <Form form={form} layout="vertical">
                    <Form.Item name="title" label="任务标题" rules={[{ required: true, message: '请输入任务标题' }]}>
                        <Input placeholder="任务标题" />
                    </Form.Item>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="taskType" label="任务类型">
                            <Select style={{ width: 120 }} options={TASK_TYPES} />
                        </Form.Item>
                        <Form.Item name="relatedType" label="关联对象类型">
                            <Select allowClear style={{ width: 120 }} options={RELATED_TYPES} />
                        </Form.Item>
                        <Form.Item name="relatedId" label="关联对象 ID">
                            <Input style={{ width: 100 }} />
                        </Form.Item>
                    </Space>
                    <Space style={{ width: '100%' }} size={12}>
                        <Form.Item name="owner" label="负责人"><Input /></Form.Item>
                        <Form.Item name="dueTime" label="截止时间"><Input placeholder="YYYY-MM-DD HH:mm:ss" style={{ width: 180 }} /></Form.Item>
                    </Space>
                    <Form.Item name="remark" label="备注"><Input.TextArea rows={2} /></Form.Item>
                </Form>
            </CrudModal>
        </div>
    );
};

export default TaskList;
