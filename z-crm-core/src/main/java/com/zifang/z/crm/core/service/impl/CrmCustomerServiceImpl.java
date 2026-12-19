package com.zifang.z.crm.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zifang.z.crm.core.common.exception.CrmBusinessException;
import com.zifang.z.crm.core.domain.entity.CrmContactDO;
import com.zifang.z.crm.core.domain.entity.CrmContractDO;
import com.zifang.z.crm.core.domain.entity.CrmCustomerDO;
import com.zifang.z.crm.core.domain.entity.CrmFollowRecordDO;
import com.zifang.z.crm.core.domain.entity.CrmLeadDO;
import com.zifang.z.crm.core.domain.entity.CrmOpportunityDO;
import com.zifang.z.crm.core.domain.entity.CrmPaymentDO;
import com.zifang.z.crm.core.domain.entity.CrmTaskDO;
import com.zifang.z.crm.core.domain.entity.CrmTicketDO;
import com.zifang.z.crm.core.domain.mapper.CrmContactMapper;
import com.zifang.z.crm.core.domain.mapper.CrmContractMapper;
import com.zifang.z.crm.core.domain.mapper.CrmCustomerMapper;
import com.zifang.z.crm.core.domain.mapper.CrmFollowRecordMapper;
import com.zifang.z.crm.core.domain.mapper.CrmLeadMapper;
import com.zifang.z.crm.core.domain.mapper.CrmOpportunityMapper;
import com.zifang.z.crm.core.domain.mapper.CrmPaymentMapper;
import com.zifang.z.crm.core.domain.mapper.CrmTaskMapper;
import com.zifang.z.crm.core.domain.mapper.CrmTicketMapper;
import com.zifang.z.crm.core.service.CrmCustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 客户服务实现.
 */
@Service
public class CrmCustomerServiceImpl implements CrmCustomerService {

    @Resource
    private CrmCustomerMapper customerMapper;
    @Resource
    private CrmContactMapper contactMapper;
    @Resource
    private CrmOpportunityMapper opportunityMapper;
    @Resource
    private CrmFollowRecordMapper followRecordMapper;
    @Resource
    private CrmLeadMapper leadMapper;
    @Resource
    private CrmContractMapper contractMapper;
    @Resource
    private CrmPaymentMapper paymentMapper;
    @Resource
    private CrmTaskMapper taskMapper;
    @Resource
    private CrmTicketMapper ticketMapper;

    @Override
    public List<CrmCustomerDO> list(String keyword, String status, String level, String owner) {
        QueryWrapper<CrmCustomerDO> qw = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like("name", keyword).or().like("industry", keyword).or().like("phone", keyword));
        }
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
        }
        if (StringUtils.hasText(level)) {
            qw.eq("level", level);
        }
        if (StringUtils.hasText(owner)) {
            qw.eq("owner", owner);
        }
        qw.orderByDesc("id");
        return customerMapper.selectList(qw);
    }

    @Override
    public CrmCustomerDO getById(Long id) {
        if (id == null) {
            throw new CrmBusinessException("客户 ID 不能为空");
        }
        CrmCustomerDO customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new CrmBusinessException(404, "客户不存在: " + id);
        }
        return customer;
    }

    @Override
    public CrmCustomerDO create(CrmCustomerDO customer) {
        if (customer == null || !StringUtils.hasText(customer.getName())) {
            throw new CrmBusinessException("客户名称不能为空");
        }
        if (!StringUtils.hasText(customer.getStatus())) {
            customer.setStatus(CrmCustomerDO.STATUS_POTENTIAL);
        }
        if (!StringUtils.hasText(customer.getLevel())) {
            customer.setLevel("B");
        }
        Date now = new Date();
        customer.setId(null);
        customer.setCreateTime(now);
        customer.setUpdateTime(now);
        customerMapper.insert(customer);
        return customer;
    }

    @Override
    public CrmCustomerDO update(Long id, CrmCustomerDO customer) {
        CrmCustomerDO existing = getById(id);
        if (customer == null) {
            throw new CrmBusinessException("更新内容不能为空");
        }
        if (customer.getName() != null) {
            if (!StringUtils.hasText(customer.getName())) {
                throw new CrmBusinessException("客户名称不能为空");
            }
            existing.setName(customer.getName());
        }
        if (customer.getIndustry() != null) existing.setIndustry(customer.getIndustry());
        if (customer.getLevel() != null) existing.setLevel(customer.getLevel());
        if (customer.getStatus() != null) existing.setStatus(customer.getStatus());
        if (customer.getOwner() != null) existing.setOwner(customer.getOwner());
        if (customer.getPhone() != null) existing.setPhone(customer.getPhone());
        if (customer.getEmail() != null) existing.setEmail(customer.getEmail());
        if (customer.getAddress() != null) existing.setAddress(customer.getAddress());
        if (customer.getRemark() != null) existing.setRemark(customer.getRemark());
        existing.setUpdateTime(new Date());
        customerMapper.updateById(existing);
        return existing;
    }

    @Override
    @Transactional(transactionManager = "transactionManagerCrm", rollbackFor = Exception.class)
    public boolean delete(Long id) {
        getById(id);
        Long contacts = contactMapper.selectCount(new QueryWrapper<CrmContactDO>().eq("customer_id", id));
        Long opportunities = opportunityMapper.selectCount(new QueryWrapper<CrmOpportunityDO>().eq("customer_id", id));
        Long contracts = contractMapper.selectCount(new QueryWrapper<CrmContractDO>().eq("customer_id", id));
        Long tickets = ticketMapper.selectCount(new QueryWrapper<CrmTicketDO>().eq("customer_id", id));
        Long payments = paymentMapper.selectCount(new QueryWrapper<CrmPaymentDO>().eq("customer_id", id));
        if ((contacts != null && contacts > 0) || (opportunities != null && opportunities > 0)
                || (contracts != null && contracts > 0) || (tickets != null && tickets > 0)
                || (payments != null && payments > 0)) {
            throw new CrmBusinessException("客户下仍有联系人/商机/合同/回款/工单，无法删除");
        }
        // 清理该客户的跟进记录（跟进对象为 CUSTOMER 且 ID 为该客户）
        followRecordMapper.delete(new QueryWrapper<CrmFollowRecordDO>()
                .eq("target_type", "CUSTOMER").eq("target_id", id));
        return customerMapper.deleteById(id) > 0;
    }

    @Override
    public Map<String, Object> stats() {
        List<CrmCustomerDO> all = customerMapper.selectList(null);
        Map<String, Long> byStatus = new LinkedHashMap<>();
        byStatus.put(CrmCustomerDO.STATUS_POTENTIAL, 0L);
        byStatus.put(CrmCustomerDO.STATUS_ACTIVE, 0L);
        byStatus.put(CrmCustomerDO.STATUS_INACTIVE, 0L);
        byStatus.put(CrmCustomerDO.STATUS_LOST, 0L);
        Map<String, Long> byLevel = new LinkedHashMap<>();
        Map<String, Long> byIndustry = new LinkedHashMap<>();
        for (CrmCustomerDO c : all) {
            if (c.getStatus() != null) {
                byStatus.merge(c.getStatus(), 1L, Long::sum);
            }
            String level = StringUtils.hasText(c.getLevel()) ? c.getLevel() : "未分级";
            byLevel.merge(level, 1L, Long::sum);
            String industry = StringUtils.hasText(c.getIndustry()) ? c.getIndustry() : "未分类";
            byIndustry.merge(industry, 1L, Long::sum);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalCustomers", all.size());
        result.put("byStatus", byStatus);
        result.put("byLevel", byLevel);
        result.put("byIndustry", byIndustry);

        // 商机总量与金额
        List<CrmOpportunityDO> opportunities = opportunityMapper.selectList(null);
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal wonAmount = BigDecimal.ZERO;
        long openCount = 0L;
        for (CrmOpportunityDO o : opportunities) {
            if (o.getAmount() != null) {
                totalAmount = totalAmount.add(o.getAmount());
                if ("WON".equals(o.getStage())) {
                    wonAmount = wonAmount.add(o.getAmount());
                }
            }
            if (o.getStage() != null && !"WON".equals(o.getStage()) && !"LOST".equals(o.getStage())) {
                openCount++;
            }
        }
        result.put("totalOpportunities", opportunities.size());
        result.put("openOpportunities", openCount);
        result.put("totalOpportunityAmount", totalAmount);
        result.put("wonAmount", wonAmount);

        Long contacts = contactMapper.selectCount(null);
        Long follows = followRecordMapper.selectCount(null);
        result.put("totalContacts", contacts == null ? 0 : contacts);
        result.put("totalFollowRecords", follows == null ? 0 : follows);

        // 最近 5 条跟进
        List<CrmFollowRecordDO> recent = followRecordMapper.selectList(
                new QueryWrapper<CrmFollowRecordDO>().orderByDesc("follow_time").orderByDesc("id").last("LIMIT 5"));
        List<Map<String, Object>> recentList = new ArrayList<>();
        for (CrmFollowRecordDO r : recent) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("targetType", r.getTargetType());
            m.put("targetId", r.getTargetId());
            m.put("channel", r.getChannel());
            m.put("content", r.getContent());
            m.put("owner", r.getOwner());
            m.put("followTime", r.getFollowTime());
            recentList.add(m);
        }
        result.put("recentFollowRecords", recentList);

        // 线索 / 合同 / 回款 / 任务 / 工单汇总
        List<CrmLeadDO> leads = leadMapper.selectList(null);
        long convertedLeads = leads.stream().filter(l -> CrmLeadDO.STATUS_CONVERTED.equals(l.getStatus())).count();
        result.put("totalLeads", leads.size());
        result.put("convertedLeads", convertedLeads);

        List<CrmContractDO> contracts = contractMapper.selectList(null);
        BigDecimal contractAmount = BigDecimal.ZERO;
        BigDecimal activeContractAmount = BigDecimal.ZERO;
        for (CrmContractDO c : contracts) {
            BigDecimal amount = c.getAmount() == null ? BigDecimal.ZERO : c.getAmount();
            contractAmount = contractAmount.add(amount);
            if (CrmContractDO.STATUS_ACTIVE.equals(c.getStatus())) {
                activeContractAmount = activeContractAmount.add(amount);
            }
        }
        result.put("totalContracts", contracts.size());
        result.put("contractAmount", contractAmount);
        result.put("activeContractAmount", activeContractAmount);

        List<CrmPaymentDO> payments = paymentMapper.selectList(null);
        BigDecimal receivedPayment = BigDecimal.ZERO;
        BigDecimal pendingPayment = BigDecimal.ZERO;
        for (CrmPaymentDO p : payments) {
            BigDecimal amount = p.getAmount() == null ? BigDecimal.ZERO : p.getAmount();
            if (CrmPaymentDO.STATUS_RECEIVED.equals(p.getStatus())) {
                receivedPayment = receivedPayment.add(amount);
            } else {
                pendingPayment = pendingPayment.add(amount);
            }
        }
        result.put("totalPayments", payments.size());
        result.put("receivedPaymentAmount", receivedPayment);
        result.put("pendingPaymentAmount", pendingPayment);

        List<CrmTaskDO> tasks = taskMapper.selectList(null);
        long pendingTasks = tasks.stream().filter(t -> CrmTaskDO.STATUS_PENDING.equals(t.getStatus())).count();
        long doneTasks = tasks.stream().filter(t -> CrmTaskDO.STATUS_DONE.equals(t.getStatus())).count();
        result.put("totalTasks", tasks.size());
        result.put("pendingTasks", pendingTasks);
        result.put("doneTasks", doneTasks);

        List<CrmTicketDO> tickets = ticketMapper.selectList(null);
        long openTickets = tickets.stream().filter(t -> !CrmTicketDO.STATUS_CLOSED.equals(t.getStatus())
                && !CrmTicketDO.STATUS_RESOLVED.equals(t.getStatus())).count();
        result.put("totalTickets", tickets.size());
        result.put("openTickets", openTickets);

        return result;
    }
}
