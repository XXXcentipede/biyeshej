package com.parking.reportservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 报表服务启动类
 * 作用：作为分布式停车管理系统的报表服务，负责停车数据统计、收入统计分析、报表生成与导出等功能
 * 功能：
 * 1. 生成日报、月报、年报
 * 2. 停车数据统计与分析
 * 3. 收入统计与趋势分析
 * 4. 报表导出功能（Excel、PDF等）
 * 5. 多维度数据查询与可视化
 * 
 * 该服务通过整合各业务服务的数据，提供全面的数据分析和报表生成功能，
 * 帮助管理层了解停车场运营情况，做出数据驱动的决策，是系统的重要分析服务之一。
 */
@SpringBootApplication
@EnableEurekaClient // 启用Eureka客户端，注册到服务注册中心
@EnableFeignClients // 启用Feign客户端，实现服务间调用
public class ReportServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReportServiceApplication.class, args);
    }

}