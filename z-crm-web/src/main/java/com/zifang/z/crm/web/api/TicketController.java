package com.zifang.z.crm.web.api;

import com.zifang.util.core.meta.Result;
import com.zifang.z.crm.core.domain.entity.CrmTicketDO;
import com.zifang.z.crm.core.service.CrmTicketService;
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
 * CRM 售后工单 API.
 */
@RestController("crmTicketController")
@RequestMapping("/api/crm/ticket")
public class TicketController {

    @Resource
    private CrmTicketService ticketService;

    @GetMapping("/list")
    @BizApi(summary = "工单列表", description = "按关键字/客户/状态/优先级筛选工单", tags = { "z-crm" })
    public Result<List<CrmTicketDO>> list(
            @RequestParam(required = false) @BizParam(name = "keyword", type = BizField.FieldType.STRING, required = false, description = "关键字", position = BizParam.Position.QUERY) String keyword,
            @RequestParam(required = false) @BizParam(name = "customerId", type = BizField.FieldType.INTEGER, required = false, description = "客户 ID", position = BizParam.Position.QUERY) Long customerId,
            @RequestParam(required = false) @BizParam(name = "status", type = BizField.FieldType.STRING, required = false, description = "状态", position = BizParam.Position.QUERY) String status,
            @RequestParam(required = false) @BizParam(name = "priority", type = BizField.FieldType.STRING, required = false, description = "优先级", position = BizParam.Position.QUERY) String priority) {
        return Result.success(ticketService.list(keyword, customerId, status, priority));
    }

    @GetMapping("/get")
    @BizApi(summary = "工单详情", description = "按 ID 查询工单", tags = { "z-crm" })
    public Result<CrmTicketDO> get(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "工单 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(ticketService.getById(id));
    }

    @PostMapping("/add")
    @BizApi(summary = "新建工单", description = "新建售后工单（默认 OPEN）", tags = { "z-crm" })
    public Result<CrmTicketDO> add(
            @RequestBody @BizParam(name = "ticket", type = BizField.FieldType.STRING, description = "工单信息", position = BizParam.Position.BODY) CrmTicketDO ticket) {
        return Result.success(ticketService.create(ticket));
    }

    @PostMapping("/update")
    @BizApi(summary = "更新工单", description = "按 ID 更新工单", tags = { "z-crm" })
    public Result<CrmTicketDO> update(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "工单 ID", position = BizParam.Position.QUERY) Long id,
            @RequestBody @BizParam(name = "ticket", type = BizField.FieldType.STRING, description = "工单信息", position = BizParam.Position.BODY) CrmTicketDO ticket) {
        return Result.success(ticketService.update(id, ticket));
    }

    @PostMapping("/delete")
    @BizApi(summary = "删除工单", description = "按 ID 删除工单", tags = { "z-crm" })
    public Result<Boolean> delete(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "工单 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(ticketService.delete(id));
    }

    @PostMapping("/resolve")
    @BizApi(summary = "解决工单", description = "OPEN/PROCESSING -> RESOLVED，必须填写处理结果", tags = { "z-crm" })
    public Result<CrmTicketDO> resolve(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "工单 ID", position = BizParam.Position.QUERY) Long id,
            @RequestParam @BizParam(name = "resolution", type = BizField.FieldType.STRING, description = "处理结果", position = BizParam.Position.QUERY) String resolution) {
        return Result.success(ticketService.resolve(id, resolution));
    }

    @PostMapping("/close")
    @BizApi(summary = "关闭工单", description = "RESOLVED -> CLOSED", tags = { "z-crm" })
    public Result<CrmTicketDO> close(
            @RequestParam @BizParam(name = "id", type = BizField.FieldType.INTEGER, description = "工单 ID", position = BizParam.Position.QUERY) Long id) {
        return Result.success(ticketService.close(id));
    }
}
