package com.zifang.z.crm.core.service;

import com.zifang.z.crm.core.domain.entity.CrmContactDO;

import java.util.List;

/**
 * 联系人服务.
 */
public interface CrmContactService {

    List<CrmContactDO> list(Long customerId, String keyword);

    CrmContactDO getById(Long id);

    CrmContactDO create(CrmContactDO contact);

    CrmContactDO update(Long id, CrmContactDO contact);

    boolean delete(Long id);
}
