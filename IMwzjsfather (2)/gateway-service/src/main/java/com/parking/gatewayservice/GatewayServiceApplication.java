package com.parking.gatewayservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

/**
 * API网关启动类
 * 作用：这是分布式停车管理系统的统一API入口，负责所有外部请求的路由转发、负载均衡、权限验证和流量控制，是系统对外的唯一访问点。
 * 核心技术：基于Spring Boot 2.7.15框架，集成Spring Cloud Gateway组件，实现API网关功能；结合Spring Cloud LoadBalancer实现客户端负载均衡；集成Spring Security实现统一认证授权。
 * 架构设计：采用独立部署的网关层模式，所有外部请求首先经过网关，然后根据路由规则转发到对应的微服务实例。网关与Eureka服务注册中心集成，能够动态获取服务实例信息，支持负载均衡和服务发现。
 * 系统作用：作为系统的统一入口，API网关屏蔽了内部微服务的复杂性，为客户端提供简单、统一的API访问方式。它实现了请求路由、负载均衡、权限验证、限流熔断、跨域处理等核心功能，确保了系统的安全性、可靠性和可扩展性。所有外部请求都通过网关进行转发，便于进行统一的监控、日志记录和安全控制。
 */
@SpringBootApplication
@EnableEurekaClient // 启用Eureka客户端，注册到服务注册中心
public class GatewayServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayServiceApplication.class, args);
    }

}