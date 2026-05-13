package com.parking.common.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.util.Date;

/**
 * 系统日志实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "system_log")
public class SystemLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "FK_SYSTEM_LOG_USER"))
    private User user;

    @Column(name = "operation", nullable = false, length = 200)
    private String operation;

    @Column(name = "ip", length = 50)
    private String ip;

    @Column(name = "module", length = 50)
    private String module;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, columnDefinition = "enum('SUCCESS', 'FAILED') default 'SUCCESS'")
    private OperationResult result;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private Date createTime;

    /**
     * 操作结果枚举
     */
    public enum OperationResult {
        SUCCESS, FAILED
    }
}
