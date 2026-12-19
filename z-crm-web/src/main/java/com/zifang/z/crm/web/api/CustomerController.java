package com.zifang.z.crm.web.api;

import com.zifang.util.core.meta.Result;
import com.zifang.z.crm.core.domain.entity.CrmCustomerDO;
import com.zifang.z.crm.core.service.CrmCustomerService;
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
 * CRM 客户 API.
 */
@RestController("crmCustomerController")
@RequestMapping("/api/crm/customer")
public class CustomerController {

    @Resource
    private CrmCustomerService customerService;

    @GetMapping("/list")
    @BizApi(summary = "客户列表", description = "按关键字/状态/等级/负责人筛选客户", tags = { "z-crm" })
    public Result<List<CrmCustomerDO>> list(
            @RequestParam(required = false) @BizParam(name = "keyword", type = BizField.FieldType.STRING, required = false, description = "关键字", position = BizParam.Position.QUERY) String keyword,
            @RequestParam(required = false) @BizParam(name = "status", type = BizField.FieldType.STRING, required = false, description = "状态", position = BizParam.Position.QUERY) String status,
            @RequestParam(required = false) @BizParam(name = "level", type = BizField.FieldType.STRING, required = false, description = "等级", position = BizParam.Position.QUERY) String level,
            @RequestParam(required = false) @BizParam(name = "owner", type = BizField.FieldType.STRING, required = false, description = "负责人", position = BizParam.Position.QUERY) String owner) {
        return Result.success(customerService.list(keyword, status, level, owner));
    }

    @GetMapping("/get")
    @BizApi(summary = "客户详情", description = "按 ID 查询客户", tags = { "z-crm" })
    public Result<CrmCustomerDO> get(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "客户 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(customerService.getById(id));
    }

    @PostMapping("/add")
    @BizApi(summary = "新建客户", description = "新建客户", tags = { "z-crm" })
    public Result<CrmCustomerDO> add(
            @RequestBody @BizParam(name = "customer", type = BizField.FieldType.STRING, description = "客户信息", position = BizParam.Position.BODY) CrmCustomerDO customer) {
        return Result.success(customerService.create(customer));
    }

    @PostMapping("/update")
    @BizApi(summary = "更新客户", description = "按 ID 更新客户", tags = { "z-crm" })
    public Result<CrmCustomerDO> update(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "客户 ID", position = BizParam.Position.QUERY) Long id,
            @RequestBody @BizParam(name = "customer", type = BizField.FieldType.STRING, description = "客户信息", position = BizParam.Position.BODY) CrmCustomerDO customer) {
        return Result.success(customerService.update(id, customer));
    }

    @PostMapping("/delete")
    @BizApi(summary = "删除客户", description = "按 ID 删除客户（仍有联系人/商机时拒绝）", tags = { "z-crm" })
    public Result<Boolean> delete(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "客户 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(customerService.delete(id));
    }

    @GetMapping("/stats")
    @BizApi(summary = "客户统计", description = "客户状态/等级/行业分布", tags = { "z-crm" })
    public Result<Map<String, Object>> stats() {
        return Result.success(customerService.stats());
    }
}
