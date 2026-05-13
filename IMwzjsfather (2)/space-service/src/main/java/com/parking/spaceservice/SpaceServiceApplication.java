package com.parking.spaceservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

/**
 * 车位服务启动类
 * 作用：作为分布式停车管理系统的车位服务，负责车位信息管理、状态监控、查询与分配等核心功能
 * 功能：
 * 1. 车位信息的增删改查
 * 2. 车位状态实时监控与更新（空闲、占用、维护中）
 * 3. 可用车位查询与智能分配
 * 4. 车位使用统计与分析
 * 5. 与停车记录服务集成，实现车位状态联动更新
 * 
 * 该服务通过Redis缓存车位状态，提高查询性能，确保系统能够实时响应车位查询请求，
 * 为车辆入场提供快速的车位分配服务。
 */
@SpringBootApplication
@EnableEurekaClient // 启用Eureka客户端，注册到服务注册中心
public class SpaceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpaceServiceApplication.class, args);
    }

}