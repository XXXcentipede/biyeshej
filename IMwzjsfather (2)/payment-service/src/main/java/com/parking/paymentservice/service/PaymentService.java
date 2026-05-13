package com.parking.paymentservice.service;

import com.parking.common.entity.PaymentRecord;

import java.util.List;

public interface PaymentService {
    List<PaymentRecord> getAllPaymentRecords();
    PaymentRecord getPaymentRecordById(Long id);
    PaymentRecord createPaymentRecord(PaymentRecord paymentRecord);
    PaymentRecord completePayment(Long id);
}