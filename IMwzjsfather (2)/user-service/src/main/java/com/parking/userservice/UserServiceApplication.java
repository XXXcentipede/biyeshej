package com.parking.userservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 * 用户服务启动类
 * 作用：这是分布式停车管理系统的用户服务启动入口，负责初始化和启动用户服务，提供完整的用户管理功能，包括注册、登录、权限控制等。
 * 核心技术：基于Spring Boot 2.7.15框架，集成Spring Cloud Netflix Eureka Client实现服务注册与发现；使用Spring Data JPA进行数据访问；集成Spring Security实现RBAC权限控制；采用JWT进行用户认证。
 * 架构设计：采用微服务架构，独立部署的用户服务模块，与Eureka服务注册中心集成，通过RESTful API与其他服务通信。使用分层架构设计，包括控制器层、服务层、数据访问层，实现业务逻辑与数据访问的分离。
 * 系统作用：作为系统的核心基础服务之一，用户服务为整个系统提供用户身份验证和权限控制支持。它实现了完整的用户生命周期管理，包括注册、登录、信息更新、状态管理等功能，确保系统的安全性和数据隔离性。其他服务如支付服务、停车服务等都依赖于用户服务进行身份验证和权限检查，是系统安全体系的重要组成部分。
 */
@SpringBootApplication(scanBasePackages = {"com.parking.userservice", "com.parking.common.exception"})
@EnableEurekaClient // 启用Eureka客户端，注册到服务注册中心
@EntityScan(basePackages = "com.parking.common.entity") // 扫描公共模块中的实体类
@EnableJpaRepositories(basePackages = "com.parking.userservice.repository") // 扫描本模块中的repository
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }

}