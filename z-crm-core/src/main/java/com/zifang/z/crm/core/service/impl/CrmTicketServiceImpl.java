package com.zifang.z.crm.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zifang.z.crm.core.common.exception.CrmBusinessException;
import com.zifang.z.crm.core.domain.entity.CrmCustomerDO;
import com.zifang.z.crm.core.domain.entity.CrmTicketDO;
import com.zifang.z.crm.core.domain.mapper.CrmCustomerMapper;
import com.zifang.z.crm.core.domain.mapper.CrmTicketMapper;
import com.zifang.z.crm.core.service.CrmTicketService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 售后工单服务实现.
 */
@Service
public class CrmTicketServiceImpl implements CrmTicketService {

    private static final List<String> STATUSES = List.of(
            CrmTicketDO.STATUS_OPEN, CrmTicketDO.STATUS_PROCESSING,
            CrmTicketDO.STATUS_RESOLVED, CrmTicketDO.STATUS_CLOSED);
    private static final List<String> PRIORITIES = List.of("LOW", "MEDIUM", "HIGH", "URGENT");

    @Resource
    private CrmTicketMapper ticketMapper;
    @Resource
    private CrmCustomerMapper customerMapper;

    @Override
    public List<CrmTicketDO> list(String keyword, Long customerId, String status, String priority) {
        QueryWrapper<CrmTicketDO> qw = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like("ticket_no", keyword).or().like("title", keyword)
                    .or().like("content", keyword).or().like("assignee", keyword));
        }
        if (customerId != null) {
            qw.eq("customer_id", customerId);
        }
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
        }
        if (StringUtils.hasText(priority)) {
            qw.eq("priority", priority);
        }
        qw.orderByDesc("id");
        return ticketMapper.selectList(qw);
    }

    @Override
    public CrmTicketDO getById(Long id) {
        if (id == null) {
            throw new CrmBusinessException("工单 ID 不能为空");
        }
        CrmTicketDO ticket = ticketMapper.selectById(id);
        if (ticket == null) {
            throw new CrmBusinessException(404, "工单不存在: " + id);
        }
        return ticket;
    }

    @Override
    public CrmTicketDO create(CrmTicketDO ticket) {
        if (ticket == null) {
            throw new CrmBusinessException("工单内容不能为空");
        }
        if (!StringUtils.hasText(ticket.getTitle())) {
            throw new CrmBusinessException("工单标题不能为空");
        }
        if (ticket.getCustomerId() == null) {
            throw new CrmBusinessException("客户不能为空");
        }
        CrmCustomerDO customer = customerMapper.selectById(ticket.getCustomerId());
        if (customer == null) {
            throw new CrmBusinessException(404, "客户不存在: " + ticket.getCustomerId());
        }
        Date now = new Date();
        ticket.setId(null);
        if (!StringUtils.hasText(ticket.getTicketNo())) {
            ticket.setTicketNo(generateTicketNo());
        }
        if (!StringUtils.hasText(ticket.getStatus())) {
            ticket.setStatus(CrmTicketDO.STATUS_OPEN);
        }
        validateStatus(ticket.getStatus());
        if (!StringUtils.hasText(ticket.getPriority())) {
            ticket.setPriority("MEDIUM");
        }
        validatePriority(ticket.getPriority());
        ticket.setClosedTime(null);
        ticket.setCreateTime(now);
        ticket.setUpdateTime(now);
        ticketMapper.insert(ticket);
        return ticket;
    }

    @Override
    public CrmTicketDO update(Long id, CrmTicketDO ticket) {
        CrmTicketDO existing = getById(id);
        if (ticket == null) {
            throw new CrmBusinessException("更新内容不能为空");
        }
        if (ticket.getTitle() != null) {
            if (!StringUtils.hasText(ticket.getTitle())) {
                throw new CrmBusinessException("工单标题不能为空");
            }
            existing.setTitle(ticket.getTitle());
        }
        if (ticket.getContent() != null) existing.setContent(ticket.getContent());
        if (ticket.getPriority() != null) {
            validatePriority(ticket.getPriority());
            existing.setPriority(ticket.getPriority());
        }
        if (ticket.getStatus() != null) {
            validateStatus(ticket.getStatus());
            existing.setStatus(ticket.getStatus());
        }
        if (ticket.getAssignee() != null) existing.setAssignee(ticket.getAssignee());
        if (ticket.getResolution() != null) existing.setResolution(ticket.getResolution());
        existing.setUpdateTime(new Date());
        ticketMapper.updateById(existing);
        return existing;
    }

    @Override
    public boolean delete(Long id) {
        getById(id);
        return ticketMapper.deleteById(id) > 0;
    }

    @Override
    public CrmTicketDO resolve(Long id, String resolution) {
        CrmTicketDO ticket = getById(id);
        if (CrmTicketDO.STATUS_CLOSED.equals(ticket.getStatus())) {
            throw new CrmBusinessException("工单已关闭，无法解决: " + id);
        }
        if (!StringUtils.hasText(resolution)) {
            throw new CrmBusinessException("处理结果不能为空");
        }
        Date now = new Date();
        ticket.setStatus(CrmTicketDO.STATUS_RESOLVED);
        ticket.setResolution(resolution);
        ticket.setUpdateTime(now);
        ticketMapper.updateById(ticket);
        return ticket;
    }

    @Override
    public CrmTicketDO close(Long id) {
        CrmTicketDO ticket = getById(id);
        if (!CrmTicketDO.STATUS_RESOLVED.equals(ticket.getStatus())) {
            throw new CrmBusinessException("仅已解决的工单可以关闭，当前状态: " + ticket.getStatus());
        }
        Date now = new Date();
        ticket.setStatus(CrmTicketDO.STATUS_CLOSED);
        ticket.setClosedTime(now);
        ticket.setUpdateTime(now);
        ticketMapper.updateById(ticket);
        return ticket;
    }

    private void validateStatus(String status) {
        if (!StringUtils.hasText(status) || !STATUSES.contains(status)) {
            throw new CrmBusinessException("无效的工单状态: " + status + "，可选值: " + STATUSES);
        }
    }

    private void validatePriority(String priority) {
        if (!StringUtils.hasText(priority) || !PRIORITIES.contains(priority)) {
            throw new CrmBusinessException("无效的工单优先级: " + priority + "，可选值: " + PRIORITIES);
        }
    }

    static String generateTicketNo() {
        String ts = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        int rand = ThreadLocalRandom.current().nextInt(10, 100);
        return "TK" + ts + rand;
    }
}
