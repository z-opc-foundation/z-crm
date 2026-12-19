package com.zifang.z.crm.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zifang.z.crm.core.common.exception.CrmBusinessException;
import com.zifang.z.crm.core.domain.entity.CrmCustomerDO;
import com.zifang.z.crm.core.domain.entity.CrmFollowRecordDO;
import com.zifang.z.crm.core.domain.entity.CrmOpportunityDO;
import com.zifang.z.crm.core.domain.mapper.CrmCustomerMapper;
import com.zifang.z.crm.core.domain.mapper.CrmFollowRecordMapper;
import com.zifang.z.crm.core.domain.mapper.CrmOpportunityMapper;
import com.zifang.z.crm.core.service.CrmFollowRecordService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 跟进记录服务实现.
 */
@Service
public class CrmFollowRecordServiceImpl implements CrmFollowRecordService {

    @Resource
    private CrmFollowRecordMapper followRecordMapper;
    @Resource
    private CrmCustomerMapper customerMapper;
    @Resource
    private CrmOpportunityMapper opportunityMapper;

    @Override
    public List<CrmFollowRecordDO> list(String targetType, Long targetId) {
        QueryWrapper<CrmFollowRecordDO> qw = new QueryWrapper<>();
        if (StringUtils.hasText(targetType)) {
            qw.eq("target_type", targetType);
        }
        if (targetId != null) {
            qw.eq("target_id", targetId);
        }
        qw.orderByDesc("follow_time").orderByDesc("id");
        return followRecordMapper.selectList(qw);
    }

    @Override
    public CrmFollowRecordDO getById(Long id) {
        if (id == null) {
            throw new CrmBusinessException("跟进记录 ID 不能为空");
        }
        CrmFollowRecordDO record = followRecordMapper.selectById(id);
        if (record == null) {
            throw new CrmBusinessException(404, "跟进记录不存在: " + id);
        }
        return record;
    }

    @Override
    public CrmFollowRecordDO create(CrmFollowRecordDO record) {
        if (record == null) {
            throw new CrmBusinessException("跟进记录内容不能为空");
        }
        if (!StringUtils.hasText(record.getContent())) {
            throw new CrmBusinessException("跟进内容不能为空");
        }
        if (!StringUtils.hasText(record.getTargetType())) {
            record.setTargetType("CUSTOMER");
        }
        requireTarget(record.getTargetType(), record.getTargetId());
        if (!StringUtils.hasText(record.getChannel())) {
            record.setChannel("NOTE");
        }
        Date now = new Date();
        record.setId(null);
        if (record.getFollowTime() == null) {
            record.setFollowTime(now);
        }
        record.setCreateTime(now);
        record.setUpdateTime(now);
        followRecordMapper.insert(record);
        return record;
    }

    @Override
    public CrmFollowRecordDO update(Long id, CrmFollowRecordDO record) {
        CrmFollowRecordDO existing = getById(id);
        if (record == null) {
            throw new CrmBusinessException("更新内容不能为空");
        }
        if (record.getContent() != null) {
            if (!StringUtils.hasText(record.getContent())) {
                throw new CrmBusinessException("跟进内容不能为空");
            }
            existing.setContent(record.getContent());
        }
        if (record.getTargetType() != null) {
            existing.setTargetType(record.getTargetType());
        }
        if (record.getTargetId() != null) {
            requireTarget(existing.getTargetType(), record.getTargetId());
            existing.setTargetId(record.getTargetId());
        }
        if (record.getChannel() != null) existing.setChannel(record.getChannel());
        if (record.getOwner() != null) existing.setOwner(record.getOwner());
        if (record.getFollowTime() != null) existing.setFollowTime(record.getFollowTime());
        if (record.getNextFollowTime() != null) existing.setNextFollowTime(record.getNextFollowTime());
        existing.setUpdateTime(new Date());
        followRecordMapper.updateById(existing);
        return existing;
    }

    @Override
    public boolean delete(Long id) {
        getById(id);
        return followRecordMapper.deleteById(id) > 0;
    }

    private void requireTarget(String targetType, Long targetId) {
        if (targetId == null) {
            throw new CrmBusinessException("跟进对象 ID 不能为空");
        }
        if ("CUSTOMER".equals(targetType)) {
            CrmCustomerDO customer = customerMapper.selectById(targetId);
            if (customer == null) {
                throw new CrmBusinessException("客户不存在: " + targetId);
            }
        } else if ("OPPORTUNITY".equals(targetType)) {
            CrmOpportunityDO opportunity = opportunityMapper.selectById(targetId);
            if (opportunity == null) {
                throw new CrmBusinessException("商机不存在: " + targetId);
            }
        } else {
            throw new CrmBusinessException("无效的跟进对象类型: " + targetType + "，可选值: CUSTOMER|OPPORTUNITY");
        }
    }
}
