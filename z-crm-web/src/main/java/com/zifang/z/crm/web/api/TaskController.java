package com.zifang.z.crm.web.api;

import com.zifang.util.core.meta.Result;
import com.zifang.z.crm.core.domain.entity.CrmTaskDO;
import com.zifang.z.crm.core.service.CrmTaskService;
import com.zifang.z.meta.api.annotation.BizApi;
import com.zifang.z.meta.api.annotation.BizField;
import com.zifang.z.meta.api.annotation.BizParam;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CRM 任务/待办 API.
 */
@RestController("crmTaskController")
@RequestMapping("/api/crm/task")
public class TaskController {

    @Resource
    private CrmTaskService taskService;

    @GetMapping("/list")
    @BizApi(summary = "任务列表", description = "按状态/负责人/关联对象筛选任务", tags = { "z-crm" })
    public Result<List<CrmTaskDO>> list(
            @RequestParam(required = false) @BizParam(name = "status", type = BizField.FieldType.STRING, required = false, description = "状态 PENDING|DONE|CANCELLED", position = BizParam.Position.QUERY) String status,
            @RequestParam(required = false) @BizParam(name = "owner", type = BizField.FieldType.STRING, required = false, description = "负责人", position = BizParam.Position.QUERY) String owner,
            @RequestParam(required = false) @BizParam(name = "relatedType", type = BizField.FieldType.STRING, required = false, description = "关联对象类型", position = BizParam.Position.QUERY) String relatedType,
            @RequestParam(required = false) @BizParam(name = "relatedId", type = BizField.FieldType.INTEGER, required = false, description = "关联对象 ID", position = BizParam.Position.QUERY) Long relatedId) {
        return Result.success(taskService.list(status, owner, relatedType, relatedId));
    }

    @GetMapping("/get")
    @BizApi(summary = "任务详情", description = "按 ID 查询任务", tags = { "z-crm" })
    public Result<CrmTaskDO> get(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "任务 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(taskService.getById(id));
    }

    @PostMapping("/add")
    @BizApi(summary = "新建任务", description = "新建任务（默认 PENDING）", tags = { "z-crm" })
    public Result<CrmTaskDO> add(
            @RequestBody @BizParam(name = "task", type = BizField.FieldType.STRING, description = "任务信息", position = BizParam.Position.BODY) CrmTaskDO task) {
        return Result.success(taskService.create(task));
    }

    @PostMapping("/update")
    @BizApi(summary = "更新任务", description = "按 ID 更新任务", tags = { "z-crm" })
    public Result<CrmTaskDO> update(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "任务 ID", position = BizParam.Position.QUERY) Long id,
            @RequestBody @BizParam(name = "task", type = BizField.FieldType.STRING, description = "任务信息", position = BizParam.Position.BODY) CrmTaskDO task) {
        return Result.success(taskService.update(id, task));
    }

    @PostMapping("/delete")
    @BizApi(summary = "删除任务", description = "按 ID 删除任务", tags = { "z-crm" })
    public Result<Boolean> delete(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "任务 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(taskService.delete(id));
    }

    @PostMapping("/complete")
    @BizApi(summary = "完成任务", description = "PENDING -> DONE，写入完成时间", tags = { "z-crm" })
    public Result<CrmTaskDO> complete(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "任务 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(taskService.complete(id));
    }
}
