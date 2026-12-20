package com.zifang.z.crm.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.zifang.z.crm.core.common.exception.CrmBusinessException;
import com.zifang.z.crm.core.domain.entity.CrmContractDO;
import com.zifang.z.crm.core.domain.entity.CrmCustomerDO;
import com.zifang.z.crm.core.domain.entity.CrmOpportunityDO;
import com.zifang.z.crm.core.domain.entity.CrmPaymentDO;
import com.zifang.z.crm.core.domain.mapper.CrmContractMapper;
import com.zifang.z.crm.core.domain.mapper.CrmCustomerMapper;
import com.zifang.z.crm.core.domain.mapper.CrmOpportunityMapper;
import com.zifang.z.crm.core.domain.mapper.CrmPaymentMapper;
import com.zifang.z.crm.core.service.CrmContractService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 合同服务实现.
 */
@Service
public class CrmContractServiceImpl implements CrmContractService {

    private static final List<String> STATUSES = List.of(
            CrmContractDO.STATUS_DRAFT, CrmContractDO.STATUS_ACTIVE,
            CrmContractDO.STATUS_COMPLETED, CrmContractDO.STATUS_TERMINATED);

    @Resource
    private CrmContractMapper contractMapper;
    @Resource
    private CrmCustomerMapper customerMapper;
    @Resource
    private CrmOpportunityMapper opportunityMapper;
    @Resource
    private CrmPaymentMapper paymentMapper;

    @Override
    public List<CrmContractDO> list(String keyword, Long customerId, String status) {
        QueryWrapper<CrmContractDO> qw = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like("contract_no", keyword).or().like("title", keyword)
                    .or().like("owner", keyword).or().like("remark", keyword));
        }
        if (customerId != null) {
            qw.eq("customer_id", customerId);
        }
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
        }
        qw.orderByDesc("id");
        return contractMapper.selectList(qw);
    }

    @Override
    public CrmContractDO getById(Long id) {
        if (id == null) {
            throw new CrmBusinessException("合同 ID 不能为空");
        }
        CrmContractDO contract = contractMapper.selectById(id);
        if (contract == null) {
            throw new CrmBusinessException(404, "合同不存在: " + id);
        }
        return contract;
    }

    @Override
    public CrmContractDO create(CrmContractDO contract) {
        if (contract == null) {
            throw new CrmBusinessException("合同内容不能为空");
        }
        if (!StringUtils.hasText(contract.getTitle())) {
            throw new CrmBusinessException("合同标题不能为空");
        }
        if (contract.getCustomerId() == null) {
            throw new CrmBusinessException("客户不能为空");
        }
        CrmCustomerDO customer = customerMapper.selectById(contract.getCustomerId());
        if (customer == null) {
            throw new CrmBusinessException(404, "客户不存在: " + contract.getCustomerId());
        }
        if (contract.getOpportunityId() != null) {
            CrmOpportunityDO opportunity = opportunityMapper.selectById(contract.getOpportunityId());
            if (opportunity == null) {
                throw new CrmBusinessException(404, "商机不存在: " + contract.getOpportunityId());
            }
        }
        if (contract.getAmount() != null && contract.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new CrmBusinessException("合同金额不能为负数");
        }
        Date now = new Date();
        contract.setId(null);
        if (!StringUtils.hasText(contract.getContractNo())) {
            contract.setContractNo(generateContractNo());
        }
        if (!StringUtils.hasText(contract.getStatus())) {
            contract.setStatus(CrmContractDO.STATUS_DRAFT);
        }
        validateStatus(contract.getStatus());
        contract.setCreateTime(now);
        contract.setUpdateTime(now);
        contractMapper.insert(contract);
        return contract;
    }

    @Override
    public CrmContractDO update(Long id, CrmContractDO contract) {
        CrmContractDO existing = getById(id);
        if (contract == null) {
            throw new CrmBusinessException("更新内容不能为空");
        }
        if (contract.getTitle() != null) {
            if (!StringUtils.hasText(contract.getTitle())) {
                throw new CrmBusinessException("合同标题不能为空");
            }
            existing.setTitle(contract.getTitle());
        }
        if (contract.getContractNo() != null) existing.setContractNo(contract.getContractNo());
        if (contract.getCustomerId() != null) {
            if (customerMapper.selectById(contract.getCustomerId()) == null) {
                throw new CrmBusinessException(404, "客户不存在: " + contract.getCustomerId());
            }
            existing.setCustomerId(contract.getCustomerId());
        }
        if (contract.getOpportunityId() != null) existing.setOpportunityId(contract.getOpportunityId());
        if (contract.getAmount() != null) existing.setAmount(contract.getAmount());
        if (contract.getSignDate() != null) existing.setSignDate(contract.getSignDate());
        if (contract.getStartDate() != null) existing.setStartDate(contract.getStartDate());
        if (contract.getEndDate() != null) existing.setEndDate(contract.getEndDate());
        if (contract.getStatus() != null) {
            validateStatus(contract.getStatus());
            existing.setStatus(contract.getStatus());
        }
        if (contract.getOwner() != null) existing.setOwner(contract.getOwner());
        if (contract.getRemark() != null) existing.setRemark(contract.getRemark());
        existing.setUpdateTime(new Date());
        contractMapper.updateById(existing);
        return existing;
    }

    @Override
    public boolean delete(Long id) {
        getById(id);
        Long payments = paymentMapper.selectCount(new QueryWrapper<CrmPaymentDO>().eq("contract_id", id));
        if (payments != null && payments > 0) {
            throw new CrmBusinessException("合同下仍有回款记录，无法删除");
        }
        return contractMapper.deleteById(id) > 0;
    }

    @Override
    public CrmContractDO changeStatus(Long id, String status) {
        CrmContractDO contract = getById(id);
        validateStatus(status);
        String current = contract.getStatus();
        if (StringUtils.hasText(current) && current.equals(status)) {
            return contract;
        }
        boolean allowed;
        if (CrmContractDO.STATUS_ACTIVE.equals(status)) {
            allowed = CrmContractDO.STATUS_DRAFT.equals(current);
        } else if (CrmContractDO.STATUS_COMPLETED.equals(status)) {
            allowed = CrmContractDO.STATUS_ACTIVE.equals(current);
        } else if (CrmContractDO.STATUS_TERMINATED.equals(status)) {
            allowed = CrmContractDO.STATUS_DRAFT.equals(current) || CrmContractDO.STATUS_ACTIVE.equals(current);
        } else {
            allowed = false;
        }
        if (!allowed) {
            throw new CrmBusinessException("合同状态不允许从 " + current + " 流转到 " + status);
        }
        Date now = new Date();
        // 条件更新：并发流转只有基于当前状态的请求能成功
        int updated = contractMapper.update(null, new UpdateWrapper<CrmContractDO>()
                .eq("id", id)
                .eq("status", current)
                .set("status", status)
                .set("update_time", now));
        if (updated == 0) {
            throw new CrmBusinessException("合同状态已被其他操作变更，请刷新后重试: " + id);
        }
        contract.setStatus(status);
        contract.setUpdateTime(now);
        return contract;
    }

    @Override
    public List<Map<String, Object>> paymentSummary(Long contractId) {
        List<CrmPaymentDO> payments = paymentMapper.selectList(
                new QueryWrapper<CrmPaymentDO>().eq("contract_id", contractId).orderByDesc("id"));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (CrmPaymentDO p : payments) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", p.getId());
            row.put("paymentNo", p.getPaymentNo());
            row.put("amount", p.getAmount());
            row.put("paymentDate", p.getPaymentDate());
            row.put("method", p.getMethod());
            row.put("status", p.getStatus());
            rows.add(row);
        }
        return rows;
    }

    private void validateStatus(String status) {
        if (!StringUtils.hasText(status) || !STATUSES.contains(status)) {
            throw new CrmBusinessException("无效的合同状态: " + status + "，可选值: " + STATUSES);
        }
    }

    static String generateContractNo() {
        String ts = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        int rand = ThreadLocalRandom.current().nextInt(10, 100);
        return "CT" + ts + rand;
    }
}
