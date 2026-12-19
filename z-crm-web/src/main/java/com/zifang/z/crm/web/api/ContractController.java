package com.zifang.z.crm.web.api;

import com.zifang.util.core.meta.Result;
import com.zifang.z.crm.core.domain.entity.CrmContractDO;
import com.zifang.z.crm.core.service.CrmContractService;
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
 * CRM 合同 API.
 */
@RestController("crmContractController")
@RequestMapping("/api/crm/contract")
public class ContractController {

    @Resource
    private CrmContractService contractService;

    @GetMapping("/list")
    @BizApi(summary = "合同列表", description = "按关键字/客户/状态筛选合同", tags = { "z-crm" })
    public Result<List<CrmContractDO>> list(
            @RequestParam(required = false) @BizParam(name = "keyword", type = BizField.FieldType.STRING, required = false, description = "关键字", position = BizParam.Position.QUERY) String keyword,
            @RequestParam(required = false) @BizParam(name = "customerId", type = BizField.FieldType.INTEGER, required = false, description = "客户 ID", position = BizParam.Position.QUERY) Long customerId,
            @RequestParam(required = false) @BizParam(name = "status", type = BizField.FieldType.STRING, required = false, description = "状态", position = BizParam.Position.QUERY) String status) {
        return Result.success(contractService.list(keyword, customerId, status));
    }

    @GetMapping("/get")
    @BizApi(summary = "合同详情", description = "按 ID 查询合同", tags = { "z-crm" })
    public Result<CrmContractDO> get(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "合同 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(contractService.getById(id));
    }

    @PostMapping("/add")
    @BizApi(summary = "新建合同", description = "新建合同（默认状态 DRAFT，自动生成合同编号）", tags = { "z-crm" })
    public Result<CrmContractDO> add(
            @RequestBody @BizParam(name = "contract", type = BizField.FieldType.STRING, description = "合同信息", position = BizParam.Position.BODY) CrmContractDO contract) {
        return Result.success(contractService.create(contract));
    }

    @PostMapping("/update")
    @BizApi(summary = "更新合同", description = "按 ID 更新合同", tags = { "z-crm" })
    public Result<CrmContractDO> update(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "合同 ID", position = BizParam.Position.QUERY) Long id,
            @RequestBody @BizParam(name = "contract", type = BizField.FieldType.STRING, description = "合同信息", position = BizParam.Position.BODY) CrmContractDO contract) {
        return Result.success(contractService.update(id, contract));
    }

    @PostMapping("/delete")
    @BizApi(summary = "删除合同", description = "按 ID 删除合同（有回款记录时拒绝）", tags = { "z-crm" })
    public Result<Boolean> delete(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "合同 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(contractService.delete(id));
    }

    @PostMapping("/change-status")
    @BizApi(summary = "合同状态流转", description = "DRAFT -> ACTIVE -> COMPLETED/TERMINATED", tags = { "z-crm" })
    public Result<CrmContractDO> changeStatus(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "合同 ID", position = BizParam.Position.QUERY) Long id,
            @RequestParam @BizParam(name = "status", type = BizField.FieldType.STRING, description = "目标状态", position = BizParam.Position.QUERY) String status) {
        return Result.success(contractService.changeStatus(id, status));
    }

    @GetMapping("/payment-summary")
    @BizApi(summary = "合同回款明细", description = "按合同汇总回款记录", tags = { "z-crm" })
    public Result<List<Map<String, Object>>> paymentSummary(
            @RequestParam @BizParam(name = "contractId", type = BizField.FieldType.INTEGER, description = "合同 ID", position = BizParam.Position.QUERY) Long contractId) {
        return Result.success(contractService.paymentSummary(contractId));
    }
}
