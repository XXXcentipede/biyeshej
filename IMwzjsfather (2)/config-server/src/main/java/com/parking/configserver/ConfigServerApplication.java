package com.parking.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

/**
 * 配置中心启动类
 * 作用：这是分布式停车管理系统的集中式配置管理中心，负责统一管理所有微服务的配置文件，实现配置的集中存储、版本控制和动态更新。
 * 核心技术：基于Spring Boot 2.7.15框架，集成Spring Cloud Config Server组件，实现配置中心功能；支持Git存储配置文件，实现版本管理；与Eureka服务注册中心集成，实现高可用部署。
 * 架构设计：采用独立部署的配置中心模式，所有微服务作为Config Client向配置中心获取配置信息。配置文件存储在本地Git仓库中，支持配置的版本管理和回滚。配置中心与Eureka集成，便于微服务发现和高可用部署。
 * 系统作用：作为系统的配置管理核心，配置中心实现了配置的集中化管理，避免了配置文件的分散维护，提高了配置管理的效率和一致性。它支持配置的动态更新，无需重启微服务即可应用新的配置，提高了系统的灵活性和可维护性。同时，配置中心还提供了配置的加密解密功能，增强了配置信息的安全性。
 */
@SpringBootApplication
@EnableConfigServer // 启用配置中心功能
@EnableEurekaClient // 启用Eureka客户端，注册到服务注册中心
public class ConfigServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }

}