package com.parking.billingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

/**
 * 计费服务启动类
 * 作用：作为分布式停车管理系统的计费服务，负责计费规则管理、停车费用计算等核心功能
 * 功能：
 * 1. 计费规则的增删改查
 * 2. 停车费用自动计算
 * 3. 费用明细生成
 * 4. 支持多种计费模式（按时、按天、包月）
 * 5. 计费规则动态更新
 * 
 * 该服务提供灵活的计费规则配置，能够根据不同的停车时长和计费策略计算出准确的停车费用，
 * 为支付服务提供费用数据支持，是系统的重要业务服务之一。
 */
@SpringBootApplication
@EnableEurekaClient // 启用Eureka客户端，注册到服务注册中心
public class BillingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BillingServiceApplication.class, args);
    }

}