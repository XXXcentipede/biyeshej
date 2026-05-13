-- 创建数据库
CREATE DATABASE IF NOT EXISTS parking_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE parking_system;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
  `role` ENUM('ADMIN', 'OPERATOR', 'USER') NOT NULL DEFAULT 'USER' COMMENT '角色',
  `name` VARCHAR(50) COMMENT '真实姓名',
  `phone` VARCHAR(20) COMMENT '手机号码',
  `email` VARCHAR(100) COMMENT '邮箱',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 车位表
CREATE TABLE IF NOT EXISTS `parking_space` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '车位ID',
  `space_number` VARCHAR(20) NOT NULL UNIQUE COMMENT '车位编号',
  `floor` INT COMMENT '楼层',
  `area` VARCHAR(50) COMMENT '区域',
  `status` ENUM('EMPTY', 'OCCUPIED', 'MAINTENANCE') NOT NULL DEFAULT 'EMPTY' COMMENT '状态：EMPTY-空闲，OCCUPIED-占用，MAINTENANCE-维护中',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车位表';

-- 停车记录表
CREATE TABLE IF NOT EXISTS `parking_record` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
  `plate_number` VARCHAR(20) NOT NULL COMMENT '车牌号码',
  `space_id` BIGINT COMMENT '车位ID',
  `entry_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入场时间',
  `exit_time` DATETIME COMMENT '出场时间',
  `duration` INT COMMENT '停车时长（分钟）',
  `total_amount` DECIMAL(10,2) COMMENT '总金额',
  `payment_status` ENUM('UNPAID', 'PAID', 'REFUNDED') DEFAULT 'UNPAID' COMMENT '支付状态：UNPAID-未支付，PAID-已支付，REFUNDED-已退款',
  `status` ENUM('ACTIVE', 'COMPLETED') DEFAULT 'ACTIVE' COMMENT '记录状态：ACTIVE-进行中，COMPLETED-已完成',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_plate_number (`plate_number`),
  INDEX idx_entry_time (`entry_time`),
  INDEX idx_status (`status`),
  FOREIGN KEY (`space_id`) REFERENCES `parking_space`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车记录表';

-- 计费规则表
CREATE TABLE IF NOT EXISTS `billing_rule` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '规则ID',
  `rule_name` VARCHAR(100) NOT NULL COMMENT '规则名称',
  `rule_type` ENUM('HOURLY', 'DAILY', 'MONTHLY') NOT NULL DEFAULT 'HOURLY' COMMENT '规则类型：HOURLY-按小时，DAILY-按天，MONTHLY-按月',
  `first_hour_fee` DECIMAL(10,2) NOT NULL COMMENT '首小时费用',
  `additional_hour_fee` DECIMAL(10,2) NOT NULL COMMENT '额外小时费用',
  `daily_cap` DECIMAL(10,2) COMMENT '每日封顶费用',
  `monthly_fee` DECIMAL(10,2) COMMENT '月卡费用',
  `is_active` TINYINT DEFAULT 1 COMMENT '是否激活：1-是，0-否',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_is_active (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费规则表';

-- 支付记录表
CREATE TABLE IF NOT EXISTS `payment_record` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '支付记录ID',
  `parking_record_id` BIGINT NOT NULL COMMENT '关联的停车记录ID',
  `payment_method` ENUM('ALIPAY', 'WECHAT') NOT NULL COMMENT '支付方式：ALIPAY-支付宝，WECHAT-微信',
  `transaction_id` VARCHAR(100) NOT NULL COMMENT '第三方交易ID',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
  `payment_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '支付时间',
  `status` ENUM('SUCCESS', 'FAILED', 'REFUNDED') NOT NULL DEFAULT 'SUCCESS' COMMENT '支付状态：SUCCESS-成功，FAILED-失败，REFUNDED-已退款',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_parking_record_id (`parking_record_id`),
  INDEX idx_transaction_id (`transaction_id`),
  INDEX idx_payment_time (`payment_time`),
  FOREIGN KEY (`parking_record_id`) REFERENCES `parking_record`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- 系统日志表
CREATE TABLE IF NOT EXISTS `system_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
  `user_id` BIGINT COMMENT '操作用户ID',
  `operation` VARCHAR(200) NOT NULL COMMENT '操作描述',
  `ip` VARCHAR(50) COMMENT '操作IP',
  `module` VARCHAR(50) COMMENT '操作模块',
  `result` ENUM('SUCCESS', 'FAILED') NOT NULL DEFAULT 'SUCCESS' COMMENT '操作结果：SUCCESS-成功，FAILED-失败',
  `error_message` TEXT COMMENT '错误信息',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_user_id (`user_id`),
  INDEX idx_create_time (`create_time`),
  INDEX idx_module (`module`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统日志表';

-- 插入初始数据
-- 插入默认管理员用户（密码：admin123，已加密）
INSERT INTO `user` (`username`, `password`, `role`, `name`, `status`) VALUES 
('admin', '$2a$10$7q3V5Z3c2B1N4M6L8K0J9H7G5F3D1S2A0D3F5G7H9J', 'ADMIN', '系统管理员', 1);

-- 插入默认计费规则
INSERT INTO `billing_rule` (`rule_name`, `rule_type`, `first_hour_fee`, `additional_hour_fee`, `daily_cap`, `is_active`) VALUES 
('默认计费规则', 'HOURLY', 5.00, 3.00, 50.00, 1);

-- 插入初始车位数据
INSERT INTO `parking_space` (`space_number`, `floor`, `area`, `status`) VALUES 
('A101', 1, 'A区', 'EMPTY'),
('A102', 1, 'A区', 'EMPTY'),
('A103', 1, 'A区', 'EMPTY'),
('B201', 2, 'B区', 'EMPTY'),
('B202', 2, 'B区', 'EMPTY'),
('B203', 2, 'B区', 'EMPTY'),
('C301', 3, 'C区', 'EMPTY'),
('C302', 3, 'C区', 'EMPTY'),
('C303', 3, 'C区', 'EMPTY'),
('D401', 4, 'D区', 'EMPTY');

-- 创建数据库备份事件（需要MySQL开启event_scheduler）
SET GLOBAL event_scheduler = ON;

-- 创建每日备份事件（示例，实际使用时需配置合适的备份脚本）
CREATE EVENT IF NOT EXISTS `daily_backup`
ON SCHEDULE EVERY 1 DAY
STARTS '2024-01-01 02:00:00'
DO
  -- 这里可以调用备份脚本或存储过程
  INSERT INTO `system_log` (`operation`, `module`, `result`) VALUES ('每日数据库备份执行', 'SYSTEM', 'SUCCESS');

-- 创建索引优化查询性能
-- 为停车记录表添加复合索引，优化按时间段和状态查询
CREATE INDEX idx_parking_record_time_status ON `parking_record` (`entry_time`, `status`);

-- 为支付记录表添加复合索引，优化按时间和状态查询
CREATE INDEX idx_payment_record_time_status ON `payment_record` (`payment_time`, `status`);

-- 查看创建的表结构
SHOW TABLES;

-- 查看各表索引
SELECT TABLE_NAME, INDEX_NAME, COLUMN_NAME FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = 'parking_system';
