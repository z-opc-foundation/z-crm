package com.zifang.z.crm.web.api;

import com.zifang.util.core.meta.Result;
import com.zifang.z.crm.core.domain.entity.CrmFollowRecordDO;
import com.zifang.z.crm.core.service.CrmFollowRecordService;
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
 * CRM 跟进记录 API.
 */
@RestController("crmFollowRecordController")
@RequestMapping("/api/crm/follow")
public class FollowRecordController {

    @Resource
    private CrmFollowRecordService followRecordService;

    @GetMapping("/list")
    @BizApi(summary = "跟进记录列表", description = "按对象类型/对象 ID 筛选跟进记录", tags = { "z-crm" })
    public Result<List<CrmFollowRecordDO>> list(
            @RequestParam(required = false) @BizParam(name = "targetType", type = BizField.FieldType.STRING, required = false, description = "对象类型 CUSTOMER|OPPORTUNITY", position = BizParam.Position.QUERY) String targetType,
            @RequestParam(required = false) @BizParam(name = "targetId", type = BizField.FieldType.INTEGER, required = false, description = "对象 ID", position = BizParam.Position.QUERY) Long targetId) {
        return Result.success(followRecordService.list(targetType, targetId));
    }

    @GetMapping("/get")
    @BizApi(summary = "跟进记录详情", description = "按 ID 查询跟进记录", tags = { "z-crm" })
    public Result<CrmFollowRecordDO> get(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "跟进记录 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(followRecordService.getById(id));
    }

    @PostMapping("/add")
    @BizApi(summary = "新建跟进记录", description = "新建跟进记录", tags = { "z-crm" })
    public Result<CrmFollowRecordDO> add(
            @RequestBody @BizParam(name = "record", type = BizField.FieldType.STRING, description = "跟进记录", position = BizParam.Position.BODY) CrmFollowRecordDO record) {
        return Result.success(followRecordService.create(record));
    }

    @PostMapping("/update")
    @BizApi(summary = "更新跟进记录", description = "按 ID 更新跟进记录", tags = { "z-crm" })
    public Result<CrmFollowRecordDO> update(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "跟进记录 ID", position = BizParam.Position.QUERY) Long id,
            @RequestBody @BizParam(name = "record", type = BizField.FieldType.STRING, description = "跟进记录", position = BizParam.Position.BODY) CrmFollowRecordDO record) {
        return Result.success(followRecordService.update(id, record));
    }

    @PostMapping("/delete")
    @BizApi(summary = "删除跟进记录", description = "按 ID 删除跟进记录", tags = { "z-crm" })
    public Result<Boolean> delete(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "跟进记录 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(followRecordService.delete(id));
    }
}
