package com.parking.common.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.util.Date;

/**
 * 用户实体类
 * 作用：这是分布式停车管理系统的核心实体类之一，定义了用户的数据结构，用于存储和管理系统用户的基本信息。
 * 核心技术：基于JPA（Java Persistence API）实现ORM映射，使用Lombok注解简化代码，集成Hibernate的时间戳自动生成功能。
 * 结构设计：使用@Entity和@Table注解将类映射到数据库表，@Id和@GeneratedValue定义主键和生成策略，@Column定义字段属性和约束，@Enumerated定义角色枚举。使用Lombok的@Data、@NoArgsConstructor、@AllArgsConstructor注解自动生成getter、setter、构造函数等方法。
 * 系统作用：作为系统的核心数据模型，User实体类封装了用户的所有属性，包括基本信息（用户名、密码、姓名、电话、邮箱）、角色权限、状态信息和时间戳。它是用户服务、认证授权机制的基础，为系统提供了完整的用户数据支持。所有与用户相关的操作，如注册、登录、权限控制等，都依赖于这个实体类。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, columnDefinition = "enum('ADMIN', 'OPERATOR', 'USER') default 'USER'")
    private Role role;

    @Column(name = "name", length = 50)
    private String name;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "status", columnDefinition = "tinyint default 1")
    private Integer status;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private Date createTime;

    @UpdateTimestamp
    @Column(name = "update_time", nullable = false)
    private Date updateTime;

    /**
     * 用户角色枚举
     */
    public enum Role {
        ADMIN, OPERATOR, USER
    }
}
