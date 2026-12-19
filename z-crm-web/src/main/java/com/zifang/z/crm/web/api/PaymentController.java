package com.zifang.z.crm.web.api;

import com.zifang.util.core.meta.Result;
import com.zifang.z.crm.core.domain.entity.CrmPaymentDO;
import com.zifang.z.crm.core.service.CrmPaymentService;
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
 * CRM 回款 API.
 */
@RestController("crmPaymentController")
@RequestMapping("/api/crm/payment")
public class PaymentController {

    @Resource
    private CrmPaymentService paymentService;

    @GetMapping("/list")
    @BizApi(summary = "回款列表", description = "按合同/客户/状态筛选回款记录", tags = { "z-crm" })
    public Result<List<CrmPaymentDO>> list(
            @RequestParam(required = false) @BizParam(name = "contractId", type = BizField.FieldType.INTEGER, required = false, description = "合同 ID", position = BizParam.Position.QUERY) Long contractId,
            @RequestParam(required = false) @BizParam(name = "customerId", type = BizField.FieldType.INTEGER, required = false, description = "客户 ID", position = BizParam.Position.QUERY) Long customerId,
            @RequestParam(required = false) @BizParam(name = "status", type = BizField.FieldType.STRING, required = false, description = "状态 PENDING|RECEIVED", position = BizParam.Position.QUERY) String status) {
        return Result.success(paymentService.list(contractId, customerId, status));
    }

    @GetMapping("/get")
    @BizApi(summary = "回款详情", description = "按 ID 查询回款记录", tags = { "z-crm" })
    public Result<CrmPaymentDO> get(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "回款 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(paymentService.getById(id));
    }

    @PostMapping("/add")
    @BizApi(summary = "新建回款", description = "新建回款计划（默认 PENDING）", tags = { "z-crm" })
    public Result<CrmPaymentDO> add(
            @RequestBody @BizParam(name = "payment", type = BizField.FieldType.STRING, description = "回款信息", position = BizParam.Position.BODY) CrmPaymentDO payment) {
        return Result.success(paymentService.create(payment));
    }

    @PostMapping("/update")
    @BizApi(summary = "更新回款", description = "按 ID 更新回款记录", tags = { "z-crm" })
    public Result<CrmPaymentDO> update(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "回款 ID", position = BizParam.Position.QUERY) Long id,
            @RequestBody @BizParam(name = "payment", type = BizField.FieldType.STRING, description = "回款信息", position = BizParam.Position.BODY) CrmPaymentDO payment) {
        return Result.success(paymentService.update(id, payment));
    }

    @PostMapping("/delete")
    @BizApi(summary = "删除回款", description = "按 ID 删除回款记录", tags = { "z-crm" })
    public Result<Boolean> delete(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "回款 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(paymentService.delete(id));
    }

    @PostMapping("/confirm")
    @BizApi(summary = "确认收款", description = "PENDING -> RECEIVED，合同为草稿时自动激活", tags = { "z-crm" })
    public Result<CrmPaymentDO> confirm(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "回款 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(paymentService.confirm(id));
    }

    @GetMapping("/contract-summary")
    @BizApi(summary = "合同回款汇总", description = "合同金额 / 已回款 / 待回款 / 未回款", tags = { "z-crm" })
    public Result<Map<String, Object>> contractSummary(
            @RequestParam @BizParam(name = "contractId", type = BizField.FieldType.INTEGER, description = "合同 ID", position = BizParam.Position.QUERY) Long contractId) {
        return Result.success(paymentService.contractSummary(contractId));
    }
}
