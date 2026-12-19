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
 * CRM 商机.
 */
@BizModel(name = "z_crm_opportunity", module = "z-crm", description = "CRM 商机")
@TableName("z_crm_opportunity")
public class CrmOpportunityDO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @BizField(name = "主键ID", type = BizField.FieldType.INTEGER)
    private Long id;

    @BizField(name = "商机名称", type = BizField.FieldType.STRING, required = true)
    private String name;

    @BizField(name = "所属客户ID", type = BizField.FieldType.INTEGER, required = true)
    private Long customerId;

    /** 预计金额 */
    @BizField(name = "预计金额", type = BizField.FieldType.DECIMAL)
    private BigDecimal amount;

    /** 阶段 LEAD|QUALIFIED|PROPOSAL|NEGOTIATION|WON|LOST */
    @BizField(name = "阶段", type = BizField.FieldType.STRING)
    private String stage;

    /** 赢单/输单概率 0-100 */
    @BizField(name = "概率", type = BizField.FieldType.INTEGER)
    private Integer probability;

    @BizField(name = "预计成交日期", type = BizField.FieldType.DATE)
    private Date expectedCloseDate;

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
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public Integer getProbability() { return probability; }
    public void setProbability(Integer probability) { this.probability = probability; }
    public Date getExpectedCloseDate() { return expectedCloseDate; }
    public void setExpectedCloseDate(Date expectedCloseDate) { this.expectedCloseDate = expectedCloseDate; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}
