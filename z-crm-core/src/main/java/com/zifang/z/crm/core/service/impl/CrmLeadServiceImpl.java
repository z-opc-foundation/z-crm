package com.zifang.z.crm.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.zifang.z.crm.core.common.exception.CrmBusinessException;
import com.zifang.z.crm.core.domain.entity.CrmContactDO;
import com.zifang.z.crm.core.domain.entity.CrmCustomerDO;
import com.zifang.z.crm.core.domain.entity.CrmLeadDO;
import com.zifang.z.crm.core.domain.mapper.CrmContactMapper;
import com.zifang.z.crm.core.domain.mapper.CrmCustomerMapper;
import com.zifang.z.crm.core.domain.mapper.CrmLeadMapper;
import com.zifang.z.crm.core.service.CrmLeadService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 线索服务实现.
 */
@Service
public class CrmLeadServiceImpl implements CrmLeadService {

    private static final List<String> STATUSES = List.of(
            CrmLeadDO.STATUS_NEW, CrmLeadDO.STATUS_CONTACTED, CrmLeadDO.STATUS_QUALIFIED,
            CrmLeadDO.STATUS_CONVERTED, CrmLeadDO.STATUS_INVALID);

    @Resource
    private CrmLeadMapper leadMapper;
    @Resource
    private CrmCustomerMapper customerMapper;
    @Resource
    private CrmContactMapper contactMapper;

    @Override
    public List<CrmLeadDO> list(String keyword, String status, String source, String owner) {
        QueryWrapper<CrmLeadDO> qw = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like("name", keyword).or().like("company", keyword)
                    .or().like("phone", keyword).or().like("email", keyword));
        }
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
        }
        if (StringUtils.hasText(source)) {
            qw.eq("source", source);
        }
        if (StringUtils.hasText(owner)) {
            qw.eq("owner", owner);
        }
        qw.orderByDesc("id");
        return leadMapper.selectList(qw);
    }

    @Override
    public CrmLeadDO getById(Long id) {
        if (id == null) {
            throw new CrmBusinessException("线索 ID 不能为空");
        }
        CrmLeadDO lead = leadMapper.selectById(id);
        if (lead == null) {
            throw new CrmBusinessException(404, "线索不存在: " + id);
        }
        return lead;
    }

    @Override
    public CrmLeadDO create(CrmLeadDO lead) {
        if (lead == null || !StringUtils.hasText(lead.getName())) {
            throw new CrmBusinessException("线索名称不能为空");
        }
        if (!StringUtils.hasText(lead.getStatus())) {
            lead.setStatus(CrmLeadDO.STATUS_NEW);
        }
        validateStatus(lead.getStatus());
        Date now = new Date();
        lead.setId(null);
        lead.setConvertedCustomerId(null);
        lead.setCreateTime(now);
        lead.setUpdateTime(now);
        leadMapper.insert(lead);
        return lead;
    }

    @Override
    public CrmLeadDO update(Long id, CrmLeadDO lead) {
        CrmLeadDO existing = getById(id);
        if (lead == null) {
            throw new CrmBusinessException("更新内容不能为空");
        }
        if (lead.getName() != null) {
            if (!StringUtils.hasText(lead.getName())) {
                throw new CrmBusinessException("线索名称不能为空");
            }
            existing.setName(lead.getName());
        }
        if (lead.getCompany() != null) existing.setCompany(lead.getCompany());
        if (lead.getPhone() != null) existing.setPhone(lead.getPhone());
        if (lead.getEmail() != null) existing.setEmail(lead.getEmail());
        if (lead.getSource() != null) existing.setSource(lead.getSource());
        if (lead.getStatus() != null) {
            if (CrmLeadDO.STATUS_CONVERTED.equals(lead.getStatus())
                    && !CrmLeadDO.STATUS_CONVERTED.equals(existing.getStatus())) {
                throw new CrmBusinessException("已转化状态只能通过转化接口设置");
            }
            validateStatus(lead.getStatus());
            existing.setStatus(lead.getStatus());
        }
        if (lead.getOwner() != null) existing.setOwner(lead.getOwner());
        if (lead.getRemark() != null) existing.setRemark(lead.getRemark());
        existing.setUpdateTime(new Date());
        leadMapper.updateById(existing);
        return existing;
    }

    @Override
    public boolean delete(Long id) {
        CrmLeadDO lead = getById(id);
        if (CrmLeadDO.STATUS_CONVERTED.equals(lead.getStatus())) {
            throw new CrmBusinessException("已转化的线索不能删除");
        }
        return leadMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional(transactionManager = "transactionManagerCrm", rollbackFor = Exception.class)
    public Map<String, Object> convert(Long id, CrmContactDO contact) {
        CrmLeadDO lead = getById(id);
        if (CrmLeadDO.STATUS_CONVERTED.equals(lead.getStatus())) {
            throw new CrmBusinessException("线索已转化，不能重复转化: " + id);
        }
        if (CrmLeadDO.STATUS_INVALID.equals(lead.getStatus())) {
            throw new CrmBusinessException("无效线索不能转化: " + id);
        }
        Date now = new Date();
        // 先条件更新抢占“已转化”状态（行锁串行化）：并发重复转化只有一个请求能成功建客户
        int claimed = leadMapper.update(null, new UpdateWrapper<CrmLeadDO>()
                .eq("id", id)
                .ne("status", CrmLeadDO.STATUS_CONVERTED)
                .ne("status", CrmLeadDO.STATUS_INVALID)
                .set("status", CrmLeadDO.STATUS_CONVERTED)
                .set("update_time", now));
        if (claimed == 0) {
            CrmLeadDO latest = leadMapper.selectOne(new QueryWrapper<CrmLeadDO>().eq("id", id).last("FOR UPDATE"));
            String status = latest == null ? null : latest.getStatus();
            if (CrmLeadDO.STATUS_CONVERTED.equals(status)) {
                throw new CrmBusinessException("线索已转化，不能重复转化: " + id);
            }
            if (CrmLeadDO.STATUS_INVALID.equals(status)) {
                throw new CrmBusinessException("无效线索不能转化: " + id);
            }
            throw new CrmBusinessException("线索状态已变化，无法转化: " + id);
        }
        CrmCustomerDO customer = new CrmCustomerDO();
        customer.setName(StringUtils.hasText(lead.getCompany()) ? lead.getCompany() : lead.getName());
        customer.setStatus(CrmCustomerDO.STATUS_POTENTIAL);
        customer.setLevel("B");
        customer.setOwner(lead.getOwner());
        customer.setPhone(lead.getPhone());
        customer.setEmail(lead.getEmail());
        customer.setRemark(lead.getRemark());
        customer.setCreateTime(now);
        customer.setUpdateTime(now);
        customerMapper.insert(customer);

        CrmContactDO persistedContact = null;
        if (contact != null && StringUtils.hasText(contact.getName())) {
            persistedContact = new CrmContactDO();
            persistedContact.setCustomerId(customer.getId());
            persistedContact.setName(contact.getName());
            persistedContact.setTitle(contact.getTitle());
            persistedContact.setPhone(StringUtils.hasText(contact.getPhone()) ? contact.getPhone() : lead.getPhone());
            persistedContact.setEmail(StringUtils.hasText(contact.getEmail()) ? contact.getEmail() : lead.getEmail());
            persistedContact.setIsPrimary(1);
            persistedContact.setRemark(contact.getRemark());
            persistedContact.setCreateTime(now);
            persistedContact.setUpdateTime(now);
            contactMapper.insert(persistedContact);
        }

        leadMapper.update(null, new UpdateWrapper<CrmLeadDO>()
                .eq("id", id)
                .set("converted_customer_id", customer.getId())
                .set("update_time", now));
        lead.setStatus(CrmLeadDO.STATUS_CONVERTED);
        lead.setConvertedCustomerId(customer.getId());
        lead.setUpdateTime(now);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("lead", lead);
        result.put("customer", customer);
        result.put("contact", persistedContact);
        return result;
    }

    private void validateStatus(String status) {
        if (!StringUtils.hasText(status) || !STATUSES.contains(status)) {
            throw new CrmBusinessException("无效的线索状态: " + status + "，可选值: " + STATUSES);
        }
    }
}
