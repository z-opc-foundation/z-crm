package com.zifang.z.crm.core.service;

import com.zifang.z.crm.core.domain.entity.CrmOpportunityDO;

import java.util.List;
import java.util.Map;

/**
 * 商机服务.
 */
public interface CrmOpportunityService {

    List<CrmOpportunityDO> list(String keyword, Long customerId, String stage, String owner);

    CrmOpportunityDO getById(Long id);

    CrmOpportunityDO create(CrmOpportunityDO opportunity);

    CrmOpportunityDO update(Long id, CrmOpportunityDO opportunity);

    boolean delete(Long id);

    /** 按阶段汇总：阶段 -> {count, amount}. */
    Map<String, Map<String, Object>> statsByStage();
}
