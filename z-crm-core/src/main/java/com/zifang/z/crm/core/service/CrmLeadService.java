package com.zifang.z.crm.core.service;

import com.zifang.z.crm.core.domain.entity.CrmContactDO;
import com.zifang.z.crm.core.domain.entity.CrmCustomerDO;
import com.zifang.z.crm.core.domain.entity.CrmLeadDO;

import java.util.List;
import java.util.Map;

/**
 * 线索服务：录入 -> 跟进 -> 转化（生成客户 + 可选联系人）.
 */
public interface CrmLeadService {

    List<CrmLeadDO> list(String keyword, String status, String source, String owner);

    CrmLeadDO getById(Long id);

    CrmLeadDO create(CrmLeadDO lead);

    CrmLeadDO update(Long id, CrmLeadDO lead);

    boolean delete(Long id);

    /** 线索转客户：返回 { lead, customer, contact }；已转化线索不可重复转化. */
    Map<String, Object> convert(Long id, CrmContactDO contact);
}
