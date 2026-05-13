package com.parking.common.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * IC卡实体类
 * 作用：用于存储用户IC卡信息，包括卡编号、余额、状态等
 */
@Entity
@Table(name = "ic_card")
public class ICCard implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_no", unique = true, nullable = false, length = 32)
    private String cardNo;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "balance", nullable = false, precision = 10, scale = 2)
    private Double balance;

    @Column(name = "status", nullable = false)
    private Integer status; // 1-正常，2-冻结，3-注销

    @Column(name = "create_time", nullable = false)
    private Date createTime;

    @Column(name = "update_time")
    private Date updateTime;

    @Column(name = "remark", length = 255)
    private String remark;

    // 状态常量
    public static final int STATUS_NORMAL = 1;
    public static final int STATUS_FROZEN = 2;
    public static final int STATUS_CANCELLED = 3;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
