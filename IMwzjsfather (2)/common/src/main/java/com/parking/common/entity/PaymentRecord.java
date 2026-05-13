package com.parking.common.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付记录实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "payment_record")
public class PaymentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "parking_record_id", nullable = false, foreignKey = @ForeignKey(name = "FK_PAYMENT_RECORD_PARKING"))
    private ParkingRecord parkingRecord;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, columnDefinition = "enum('ALIPAY', 'WECHAT')")
    private PaymentMethod paymentMethod;

    @Column(name = "transaction_id", nullable = false, length = 100)
    private String transactionId;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "payment_time", nullable = false)
    @CreationTimestamp
    private Date paymentTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "enum('SUCCESS', 'FAILED', 'REFUNDED') default 'SUCCESS'")
    private PaymentStatus status;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private Date createTime;

    @UpdateTimestamp
    @Column(name = "update_time", nullable = false)
    private Date updateTime;

    /**
     * 支付方式枚举
     */
    public enum PaymentMethod {
        ALIPAY, WECHAT, IC_CARD
    }

    /**
     * 支付状态枚举
     */
    public enum PaymentStatus {
        SUCCESS, FAILED, REFUNDED
    }
}
