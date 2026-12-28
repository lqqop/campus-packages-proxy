CREATE DATABASE IF NOT EXISTS campus_express DEFAULT CHARACTER SET utf8mb4;
USE campus_express;

CREATE TABLE IF NOT EXISTS sys_user (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    balance DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS express_order (
                                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                             order_no VARCHAR(40) UNIQUE NOT NULL,
    pickup_code VARCHAR(50) NOT NULL,
    pickup_address VARCHAR(120),
    delivery_building VARCHAR(50) NOT NULL,
    delivery_address VARCHAR(150) NOT NULL,
    publisher_id BIGINT NOT NULL,
    courier_id BIGINT NULL,
    status VARCHAR(20) NOT NULL DEFAULT '待接单',
    reward DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    timeout_at DATETIME NULL,
    cancelled_reason VARCHAR(200),
    version INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_publisher (publisher_id),
    INDEX idx_courier (courier_id),
    INDEX idx_building (delivery_building)
    );

CREATE TABLE IF NOT EXISTS order_appeal (
                                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                            order_id BIGINT NOT NULL,
                                            applicant_id BIGINT NOT NULL,
                                            appeal_type VARCHAR(20) NOT NULL,
    reason VARCHAR(300) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT '待审核',
    admin_id BIGINT NULL,
    handle_remark VARCHAR(300),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    handled_at DATETIME NULL
    );

CREATE TABLE IF NOT EXISTS wallet_log (
                                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                          user_id BIGINT NOT NULL,
                                          order_id BIGINT NULL,
                                          direction VARCHAR(10) NOT NULL DEFAULT 'IN',
    amount DECIMAL(10,2) NOT NULL,
    balance_after DECIMAL(10,2) NOT NULL,
    remark VARCHAR(200),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_order_in (user_id, order_id, direction)
    );

INSERT INTO sys_user(username,password,nickname,role,balance) VALUES
                                                                  ('admin','123456','管理员','ADMIN',0),
                                                                  ('li','123456','李涛','USER',100),
                                                                  ('zhang','123456','张同学','USER',100),
                                                                  ('wang','123456','王同学','USER',100)
    ON DUPLICATE KEY UPDATE nickname=VALUES(nickname);