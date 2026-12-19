package com.zifang.z.crm.web.api;

import com.zifang.util.core.meta.Result;
import com.zifang.z.crm.core.service.CrmCustomerService;
import com.zifang.z.crm.core.service.CrmOpportunityService;
import com.zifang.z.meta.api.annotation.BizApi;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * CRM 总览 API.
 */
@RestController("crmDashboardController")
@RequestMapping("/api/crm/dashboard")
public class DashboardController {

    @Resource
    private CrmCustomerService customerService;
    @Resource
    private CrmOpportunityService opportunityService;

    @GetMapping("/stats")
    @BizApi(summary = "总览统计", description = "客户/商机/联系人/跟进记录总览统计", tags = { "z-crm" })
    public Result<Map<String, Object>> stats() {
        Map<String, Object> result = new LinkedHashMap<>(customerService.stats());
        result.put("stages", opportunityService.statsByStage());
        return Result.success(result);
    }
}
