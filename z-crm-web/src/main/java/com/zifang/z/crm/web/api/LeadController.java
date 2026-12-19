package com.zifang.z.crm.web.api;

import com.zifang.util.core.meta.Result;
import com.zifang.z.crm.core.domain.entity.CrmContactDO;
import com.zifang.z.crm.core.domain.entity.CrmLeadDO;
import com.zifang.z.crm.core.service.CrmLeadService;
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
import java.util.Map;

/**
 * CRM 线索 API：线索录入 -> 跟进 -> 转客户.
 */
@RestController("crmLeadController")
@RequestMapping("/api/crm/lead")
public class LeadController {

    @Resource
    private CrmLeadService leadService;

    @GetMapping("/list")
    @BizApi(summary = "线索列表", description = "按关键字/状态/来源/负责人筛选线索", tags = { "z-crm" })
    public Result<List<CrmLeadDO>> list(
            @RequestParam(required = false) @BizParam(name = "keyword", type = BizField.FieldType.STRING, required = false, description = "关键字", position = BizParam.Position.QUERY) String keyword,
            @RequestParam(required = false) @BizParam(name = "status", type = BizField.FieldType.STRING, required = false, description = "状态", position = BizParam.Position.QUERY) String status,
            @RequestParam(required = false) @BizParam(name = "source", type = BizField.FieldType.STRING, required = false, description = "来源", position = BizParam.Position.QUERY) String source,
            @RequestParam(required = false) @BizParam(name = "owner", type = BizField.FieldType.STRING, required = false, description = "负责人", position = BizParam.Position.QUERY) String owner) {
        return Result.success(leadService.list(keyword, status, source, owner));
    }

    @GetMapping("/get")
    @BizApi(summary = "线索详情", description = "按 ID 查询线索", tags = { "z-crm" })
    public Result<CrmLeadDO> get(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "线索 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(leadService.getById(id));
    }

    @PostMapping("/add")
    @BizApi(summary = "新建线索", description = "新建线索（默认状态 NEW）", tags = { "z-crm" })
    public Result<CrmLeadDO> add(
            @RequestBody @BizParam(name = "lead", type = BizField.FieldType.STRING, description = "线索信息", position = BizParam.Position.BODY) CrmLeadDO lead) {
        return Result.success(leadService.create(lead));
    }

    @PostMapping("/update")
    @BizApi(summary = "更新线索", description = "按 ID 更新线索", tags = { "z-crm" })
    public Result<CrmLeadDO> update(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "线索 ID", position = BizParam.Position.QUERY) Long id,
            @RequestBody @BizParam(name = "lead", type = BizField.FieldType.STRING, description = "线索信息", position = BizParam.Position.BODY) CrmLeadDO lead) {
        return Result.success(leadService.update(id, lead));
    }

    @PostMapping("/delete")
    @BizApi(summary = "删除线索", description = "按 ID 删除线索（已转化线索拒绝删除）", tags = { "z-crm" })
    public Result<Boolean> delete(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "线索 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(leadService.delete(id));
    }

    @PostMapping("/convert")
    @BizApi(summary = "线索转客户", description = "线索转化为客户（可选同时生成主要联系人）", tags = { "z-crm" })
    public Result<Map<String, Object>> convert(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "线索 ID", position = BizParam.Position.QUERY) Long id,
            @RequestBody(required = false) @BizParam(name = "contact", type = BizField.FieldType.STRING, required = false, description = "联系人信息（可选）", position = BizParam.Position.BODY) CrmContactDO contact) {
        return Result.success(leadService.convert(id, contact));
    }
}
