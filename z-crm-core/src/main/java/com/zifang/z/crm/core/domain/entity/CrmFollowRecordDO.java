package com.zifang.z.crm.core.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zifang.z.meta.api.annotation.BizField;
import com.zifang.z.meta.api.annotation.BizModel;

import java.io.Serializable;
import java.util.Date;

/**
 * CRM 跟进记录.
 */
@BizModel(name = "z_crm_follow_record", module = "z-crm", description = "CRM 跟进记录")
@TableName("z_crm_follow_record")
public class CrmFollowRecordDO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @BizField(name = "主键ID", type = BizField.FieldType.INTEGER)
    private Long id;

    /** 跟进对象类型 CUSTOMER|OPPORTUNITY */
    @BizField(name = "对象类型", type = BizField.FieldType.STRING)
    private String targetType;

    @BizField(name = "对象ID", type = BizField.FieldType.INTEGER)
    private Long targetId;

    /** 跟进方式 CALL|MEETING|EMAIL|NOTE|VISIT */
    @BizField(name = "跟进方式", type = BizField.FieldType.STRING)
    private String channel;

    @BizField(name = "跟进内容", type = BizField.FieldType.TEXT, required = true)
    private String content;

    @BizField(name = "跟进人", type = BizField.FieldType.STRING)
    private String owner;

    @BizField(name = "跟进时间", type = BizField.FieldType.DATETIME)
    private Date followTime;

    @BizField(name = "下次跟进时间", type = BizField.FieldType.DATETIME)
    private Date nextFollowTime;

    @BizField(name = "创建时间", type = BizField.FieldType.DATETIME)
    private Date createTime;

    @BizField(name = "更新时间", type = BizField.FieldType.DATETIME)
    private Date updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public Date getFollowTime() { return followTime; }
    public void setFollowTime(Date followTime) { this.followTime = followTime; }
    public Date getNextFollowTime() { return nextFollowTime; }
    public void setNextFollowTime(Date nextFollowTime) { this.nextFollowTime = nextFollowTime; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}
