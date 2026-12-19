package com.zifang.z.crm.core.service;

import com.zifang.z.crm.core.domain.entity.CrmTicketDO;

import java.util.List;

/**
 * 售后工单服务.
 */
public interface CrmTicketService {

    List<CrmTicketDO> list(String keyword, Long customerId, String status, String priority);

    CrmTicketDO getById(Long id);

    CrmTicketDO create(CrmTicketDO ticket);

    CrmTicketDO update(Long id, CrmTicketDO ticket);

    boolean delete(Long id);

    /** 解决工单：OPEN/PROCESSING -> RESOLVED. */
    CrmTicketDO resolve(Long id, String resolution);

    /** 关闭工单：RESOLVED -> CLOSED. */
    CrmTicketDO close(Long id);
}
