package com.parking.systems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

/**
 * 系统管理服务启动类
 * 作用：作为分布式停车管理系统的系统管理服务，负责系统配置管理、日志管理、操作审计、系统监控等功能
 * 功能：
 * 1. 系统配置管理（查询、更新配置）
 * 2. 系统日志管理（查询、分析日志）
 * 3. 操作审计（记录用户操作行为）
 * 4. 系统监控（服务健康状态、性能指标监控）
 * 5. 系统告警（异常情况告警通知）
 * 
 * 该服务是系统的基础支撑服务，提供系统级别的管理和监控功能，
 * 确保系统的稳定运行和可维护性，为其他业务服务提供支持。
 */
@SpringBootApplication
@EnableEurekaClient // 启用Eureka客户端，注册到服务注册中心
public class SystemServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SystemServiceApplication.class, args);
    }

}