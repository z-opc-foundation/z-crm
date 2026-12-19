package com.zifang.z.crm.core.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zifang.z.meta.api.annotation.BizField;
import com.zifang.z.meta.api.annotation.BizModel;

import java.io.Serializable;
import java.util.Date;

/**
 * CRM 工单（售后服务请求）.
 */
@BizModel(name = "z_crm_ticket", module = "z-crm", description = "CRM 售后工单")
@TableName("z_crm_ticket")
public class CrmTicketDO implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_RESOLVED = "RESOLVED";
    public static final String STATUS_CLOSED = "CLOSED";

    @TableId(type = IdType.AUTO)
    @BizField(name = "主键ID", type = BizField.FieldType.INTEGER)
    private Long id;

    @BizField(name = "工单号", type = BizField.FieldType.STRING, required = true)
    private String ticketNo;

    @BizField(name = "客户ID", type = BizField.FieldType.INTEGER, required = true)
    private Long customerId;

    @BizField(name = "标题", type = BizField.FieldType.STRING, required = true)
    private String title;

    @BizField(name = "问题描述", type = BizField.FieldType.TEXT)
    private String content;

    /** 优先级 LOW|MEDIUM|HIGH|URGENT */
    @BizField(name = "优先级", type = BizField.FieldType.STRING)
    private String priority;

    /** 状态 OPEN|PROCESSING|RESOLVED|CLOSED */
    @BizField(name = "状态", type = BizField.FieldType.STRING)
    private String status;

    @BizField(name = "处理人", type = BizField.FieldType.STRING)
    private String assignee;

    @BizField(name = "处理结果", type = BizField.FieldType.TEXT)
    private String resolution;

    @BizField(name = "关闭时间", type = BizField.FieldType.DATETIME)
    private Date closedTime;

    @BizField(name = "创建时间", type = BizField.FieldType.DATETIME)
    private Date createTime;

    @BizField(name = "更新时间", type = BizField.FieldType.DATETIME)
    private Date updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTicketNo() { return ticketNo; }
    public void setTicketNo(String ticketNo) { this.ticketNo = ticketNo; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAssignee() { return assignee; }
    public void setAssignee(String assignee) { this.assignee = assignee; }
    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }
    public Date getClosedTime() { return closedTime; }
    public void setClosedTime(Date closedTime) { this.closedTime = closedTime; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}
