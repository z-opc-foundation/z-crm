package com.zifang.z.crm.core.service;

import com.zifang.z.crm.core.domain.entity.CrmPaymentDO;

import java.util.List;
import java.util.Map;

/**
 * 回款服务.
 */
public interface CrmPaymentService {

    List<CrmPaymentDO> list(Long contractId, Long customerId, String status);

    CrmPaymentDO getById(Long id);

    CrmPaymentDO create(CrmPaymentDO payment);

    CrmPaymentDO update(Long id, CrmPaymentDO payment);

    boolean delete(Long id);

    /** 确认收款：PENDING -> RECEIVED，返回更新后的记录. */
    CrmPaymentDO confirm(Long id);

    /** 按合同汇总回款: 合同金额 / 已回款 / 待回款. */
    Map<String, Object> contractSummary(Long contractId);
}
