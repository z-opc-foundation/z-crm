package com.zifang.z.crm.core.service;

import com.zifang.z.crm.core.domain.entity.CrmContractDO;

import java.util.List;
import java.util.Map;

/**
 * 合同服务.
 */
public interface CrmContractService {

    List<CrmContractDO> list(String keyword, Long customerId, String status);

    CrmContractDO getById(Long id);

    CrmContractDO create(CrmContractDO contract);

    CrmContractDO update(Long id, CrmContractDO contract);

    boolean delete(Long id);

    /** 合同状态流转：DRAFT -> ACTIVE -> COMPLETED/TERMINATED. */
    CrmContractDO changeStatus(Long id, String status);

    /** 合同回款统计汇总. */
    List<Map<String, Object>> paymentSummary(Long contractId);
}
