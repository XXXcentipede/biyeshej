package com.parking.recordservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 停车记录服务启动类
 * 作用：作为分布式停车管理系统的停车记录服务，负责车辆入场、出场记录管理、停车时长计算等核心功能
 * 功能：
 * 1. 车辆入场记录创建
 * 2. 车辆出场记录更新
 * 3. 停车时长自动计算
 * 4. 停车记录查询与统计
 * 5. 与车位服务集成，更新车位状态
 * 6. 与计费服务集成，计算停车费用
 * 
 * 该服务是系统的核心业务服务之一，通过分布式锁保证数据一致性，
 * 异步处理入场出场记录，确保系统在高并发场景下的稳定性和可靠性。
 */
@SpringBootApplication
@EnableEurekaClient // 启用Eureka客户端，注册到服务注册中心
@EnableFeignClients // 启用Feign客户端，实现服务间调用
public class RecordServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecordServiceApplication.class, args);
    }

}