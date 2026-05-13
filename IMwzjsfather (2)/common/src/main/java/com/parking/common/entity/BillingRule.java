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
 * 计费规则实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "billing_rule")
public class BillingRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rule_name", nullable = false, length = 100)
    private String ruleName;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false, columnDefinition = "enum('HOURLY', 'DAILY', 'MONTHLY') default 'HOURLY'")
    private RuleType ruleType;

    @Column(name = "first_hour_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal firstHourFee;

    @Column(name = "additional_hour_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal additionalHourFee;

    @Column(name = "daily_cap", precision = 10, scale = 2)
    private BigDecimal dailyCap;

    @Column(name = "monthly_fee", precision = 10, scale = 2)
    private BigDecimal monthlyFee;

    @Column(name = "is_active", columnDefinition = "tinyint default 1")
    private Integer isActive;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private Date createTime;

    @UpdateTimestamp
    @Column(name = "update_time", nullable = false)
    private Date updateTime;

    /**
     * 规则类型枚举
     */
    public enum RuleType {
        HOURLY, DAILY, MONTHLY
    }
}
