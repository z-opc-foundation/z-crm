package com.zifang.z.crm.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zifang.z.crm.core.common.exception.CrmBusinessException;
import com.zifang.z.crm.core.domain.entity.CrmCustomerDO;
import com.zifang.z.crm.core.domain.entity.CrmFollowRecordDO;
import com.zifang.z.crm.core.domain.entity.CrmOpportunityDO;
import com.zifang.z.crm.core.domain.mapper.CrmCustomerMapper;
import com.zifang.z.crm.core.domain.mapper.CrmFollowRecordMapper;
import com.zifang.z.crm.core.domain.mapper.CrmOpportunityMapper;
import com.zifang.z.crm.core.service.CrmOpportunityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 商机服务实现.
 */
@Service
public class CrmOpportunityServiceImpl implements CrmOpportunityService {

    private static final Set<String> STAGES = new HashSet<>(Arrays.asList(
            "LEAD", "QUALIFIED", "PROPOSAL", "NEGOTIATION", "WON", "LOST"));

    @Resource
    private CrmOpportunityMapper opportunityMapper;
    @Resource
    private CrmCustomerMapper customerMapper;
    @Resource
    private CrmFollowRecordMapper followRecordMapper;

    @Override
    public List<CrmOpportunityDO> list(String keyword, Long customerId, String stage, String owner) {
        QueryWrapper<CrmOpportunityDO> qw = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.like("name", keyword);
        }
        if (customerId != null) {
            qw.eq("customer_id", customerId);
        }
        if (StringUtils.hasText(stage)) {
            qw.eq("stage", stage);
        }
        if (StringUtils.hasText(owner)) {
            qw.eq("owner", owner);
        }
        qw.orderByDesc("id");
        return opportunityMapper.selectList(qw);
    }

    @Override
    public CrmOpportunityDO getById(Long id) {
        if (id == null) {
            throw new CrmBusinessException("商机 ID 不能为空");
        }
        CrmOpportunityDO opportunity = opportunityMapper.selectById(id);
        if (opportunity == null) {
            throw new CrmBusinessException(404, "商机不存在: " + id);
        }
        return opportunity;
    }

    @Override
    public CrmOpportunityDO create(CrmOpportunityDO opportunity) {
        if (opportunity == null) {
            throw new CrmBusinessException("商机内容不能为空");
        }
        if (!StringUtils.hasText(opportunity.getName())) {
            throw new CrmBusinessException("商机名称不能为空");
        }
        if (opportunity.getCustomerId() == null) {
            throw new CrmBusinessException("所属客户不能为空");
        }
        requireCustomer(opportunity.getCustomerId());
        if (!StringUtils.hasText(opportunity.getStage())) {
            opportunity.setStage("LEAD");
        }
        validateStage(opportunity.getStage());
        Date now = new Date();
        opportunity.setId(null);
        opportunity.setCreateTime(now);
        opportunity.setUpdateTime(now);
        opportunityMapper.insert(opportunity);
        return opportunity;
    }

    @Override
    public CrmOpportunityDO update(Long id, CrmOpportunityDO opportunity) {
        CrmOpportunityDO existing = getById(id);
        if (opportunity == null) {
            throw new CrmBusinessException("更新内容不能为空");
        }
        if (opportunity.getName() != null) {
            if (!StringUtils.hasText(opportunity.getName())) {
                throw new CrmBusinessException("商机名称不能为空");
            }
            existing.setName(opportunity.getName());
        }
        if (opportunity.getCustomerId() != null) {
            requireCustomer(opportunity.getCustomerId());
            existing.setCustomerId(opportunity.getCustomerId());
        }
        if (opportunity.getAmount() != null) existing.setAmount(opportunity.getAmount());
        if (opportunity.getStage() != null) {
            validateStage(opportunity.getStage());
            existing.setStage(opportunity.getStage());
        }
        if (opportunity.getProbability() != null) existing.setProbability(opportunity.getProbability());
        if (opportunity.getExpectedCloseDate() != null) existing.setExpectedCloseDate(opportunity.getExpectedCloseDate());
        if (opportunity.getOwner() != null) existing.setOwner(opportunity.getOwner());
        if (opportunity.getRemark() != null) existing.setRemark(opportunity.getRemark());
        existing.setUpdateTime(new Date());
        opportunityMapper.updateById(existing);
        return existing;
    }

    @Override
    @Transactional(transactionManager = "transactionManagerCrm", rollbackFor = Exception.class)
    public boolean delete(Long id) {
        getById(id);
        followRecordMapper.delete(new QueryWrapper<CrmFollowRecordDO>()
                .eq("target_type", "OPPORTUNITY").eq("target_id", id));
        return opportunityMapper.deleteById(id) > 0;
    }

    @Override
    public Map<String, Map<String, Object>> statsByStage() {
        List<CrmOpportunityDO> all = opportunityMapper.selectList(null);
        Map<String, Map<String, Object>> result = new LinkedHashMap<>();
        for (String stage : STAGES) {
            Map<String, Object> bucket = new LinkedHashMap<>();
            bucket.put("count", 0L);
            bucket.put("amount", BigDecimal.ZERO);
            result.put(stage, bucket);
        }
        for (CrmOpportunityDO o : all) {
            String stage = StringUtils.hasText(o.getStage()) ? o.getStage() : "LEAD";
            Map<String, Object> bucket = result.computeIfAbsent(stage, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("count", 0L);
                m.put("amount", BigDecimal.ZERO);
                return m;
            });
            bucket.put("count", (Long) bucket.get("count") + 1L);
            BigDecimal amount = o.getAmount() == null ? BigDecimal.ZERO : o.getAmount();
            bucket.put("amount", ((BigDecimal) bucket.get("amount")).add(amount));
        }
        return result;
    }

    private void requireCustomer(Long customerId) {
        CrmCustomerDO customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new CrmBusinessException("客户不存在: " + customerId);
        }
    }

    private void validateStage(String stage) {
        if (!StringUtils.hasText(stage) || !STAGES.contains(stage)) {
            throw new CrmBusinessException("无效的商机阶段: " + stage + "，可选值: " + STAGES);
        }
    }
}
