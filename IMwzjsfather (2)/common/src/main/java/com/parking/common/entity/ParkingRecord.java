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
 * 停车记录实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "parking_record")
public class ParkingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plate_number", nullable = false, length = 20)
    private String plateNumber;

    @ManyToOne
    @JoinColumn(name = "space_id", foreignKey = @ForeignKey(name = "FK_PARKING_RECORD_SPACE"))
    private ParkingSpace space;

    @Column(name = "entry_time", nullable = false, updatable = false)
    @CreationTimestamp
    private Date entryTime;

    @Column(name = "exit_time")
    private Date exitTime;

    @Column(name = "duration")
    private Integer duration; // 停车时长（分钟）

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", columnDefinition = "enum('UNPAID', 'PAID', 'REFUNDED') default 'UNPAID'")
    private PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", columnDefinition = "enum('ACTIVE', 'COMPLETED') default 'ACTIVE'")
    private RecordStatus status;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private Date createTime;

    @UpdateTimestamp
    @Column(name = "update_time", nullable = false)
    private Date updateTime;

    /**
     * 支付状态枚举
     */
    public enum PaymentStatus {
        UNPAID, PAID, REFUNDED
    }

    /**
     * 记录状态枚举
     */
    public enum RecordStatus {
        ACTIVE, COMPLETED
    }
}
