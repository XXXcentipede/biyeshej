package com.parking.eurekaserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka服务注册中心启动类
 * 作用：这是分布式停车管理系统的服务注册与发现中心，负责管理所有微服务实例的生命周期，包括注册、发现、健康监控和故障剔除。
 * 核心技术：基于Spring Boot 2.7.15框架，集成Spring Cloud Netflix Eureka Server组件，实现服务注册与发现功能。
 * 架构设计：采用独立部署的服务注册中心模式，支持高可用集群部署，所有微服务实例（如用户服务、支付服务、网关服务等）作为Eureka客户端，向注册中心注册自身信息并定期发送心跳包维持健康状态。
 * 系统作用：作为微服务架构的核心基础设施，Eureka服务注册中心解决了微服务间的服务发现问题，实现了服务实例的动态管理，支持服务的弹性伸缩和故障转移，确保系统在微服务架构下的高可用性和可靠性。所有服务间的调用都通过Eureka获取目标服务的实例信息，实现了服务的解耦和动态路由。
 */
@SpringBootApplication
@EnableEurekaServer // 启用Eureka Server功能
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }

}