package com.zifang.z.crm.core.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zifang.z.meta.api.annotation.BizField;
import com.zifang.z.meta.api.annotation.BizModel;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * CRM 合同.
 */
@BizModel(name = "z_crm_contract", module = "z-crm", description = "CRM 合同")
@TableName("z_crm_contract")
public class CrmContractDO implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_TERMINATED = "TERMINATED";

    @TableId(type = IdType.AUTO)
    @BizField(name = "主键ID", type = BizField.FieldType.INTEGER)
    private Long id;

    @BizField(name = "合同编号", type = BizField.FieldType.STRING, required = true)
    private String contractNo;

    @BizField(name = "合同标题", type = BizField.FieldType.STRING, required = true)
    private String title;

    @BizField(name = "客户ID", type = BizField.FieldType.INTEGER, required = true)
    private Long customerId;

    @BizField(name = "关联商机ID", type = BizField.FieldType.INTEGER)
    private Long opportunityId;

    @BizField(name = "合同金额", type = BizField.FieldType.DECIMAL)
    private BigDecimal amount;

    @BizField(name = "签订日期", type = BizField.FieldType.DATE)
    private Date signDate;

    @BizField(name = "开始日期", type = BizField.FieldType.DATE)
    private Date startDate;

    @BizField(name = "结束日期", type = BizField.FieldType.DATE)
    private Date endDate;

    /** 状态 DRAFT|ACTIVE|COMPLETED|TERMINATED */
    @BizField(name = "状态", type = BizField.FieldType.STRING)
    private String status;

    @BizField(name = "负责人", type = BizField.FieldType.STRING)
    private String owner;

    @BizField(name = "备注", type = BizField.FieldType.TEXT)
    private String remark;

    @BizField(name = "创建时间", type = BizField.FieldType.DATETIME)
    private Date createTime;

    @BizField(name = "更新时间", type = BizField.FieldType.DATETIME)
    private Date updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getContractNo() { return contractNo; }
    public void setContractNo(String contractNo) { this.contractNo = contractNo; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Long getOpportunityId() { return opportunityId; }
    public void setOpportunityId(Long opportunityId) { this.opportunityId = opportunityId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Date getSignDate() { return signDate; }
    public void setSignDate(Date signDate) { this.signDate = signDate; }
    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }
    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}
