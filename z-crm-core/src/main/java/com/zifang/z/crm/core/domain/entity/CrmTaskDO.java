package com.zifang.z.crm.core.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zifang.z.meta.api.annotation.BizField;
import com.zifang.z.meta.api.annotation.BizModel;

import java.io.Serializable;
import java.util.Date;

/**
 * CRM 任务/待办.
 */
@BizModel(name = "z_crm_task", module = "z-crm", description = "CRM 任务待办")
@TableName("z_crm_task")
public class CrmTaskDO implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_DONE = "DONE";
    public static final String STATUS_CANCELLED = "CANCELLED";

    @TableId(type = IdType.AUTO)
    @BizField(name = "主键ID", type = BizField.FieldType.INTEGER)
    private Long id;

    @BizField(name = "任务标题", type = BizField.FieldType.STRING, required = true)
    private String title;

    /** 任务类型 CALL|MEETING|VISIT|EMAIL|OTHER */
    @BizField(name = "任务类型", type = BizField.FieldType.STRING)
    private String taskType;

    /** 关联对象类型 CUSTOMER|OPPORTUNITY|LEAD|CONTRACT */
    @BizField(name = "关联对象类型", type = BizField.FieldType.STRING)
    private String relatedType;

    @BizField(name = "关联对象ID", type = BizField.FieldType.INTEGER)
    private Long relatedId;

    @BizField(name = "截止时间", type = BizField.FieldType.DATETIME)
    private Date dueTime;

    @BizField(name = "负责人", type = BizField.FieldType.STRING)
    private String owner;

    /** 状态 PENDING|DONE|CANCELLED */
    @BizField(name = "状态", type = BizField.FieldType.STRING)
    private String status;

    @BizField(name = "完成时间", type = BizField.FieldType.DATETIME)
    private Date completedTime;

    @BizField(name = "备注", type = BizField.FieldType.TEXT)
    private String remark;

    @BizField(name = "创建时间", type = BizField.FieldType.DATETIME)
    private Date createTime;

    @BizField(name = "更新时间", type = BizField.FieldType.DATETIME)
    private Date updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }
    public String getRelatedType() { return relatedType; }
    public void setRelatedType(String relatedType) { this.relatedType = relatedType; }
    public Long getRelatedId() { return relatedId; }
    public void setRelatedId(Long relatedId) { this.relatedId = relatedId; }
    public Date getDueTime() { return dueTime; }
    public void setDueTime(Date dueTime) { this.dueTime = dueTime; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getCompletedTime() { return completedTime; }
    public void setCompletedTime(Date completedTime) { this.completedTime = completedTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}
