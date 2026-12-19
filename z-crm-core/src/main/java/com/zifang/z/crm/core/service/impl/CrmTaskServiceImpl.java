package com.zifang.z.crm.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zifang.z.crm.core.common.exception.CrmBusinessException;
import com.zifang.z.crm.core.domain.entity.CrmTaskDO;
import com.zifang.z.crm.core.domain.mapper.CrmTaskMapper;
import com.zifang.z.crm.core.service.CrmTaskService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 任务/待办服务实现.
 */
@Service
public class CrmTaskServiceImpl implements CrmTaskService {

    private static final List<String> STATUSES = List.of(
            CrmTaskDO.STATUS_PENDING, CrmTaskDO.STATUS_DONE, CrmTaskDO.STATUS_CANCELLED);

    @Resource
    private CrmTaskMapper taskMapper;

    @Override
    public List<CrmTaskDO> list(String status, String owner, String relatedType, Long relatedId) {
        QueryWrapper<CrmTaskDO> qw = new QueryWrapper<>();
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
        }
        if (StringUtils.hasText(owner)) {
            qw.eq("owner", owner);
        }
        if (StringUtils.hasText(relatedType)) {
            qw.eq("related_type", relatedType);
        }
        if (relatedId != null) {
            qw.eq("related_id", relatedId);
        }
        qw.orderByAsc("status").orderByAsc("due_time").orderByDesc("id");
        return taskMapper.selectList(qw);
    }

    @Override
    public CrmTaskDO getById(Long id) {
        if (id == null) {
            throw new CrmBusinessException("任务 ID 不能为空");
        }
        CrmTaskDO task = taskMapper.selectById(id);
        if (task == null) {
            throw new CrmBusinessException(404, "任务不存在: " + id);
        }
        return task;
    }

    @Override
    public CrmTaskDO create(CrmTaskDO task) {
        if (task == null || !StringUtils.hasText(task.getTitle())) {
            throw new CrmBusinessException("任务标题不能为空");
        }
        Date now = new Date();
        task.setId(null);
        if (!StringUtils.hasText(task.getStatus())) {
            task.setStatus(CrmTaskDO.STATUS_PENDING);
        }
        validateStatus(task.getStatus());
        if (!StringUtils.hasText(task.getTaskType())) {
            task.setTaskType("OTHER");
        }
        task.setCompletedTime(null);
        task.setCreateTime(now);
        task.setUpdateTime(now);
        taskMapper.insert(task);
        return task;
    }

    @Override
    public CrmTaskDO update(Long id, CrmTaskDO task) {
        CrmTaskDO existing = getById(id);
        if (task == null) {
            throw new CrmBusinessException("更新内容不能为空");
        }
        if (task.getTitle() != null) {
            if (!StringUtils.hasText(task.getTitle())) {
                throw new CrmBusinessException("任务标题不能为空");
            }
            existing.setTitle(task.getTitle());
        }
        if (task.getTaskType() != null) existing.setTaskType(task.getTaskType());
        if (task.getRelatedType() != null) existing.setRelatedType(task.getRelatedType());
        if (task.getRelatedId() != null) existing.setRelatedId(task.getRelatedId());
        if (task.getDueTime() != null) existing.setDueTime(task.getDueTime());
        if (task.getOwner() != null) existing.setOwner(task.getOwner());
        if (task.getStatus() != null) {
            validateStatus(task.getStatus());
            existing.setStatus(task.getStatus());
            if (CrmTaskDO.STATUS_DONE.equals(task.getStatus()) && existing.getCompletedTime() == null) {
                existing.setCompletedTime(new Date());
            }
        }
        if (task.getRemark() != null) existing.setRemark(task.getRemark());
        existing.setUpdateTime(new Date());
        taskMapper.updateById(existing);
        return existing;
    }

    @Override
    public boolean delete(Long id) {
        getById(id);
        return taskMapper.deleteById(id) > 0;
    }

    @Override
    public CrmTaskDO complete(Long id) {
        CrmTaskDO task = getById(id);
        if (CrmTaskDO.STATUS_DONE.equals(task.getStatus())) {
            return task;
        }
        if (CrmTaskDO.STATUS_CANCELLED.equals(task.getStatus())) {
            throw new CrmBusinessException("已取消的任务不能完成: " + id);
        }
        Date now = new Date();
        task.setStatus(CrmTaskDO.STATUS_DONE);
        task.setCompletedTime(now);
        task.setUpdateTime(now);
        taskMapper.updateById(task);
        return task;
    }

    private void validateStatus(String status) {
        if (!StringUtils.hasText(status) || !STATUSES.contains(status)) {
            throw new CrmBusinessException("无效的任务状态: " + status + "，可选值: " + STATUSES);
        }
    }
}
