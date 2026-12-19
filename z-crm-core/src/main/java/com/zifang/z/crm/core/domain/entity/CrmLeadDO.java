package com.zifang.z.crm.core.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zifang.z.meta.api.annotation.BizField;
import com.zifang.z.meta.api.annotation.BizModel;

import java.io.Serializable;
import java.util.Date;

/**
 * CRM 线索（潜在客户，合格后可转化 客户 + 联系人）.
 */
@BizModel(name = "z_crm_lead", module = "z-crm", description = "CRM 线索")
@TableName("z_crm_lead")
public class CrmLeadDO implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String STATUS_NEW = "NEW";
    public static final String STATUS_CONTACTED = "CONTACTED";
    public static final String STATUS_QUALIFIED = "QUALIFIED";
    public static final String STATUS_CONVERTED = "CONVERTED";
    public static final String STATUS_INVALID = "INVALID";

    @TableId(type = IdType.AUTO)
    @BizField(name = "主键ID", type = BizField.FieldType.INTEGER)
    private Long id;

    @BizField(name = "线索名称", type = BizField.FieldType.STRING, required = true)
    private String name;

    @BizField(name = "公司名称", type = BizField.FieldType.STRING)
    private String company;

    @BizField(name = "电话", type = BizField.FieldType.STRING)
    private String phone;

    @BizField(name = "邮箱", type = BizField.FieldType.STRING)
    private String email;

    /** 线索来源 WEBSITE|REFERRAL|EXHIBITION|AD|OTHER */
    @BizField(name = "来源", type = BizField.FieldType.STRING)
    private String source;

    /** 状态 NEW|CONTACTED|QUALIFIED|CONVERTED|INVALID */
    @BizField(name = "状态", type = BizField.FieldType.STRING)
    private String status;

    @BizField(name = "负责人", type = BizField.FieldType.STRING)
    private String owner;

    @BizField(name = "已转化客户ID", type = BizField.FieldType.INTEGER)
    private Long convertedCustomerId;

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
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public Long getConvertedCustomerId() { return convertedCustomerId; }
    public void setConvertedCustomerId(Long convertedCustomerId) { this.convertedCustomerId = convertedCustomerId; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}
