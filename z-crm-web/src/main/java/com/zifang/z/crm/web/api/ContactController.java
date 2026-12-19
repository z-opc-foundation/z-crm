package com.zifang.z.crm.web.api;

import com.zifang.util.core.meta.Result;
import com.zifang.z.crm.core.domain.entity.CrmContactDO;
import com.zifang.z.crm.core.service.CrmContactService;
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
 * CRM 联系人 API.
 */
@RestController("crmContactController")
@RequestMapping("/api/crm/contact")
public class ContactController {

    @Resource
    private CrmContactService contactService;

    @GetMapping("/list")
    @BizApi(summary = "联系人列表", description = "按客户/关键字筛选联系人", tags = { "z-crm" })
    public Result<List<CrmContactDO>> list(
            @RequestParam(required = false) @BizParam(name = "customerId", type = BizField.FieldType.INTEGER, required = false, description = "客户 ID", position = BizParam.Position.QUERY) Long customerId,
            @RequestParam(required = false) @BizParam(name = "keyword", type = BizField.FieldType.STRING, required = false, description = "关键字", position = BizParam.Position.QUERY) String keyword) {
        return Result.success(contactService.list(customerId, keyword));
    }

    @GetMapping("/get")
    @BizApi(summary = "联系人详情", description = "按 ID 查询联系人", tags = { "z-crm" })
    public Result<CrmContactDO> get(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "联系人 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(contactService.getById(id));
    }

    @PostMapping("/add")
    @BizApi(summary = "新建联系人", description = "新建联系人", tags = { "z-crm" })
    public Result<CrmContactDO> add(
            @RequestBody @BizParam(name = "contact", type = BizField.FieldType.STRING, description = "联系人信息", position = BizParam.Position.BODY) CrmContactDO contact) {
        return Result.success(contactService.create(contact));
    }

    @PostMapping("/update")
    @BizApi(summary = "更新联系人", description = "按 ID 更新联系人", tags = { "z-crm" })
    public Result<CrmContactDO> update(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "联系人 ID", position = BizParam.Position.QUERY) Long id,
            @RequestBody @BizParam(name = "contact", type = BizField.FieldType.STRING, description = "联系人信息", position = BizParam.Position.BODY) CrmContactDO contact) {
        return Result.success(contactService.update(id, contact));
    }

    @PostMapping("/delete")
    @BizApi(summary = "删除联系人", description = "按 ID 删除联系人", tags = { "z-crm" })
    public Result<Boolean> delete(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "联系人 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(contactService.delete(id));
    }
}
