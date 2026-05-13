package com.parking.paymentservice.service.impl;

import com.parking.common.entity.PaymentRecord;
import com.parking.paymentservice.repository.PaymentRepository;
import com.parking.paymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 支付服务实现类
 * 作用：这是分布式停车管理系统的支付服务业务层实现，负责处理所有与支付相关的核心业务逻辑，包括支付记录管理。
 * 核心技术：基于Spring Boot 2.7.15框架，使用Spring Service注解声明业务组件；使用Spring Data JPA进行数据访问。
 * 结构设计：实现了PaymentService接口，包含支付记录查询、创建支付记录、完成支付等核心业务方法。
 * 系统作用：作为支付服务的业务逻辑核心，该类封装了复杂的支付业务规则，协调数据访问层和控制器层，确保支付流程的正确性和安全性。它提供支付记录管理功能，是系统的核心业务服务之一。
 */

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    public List<PaymentRecord> getAllPaymentRecords() {
        return paymentRepository.findAll();
    }

    @Override
    public PaymentRecord getPaymentRecordById(Long id) {
        return paymentRepository.findById(id).orElse(null);
    }

    @Override
    public PaymentRecord createPaymentRecord(PaymentRecord paymentRecord) {
        return paymentRepository.save(paymentRecord);
    }



    @Override
    public PaymentRecord completePayment(Long id) {
        PaymentRecord paymentRecord = paymentRepository.findById(id).orElse(null);
        if (paymentRecord != null) {
            paymentRecord.setStatus(PaymentRecord.PaymentStatus.SUCCESS);
            return paymentRepository.save(paymentRecord);
        }
        return null;
    }
}