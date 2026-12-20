package com.zifang.z.crm.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.zifang.z.crm.core.common.exception.CrmBusinessException;
import com.zifang.z.crm.core.domain.entity.CrmContractDO;
import com.zifang.z.crm.core.domain.entity.CrmPaymentDO;
import com.zifang.z.crm.core.domain.mapper.CrmContractMapper;
import com.zifang.z.crm.core.domain.mapper.CrmPaymentMapper;
import com.zifang.z.crm.core.service.CrmPaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 回款服务实现.
 */
@Service
public class CrmPaymentServiceImpl implements CrmPaymentService {

    @Resource
    private CrmPaymentMapper paymentMapper;
    @Resource
    private CrmContractMapper contractMapper;

    @Override
    public List<CrmPaymentDO> list(Long contractId, Long customerId, String status) {
        QueryWrapper<CrmPaymentDO> qw = new QueryWrapper<>();
        if (contractId != null) {
            qw.eq("contract_id", contractId);
        }
        if (customerId != null) {
            qw.eq("customer_id", customerId);
        }
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
        }
        qw.orderByDesc("id");
        return paymentMapper.selectList(qw);
    }

    @Override
    public CrmPaymentDO getById(Long id) {
        if (id == null) {
            throw new CrmBusinessException("回款 ID 不能为空");
        }
        CrmPaymentDO payment = paymentMapper.selectById(id);
        if (payment == null) {
            throw new CrmBusinessException(404, "回款记录不存在: " + id);
        }
        return payment;
    }

    @Override
    @Transactional(transactionManager = "transactionManagerCrm", rollbackFor = Exception.class)
    public CrmPaymentDO create(CrmPaymentDO payment) {
        if (payment == null) {
            throw new CrmBusinessException("回款内容不能为空");
        }
        if (payment.getContractId() == null) {
            throw new CrmBusinessException("合同不能为空");
        }
        CrmContractDO contract = contractMapper.selectById(payment.getContractId());
        if (contract == null) {
            throw new CrmBusinessException(404, "合同不存在: " + payment.getContractId());
        }
        if (payment.getAmount() == null || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CrmBusinessException("回款金额必须大于 0");
        }
        Date now = new Date();
        payment.setId(null);
        if (!StringUtils.hasText(payment.getPaymentNo())) {
            payment.setPaymentNo(generatePaymentNo());
        }
        if (payment.getCustomerId() == null) {
            payment.setCustomerId(contract.getCustomerId());
        }
        if (!StringUtils.hasText(payment.getStatus())) {
            payment.setStatus(CrmPaymentDO.STATUS_PENDING);
        } else if (!CrmPaymentDO.STATUS_PENDING.equals(payment.getStatus())
                && !CrmPaymentDO.STATUS_RECEIVED.equals(payment.getStatus())) {
            throw new CrmBusinessException("无效的回款状态: " + payment.getStatus());
        }
        if (!StringUtils.hasText(payment.getMethod())) {
            payment.setMethod("BANK");
        }
        payment.setCreateTime(now);
        payment.setUpdateTime(now);
        paymentMapper.insert(payment);
        // 已回款状态：更新合同为 ACTIVE（若还是草稿）
        if (CrmPaymentDO.STATUS_RECEIVED.equals(payment.getStatus()) && CrmContractDO.STATUS_DRAFT.equals(contract.getStatus())) {
            contractMapper.update(null, new UpdateWrapper<CrmContractDO>()
                    .eq("id", contract.getId())
                    .eq("status", CrmContractDO.STATUS_DRAFT)
                    .set("status", CrmContractDO.STATUS_ACTIVE)
                    .set("update_time", now));
            contract.setStatus(CrmContractDO.STATUS_ACTIVE);
            contract.setUpdateTime(now);
        }
        return payment;
    }

    @Override
    public CrmPaymentDO update(Long id, CrmPaymentDO payment) {
        CrmPaymentDO existing = getById(id);
        if (payment == null) {
            throw new CrmBusinessException("更新内容不能为空");
        }
        if (payment.getAmount() != null) {
            if (payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new CrmBusinessException("回款金额必须大于 0");
            }
            existing.setAmount(payment.getAmount());
        }
        if (payment.getPaymentDate() != null) existing.setPaymentDate(payment.getPaymentDate());
        if (payment.getMethod() != null) existing.setMethod(payment.getMethod());
        if (payment.getInvoiceNo() != null) existing.setInvoiceNo(payment.getInvoiceNo());
        if (payment.getOwner() != null) existing.setOwner(payment.getOwner());
        if (payment.getRemark() != null) existing.setRemark(payment.getRemark());
        if (payment.getStatus() != null) {
            if (!CrmPaymentDO.STATUS_PENDING.equals(payment.getStatus())
                    && !CrmPaymentDO.STATUS_RECEIVED.equals(payment.getStatus())) {
                throw new CrmBusinessException("无效的回款状态: " + payment.getStatus());
            }
            existing.setStatus(payment.getStatus());
        }
        existing.setUpdateTime(new Date());
        paymentMapper.updateById(existing);
        return existing;
    }

    @Override
    public boolean delete(Long id) {
        getById(id);
        return paymentMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional(transactionManager = "transactionManagerCrm", rollbackFor = Exception.class)
    public CrmPaymentDO confirm(Long id) {
        CrmPaymentDO payment = getById(id);
        if (CrmPaymentDO.STATUS_RECEIVED.equals(payment.getStatus())) {
            throw new CrmBusinessException("回款已确认，不能重复确认: " + id);
        }
        Date now = new Date();
        Date paymentDate = payment.getPaymentDate() == null ? now : payment.getPaymentDate();
        // 条件更新：并发重复确认只有一笔成功
        int updated = paymentMapper.update(null, new UpdateWrapper<CrmPaymentDO>()
                .eq("id", id)
                .ne("status", CrmPaymentDO.STATUS_RECEIVED)
                .set("status", CrmPaymentDO.STATUS_RECEIVED)
                .set("payment_date", paymentDate)
                .set("update_time", now));
        if (updated == 0) {
            throw new CrmBusinessException("回款已确认，不能重复确认: " + id);
        }
        payment.setStatus(CrmPaymentDO.STATUS_RECEIVED);
        payment.setPaymentDate(paymentDate);
        payment.setUpdateTime(now);
        CrmContractDO contract = contractMapper.selectById(payment.getContractId());
        if (contract != null && CrmContractDO.STATUS_DRAFT.equals(contract.getStatus())) {
            contractMapper.update(null, new UpdateWrapper<CrmContractDO>()
                    .eq("id", contract.getId())
                    .eq("status", CrmContractDO.STATUS_DRAFT)
                    .set("status", CrmContractDO.STATUS_ACTIVE)
                    .set("update_time", now));
            contract.setStatus(CrmContractDO.STATUS_ACTIVE);
            contract.setUpdateTime(now);
        }
        return payment;
    }

    @Override
    public Map<String, Object> contractSummary(Long contractId) {
        CrmContractDO contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new CrmBusinessException(404, "合同不存在: " + contractId);
        }
        List<CrmPaymentDO> payments = paymentMapper.selectList(
                new QueryWrapper<CrmPaymentDO>().eq("contract_id", contractId));
        BigDecimal received = BigDecimal.ZERO;
        BigDecimal pending = BigDecimal.ZERO;
        for (CrmPaymentDO p : payments) {
            BigDecimal amount = p.getAmount() == null ? BigDecimal.ZERO : p.getAmount();
            if (CrmPaymentDO.STATUS_RECEIVED.equals(p.getStatus())) {
                received = received.add(amount);
            } else {
                pending = pending.add(amount);
            }
        }
        BigDecimal contractAmount = contract.getAmount() == null ? BigDecimal.ZERO : contract.getAmount();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("contractId", contractId);
        result.put("contractAmount", contractAmount);
        result.put("receivedAmount", received);
        result.put("pendingAmount", pending);
        result.put("unpaidAmount", contractAmount.subtract(received));
        result.put("paymentCount", payments.size());
        return result;
    }

    static String generatePaymentNo() {
        String ts = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        int rand = ThreadLocalRandom.current().nextInt(10, 100);
        return "PM" + ts + rand;
    }
}
