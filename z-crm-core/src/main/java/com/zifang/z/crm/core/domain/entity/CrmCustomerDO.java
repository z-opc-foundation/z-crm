package com.zifang.z.crm.core.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zifang.z.meta.api.annotation.BizField;
import com.zifang.z.meta.api.annotation.BizModel;

import java.io.Serializable;
import java.util.Date;

/**
 * CRM 客户.
 */
@BizModel(name = "z_crm_customer", module = "z-crm", description = "CRM 客户")
@TableName("z_crm_customer")
public class CrmCustomerDO implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String STATUS_POTENTIAL = "POTENTIAL";
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String STATUS_LOST = "LOST";

    @TableId(type = IdType.AUTO)
    @BizField(name = "主键ID", type = BizField.FieldType.INTEGER)
    private Long id;

    @BizField(name = "客户名称", type = BizField.FieldType.STRING, required = true)
    private String name;

    @BizField(name = "所属行业", type = BizField.FieldType.STRING)
    private String industry;

    /** 客户等级 A/B/C */
    @BizField(name = "客户等级", type = BizField.FieldType.STRING)
    private String level;

    /** 状态 POTENTIAL|ACTIVE|INACTIVE|LOST */
    @BizField(name = "状态", type = BizField.FieldType.STRING)
    private String status;

    @BizField(name = "负责人", type = BizField.FieldType.STRING)
    private String owner;

    @BizField(name = "电话", type = BizField.FieldType.STRING)
    private String phone;

    @BizField(name = "邮箱", type = BizField.FieldType.STRING)
    private String email;

    @BizField(name = "地址", type = BizField.FieldType.STRING)
    private String address;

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
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}
