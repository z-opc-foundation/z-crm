package com.zifang.z.crm.core.service;

import com.zifang.z.crm.core.domain.entity.CrmFollowRecordDO;

import java.util.List;

/**
 * 跟进记录服务.
 */
public interface CrmFollowRecordService {

    List<CrmFollowRecordDO> list(String targetType, Long targetId);

    CrmFollowRecordDO getById(Long id);

    CrmFollowRecordDO create(CrmFollowRecordDO record);

    CrmFollowRecordDO update(Long id, CrmFollowRecordDO record);

    boolean delete(Long id);
}
