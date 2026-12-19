package com.zifang.z.crm.core.service;

import com.zifang.z.crm.core.domain.entity.CrmCustomerDO;

import java.util.List;
import java.util.Map;

/**
 * 客户服务.
 */
public interface CrmCustomerService {

    List<CrmCustomerDO> list(String keyword, String status, String level, String owner);

    CrmCustomerDO getById(Long id);

    CrmCustomerDO create(CrmCustomerDO customer);

    CrmCustomerDO update(Long id, CrmCustomerDO customer);

    boolean delete(Long id);

    /** 总览统计：客户状态分布 / 等级分布 / 行业分布 / 总量. */
    Map<String, Object> stats();
}
