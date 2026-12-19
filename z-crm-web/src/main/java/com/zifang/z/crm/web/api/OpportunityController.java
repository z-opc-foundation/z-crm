package com.zifang.z.crm.web.api;

import com.zifang.util.core.meta.Result;
import com.zifang.z.crm.core.domain.entity.CrmOpportunityDO;
import com.zifang.z.crm.core.service.CrmOpportunityService;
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
 * CRM 商机 API.
 */
@RestController("crmOpportunityController")
@RequestMapping("/api/crm/opportunity")
public class OpportunityController {

    @Resource
    private CrmOpportunityService opportunityService;

    @GetMapping("/list")
    @BizApi(summary = "商机列表", description = "按关键字/客户/阶段/负责人筛选商机", tags = { "z-crm" })
    public Result<List<CrmOpportunityDO>> list(
            @RequestParam(required = false) @BizParam(name = "keyword", type = BizField.FieldType.STRING, required = false, description = "关键字", position = BizParam.Position.QUERY) String keyword,
            @RequestParam(required = false) @BizParam(name = "customerId", type = BizField.FieldType.INTEGER, required = false, description = "客户 ID", position = BizParam.Position.QUERY) Long customerId,
            @RequestParam(required = false) @BizParam(name = "stage", type = BizField.FieldType.STRING, required = false, description = "阶段", position = BizParam.Position.QUERY) String stage,
            @RequestParam(required = false) @BizParam(name = "owner", type = BizField.FieldType.STRING, required = false, description = "负责人", position = BizParam.Position.QUERY) String owner) {
        return Result.success(opportunityService.list(keyword, customerId, stage, owner));
    }

    @GetMapping("/get")
    @BizApi(summary = "商机详情", description = "按 ID 查询商机", tags = { "z-crm" })
    public Result<CrmOpportunityDO> get(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "商机 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(opportunityService.getById(id));
    }

    @PostMapping("/add")
    @BizApi(summary = "新建商机", description = "新建商机", tags = { "z-crm" })
    public Result<CrmOpportunityDO> add(
            @RequestBody @BizParam(name = "opportunity", type = BizField.FieldType.STRING, description = "商机信息", position = BizParam.Position.BODY) CrmOpportunityDO opportunity) {
        return Result.success(opportunityService.create(opportunity));
    }

    @PostMapping("/update")
    @BizApi(summary = "更新商机", description = "按 ID 更新商机", tags = { "z-crm" })
    public Result<CrmOpportunityDO> update(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "商机 ID", position = BizParam.Position.QUERY) Long id,
            @RequestBody @BizParam(name = "opportunity", type = BizField.FieldType.STRING, description = "商机信息", position = BizParam.Position.BODY) CrmOpportunityDO opportunity) {
        return Result.success(opportunityService.update(id, opportunity));
    }

    @PostMapping("/delete")
    @BizApi(summary = "删除商机", description = "按 ID 删除商机", tags = { "z-crm" })
    public Result<Boolean> delete(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "商机 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(opportunityService.delete(id));
    }

    @GetMapping("/stats-by-stage")
    @BizApi(summary = "商机阶段统计", description = "按阶段汇总商机数量与金额", tags = { "z-crm" })
    public Result<Map<String, Map<String, Object>>> statsByStage() {
        return Result.success(opportunityService.statsByStage());
    }
}
