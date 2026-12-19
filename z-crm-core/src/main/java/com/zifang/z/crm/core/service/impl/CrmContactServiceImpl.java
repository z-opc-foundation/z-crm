package com.zifang.z.crm.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zifang.z.crm.core.common.exception.CrmBusinessException;
import com.zifang.z.crm.core.domain.entity.CrmContactDO;
import com.zifang.z.crm.core.domain.entity.CrmCustomerDO;
import com.zifang.z.crm.core.domain.mapper.CrmContactMapper;
import com.zifang.z.crm.core.domain.mapper.CrmCustomerMapper;
import com.zifang.z.crm.core.service.CrmContactService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 联系人服务实现.
 */
@Service
public class CrmContactServiceImpl implements CrmContactService {

    @Resource
    private CrmContactMapper contactMapper;
    @Resource
    private CrmCustomerMapper customerMapper;

    @Override
    public List<CrmContactDO> list(Long customerId, String keyword) {
        QueryWrapper<CrmContactDO> qw = new QueryWrapper<>();
        if (customerId != null) {
            qw.eq("customer_id", customerId);
        }
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like("name", keyword).or().like("phone", keyword).or().like("email", keyword));
        }
        qw.orderByDesc("is_primary").orderByDesc("id");
        return contactMapper.selectList(qw);
    }

    @Override
    public CrmContactDO getById(Long id) {
        if (id == null) {
            throw new CrmBusinessException("联系人 ID 不能为空");
        }
        CrmContactDO contact = contactMapper.selectById(id);
        if (contact == null) {
            throw new CrmBusinessException(404, "联系人不存在: " + id);
        }
        return contact;
    }

    @Override
    public CrmContactDO create(CrmContactDO contact) {
        if (contact == null) {
            throw new CrmBusinessException("联系人内容不能为空");
        }
        if (contact.getCustomerId() == null) {
            throw new CrmBusinessException("所属客户不能为空");
        }
        requireCustomer(contact.getCustomerId());
        if (!StringUtils.hasText(contact.getName())) {
            throw new CrmBusinessException("联系人姓名不能为空");
        }
        if (contact.getIsPrimary() == null) {
            contact.setIsPrimary(0);
        }
        Date now = new Date();
        contact.setId(null);
        contact.setCreateTime(now);
        contact.setUpdateTime(now);
        contactMapper.insert(contact);
        return contact;
    }

    @Override
    public CrmContactDO update(Long id, CrmContactDO contact) {
        CrmContactDO existing = getById(id);
        if (contact == null) {
            throw new CrmBusinessException("更新内容不能为空");
        }
        if (contact.getCustomerId() != null) {
            requireCustomer(contact.getCustomerId());
            existing.setCustomerId(contact.getCustomerId());
        }
        if (contact.getName() != null) {
            if (!StringUtils.hasText(contact.getName())) {
                throw new CrmBusinessException("联系人姓名不能为空");
            }
            existing.setName(contact.getName());
        }
        if (contact.getTitle() != null) existing.setTitle(contact.getTitle());
        if (contact.getPhone() != null) existing.setPhone(contact.getPhone());
        if (contact.getEmail() != null) existing.setEmail(contact.getEmail());
        if (contact.getIsPrimary() != null) existing.setIsPrimary(contact.getIsPrimary());
        if (contact.getRemark() != null) existing.setRemark(contact.getRemark());
        existing.setUpdateTime(new Date());
        contactMapper.updateById(existing);
        return existing;
    }

    @Override
    public boolean delete(Long id) {
        getById(id);
        return contactMapper.deleteById(id) > 0;
    }

    private void requireCustomer(Long customerId) {
        CrmCustomerDO customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new CrmBusinessException("客户不存在: " + customerId);
        }
    }
}
