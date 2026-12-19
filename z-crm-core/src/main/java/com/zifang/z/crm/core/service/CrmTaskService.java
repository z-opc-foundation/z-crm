package com.zifang.z.crm.core.service;

import com.zifang.z.crm.core.domain.entity.CrmTaskDO;

import java.util.List;

/**
 * 任务/待办服务.
 */
public interface CrmTaskService {

    List<CrmTaskDO> list(String status, String owner, String relatedType, Long relatedId);

    CrmTaskDO getById(Long id);

    CrmTaskDO create(CrmTaskDO task);

    CrmTaskDO update(Long id, CrmTaskDO task);

    boolean delete(Long id);

    /** 完成任务：PENDING -> DONE，自动写 completedTime. */
    CrmTaskDO complete(Long id);
}
