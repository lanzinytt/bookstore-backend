-- 设置全局字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 微服务分库初始化脚本
-- 库划分：bookstore_product | bookstore_user | bookstore_order | bookstore_seckill

-- ============================================================================
-- PRODUCT SERVICE 数据库
-- ============================================================================
CREATE DATABASE IF NOT EXISTS bookstore_product CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bookstore_product;
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建分类表
CREATE TABLE IF NOT EXISTS category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
  name VARCHAR(100) NOT NULL UNIQUE COMMENT '分类名称',
  description TEXT COMMENT '分类描述',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书分类表';

-- 创建出版商表
CREATE TABLE IF NOT EXISTS publisher (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '出版商ID',
  name VARCHAR(100) NOT NULL UNIQUE COMMENT '出版商名称',
  address VARCHAR(255) COMMENT '地址',
  phone VARCHAR(20) COMMENT '电话',
  email VARCHAR(100) COMMENT '邮箱',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='出版商表';

-- 创建图书表
CREATE TABLE IF NOT EXISTS book (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图书ID',
  title VARCHAR(255) NOT NULL COMMENT '书名',
  author VARCHAR(128) COMMENT '作者',
  category_id BIGINT COMMENT '分类ID',
  publisher_id BIGINT COMMENT '出版商ID',
  price BIGINT NOT NULL COMMENT '价格（单位：分）',
  stock BIGINT DEFAULT 0 COMMENT '库存数量',
  description TEXT COMMENT '图书描述',
  image_url VARCHAR(500) COMMENT '图书封面图片URL',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_category (category_id),
  INDEX idx_publisher (publisher_id),
  INDEX idx_title (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书表';

-- 初始化分类数据
INSERT INTO category (name, description) VALUES 
('文学', '文学类书籍'),
('技术', '计算机编程类书籍'),
('历史', '历史类书籍'),
('科学', '科学相关书籍');

-- 初始化出版商数据
INSERT INTO publisher (name, address, phone, email) VALUES 
('人民文学出版社', '北京市朝阳区', '010-12345678', 'contact@rwyx.com'),
('机械工业出版社', '北京市海淀区', '010-87654321', 'tech@machine.com'),
('中华书局', '北京市东城区', '010-11223344', 'info@zhonghua.com');

-- 初始化图书数据
INSERT INTO book (title, author, category_id, publisher_id, price, stock, description, image_url) VALUES 
('活着', '余华', 1, 1, 2499, 50, '一个人一生的追求和放下的故事', 'https://cdn.example.com/books/huozhe.jpg'),
('Java核心技术', '史蒂夫·霍尔兹纳', 2, 2, 9999, 30, 'Java编程的经典教材', 'https://cdn.example.com/books/java-core.jpg'),
('明朝那些事儿', '当年明月', 3, 3, 3499, 40, '深度解读明朝历史', 'https://cdn.example.com/books/mingchao.jpg'),
('时间简史', '史蒂芬·霍金', 4, 1, 4499, 25, '宇宙起源与黑洞探秘', 'https://cdn.example.com/books/time-brief.jpg'),
('Python高效编程', '韦斯利·钱', 2, 2, 8999, 35, 'Python编程最佳实践', 'https://cdn.example.com/books/python-efficient.jpg');

-- ============================================================================
-- USER SERVICE 数据库
-- ============================================================================
CREATE DATABASE IF NOT EXISTS bookstore_user CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bookstore_user;
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建账户表（管理员和用户账户）
CREATE TABLE IF NOT EXISTS account (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '账户ID',
  username VARCHAR(64) NOT NULL UNIQUE COMMENT '用户名',
  password VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
  status BOOLEAN DEFAULT TRUE COMMENT '账户状态：true=活跃 false=禁用',
  role INT DEFAULT 0 COMMENT '角色 0=普通用户 1=普通管理员 2=超级管理员',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_username (username),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='账户表';

-- 创建客户表
CREATE TABLE IF NOT EXISTS customer (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '客户ID',
  account_id BIGINT NOT NULL UNIQUE COMMENT '账户ID',
  name VARCHAR(100) COMMENT '客户姓名',
  phone VARCHAR(20) COMMENT '联系电话',
  address VARCHAR(255) COMMENT '收货地址',
  register_time DATETIME COMMENT '注册时间',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_account (account_id),
  INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户表';

-- 创建邀请码表
CREATE TABLE IF NOT EXISTS sharecode (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '邀请码ID',
  code VARCHAR(255) NOT NULL UNIQUE COMMENT '邀请码',
  expires_at DATETIME NOT NULL COMMENT '过期时间',
  status BOOLEAN DEFAULT TRUE COMMENT '状态 0=已用 1=可用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_code (code),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='邀请码表';

-- 初始化账户数据
INSERT INTO account (username, password, status, role) VALUES 
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86AGR0wqW4m', 1, 2),
('user1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86AGR0wqW4m', 1, 0),
('user2', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86AGR0wqW4m', 1, 0);

-- 初始化客户数据
INSERT INTO customer (account_id, name, phone, address, register_time) VALUES 
(2, '张三', '13800138000', '北京市朝阳区建国路88号', NOW()),
(3, '李四', '13900139000', '上海市浦东新区世纪大道100号', NOW());

-- 初始化邀请码数据
INSERT INTO sharecode (code, expires_at, status) VALUES 
('SHARE2024001', DATE_ADD(NOW(), INTERVAL 30 DAY), TRUE),
('SHARE2024002', DATE_ADD(NOW(), INTERVAL 30 DAY), TRUE),
('SHARE2024003', DATE_ADD(NOW(), INTERVAL 30 DAY), TRUE);

-- ============================================================================
-- ORDER SERVICE 数据库
-- ============================================================================
CREATE DATABASE IF NOT EXISTS bookstore_order CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bookstore_order;
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建订单表
CREATE TABLE IF NOT EXISTS `order` (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
  customer_id BIGINT NOT NULL COMMENT '客户ID',
  order_date DATETIME COMMENT '下单时间',
  total_amount DECIMAL(12, 2) COMMENT '订单总金额',
  status INT DEFAULT 0 COMMENT '订单状态 0=待支付 1=已支付 2=已发货 3=已收货 4=已取消',
  remarks TEXT COMMENT '备注信息',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_customer (customer_id),
  INDEX idx_order_date (order_date),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 创建订单详情表
CREATE TABLE IF NOT EXISTS order_detail (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '详情ID',
  order_id BIGINT NOT NULL COMMENT '订单ID',
  book_id BIGINT NOT NULL COMMENT '图书ID',
  quantity INT NOT NULL COMMENT '购买数量',
  unit_price DECIMAL(10, 2) NOT NULL COMMENT '成交单价',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_order (order_id),
  INDEX idx_book (book_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单详情表';

-- 创建购物车表
CREATE TABLE IF NOT EXISTS shopping_cart (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
  customer_id BIGINT NOT NULL COMMENT '客户ID',
  book_id BIGINT NOT NULL COMMENT '图书ID',
  quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
  last_sync_time DATETIME COMMENT '最后同步时间（用于调试）',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_customer_book (customer_id, book_id),
  INDEX idx_customer (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- 初始化订单数据
INSERT INTO `order` (customer_id, order_date, total_amount, status, remarks) VALUES 
(1, NOW(), 12498.00, 1, '已支付，准备发货'),
(1, DATE_SUB(NOW(), INTERVAL 3 DAY), 9999.00, 3, '已收货'),
(2, DATE_SUB(NOW(), INTERVAL 7 DAY), 22497.00, 3, '已收货，五星好评');

-- 初始化订单详情数据
INSERT INTO order_detail (order_id, book_id, quantity, unit_price) VALUES 
(1, 1, 2, 24.99),
(1, 2, 1, 99.99),
(2, 2, 1, 99.99),
(3, 1, 2, 24.99),
(3, 3, 2, 34.99),
(3, 5, 1, 89.99);

-- 创建物流表
CREATE TABLE IF NOT EXISTS shipment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '物流ID',
  order_id BIGINT NOT NULL UNIQUE COMMENT '订单ID',
  shipping_address VARCHAR(255) COMMENT '收货地址',
  ship_date DATETIME COMMENT '发货时间',
  estimated_delivery DATE COMMENT '预计送达日期',
  actual_delivery DATE COMMENT '实际送达日期',
  status INT DEFAULT 0 COMMENT '物流状态 0=待发货 1=运输中 2=已送达 3=异常',
  tracking_number VARCHAR(100) COMMENT '物流单号',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_order (order_id),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物流信息表';

-- ============================================================================
-- SECKILL SERVICE 秒杀表（独立分库：bookstore_seckill）
-- ============================================================================

CREATE DATABASE IF NOT EXISTS bookstore_seckill CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bookstore_seckill;
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

CREATE TABLE IF NOT EXISTS seckill_activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    book_id BIGINT NOT NULL,
    seckill_price DECIMAL(10, 2) NOT NULL,
    total_stock INT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status TINYINT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    INDEX idx_book_id (book_id),
    INDEX idx_status_time (status, start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS seckill_order_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id VARCHAR(64) NOT NULL,
    activity_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    status TINYINT NOT NULL DEFAULT 0,
    order_id BIGINT NULL,
    fail_reason VARCHAR(255) NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    UNIQUE KEY uk_request_id (request_id),
    UNIQUE KEY uk_activity_customer (activity_id, customer_id),
    INDEX idx_customer_id (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- SEATA 分布式事务 Undo Log 表
-- ============================================================================
-- 在 bookstore_order 数据库中创建
USE bookstore_order;

CREATE TABLE IF NOT EXISTS undo_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'PK',
    branch_id BIGINT NOT NULL COMMENT 'branch transaction id',
    xid VARCHAR(128) NOT NULL COMMENT 'global transaction id',
    context VARCHAR(8000) COMMENT 'undo_log context,such as insert undo_log before branch transaction exec sql',
    rollback_info LONGBLOB NOT NULL COMMENT 'rollback info',
    log_status INT NOT NULL COMMENT '0:normal status,1:defense status',
    log_created DATETIME(6) NOT NULL COMMENT 'create utc time',
    log_modified DATETIME(6) NOT NULL COMMENT 'modify utc time',
    UNIQUE KEY ux_undo_log (xid, branch_id)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT ='AT transaction mode undo table';

-- 在 bookstore_product 数据库中创建
USE bookstore_product;

CREATE TABLE IF NOT EXISTS undo_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'PK',
    branch_id BIGINT NOT NULL COMMENT 'branch transaction id',
    xid VARCHAR(128) NOT NULL COMMENT 'global transaction id',
    context VARCHAR(8000) COMMENT 'undo_log context,such as insert undo_log before branch transaction exec sql',
    rollback_info LONGBLOB NOT NULL COMMENT 'rollback info',
    log_status INT NOT NULL COMMENT '0:normal status,1:defense status',
    log_created DATETIME(6) NOT NULL COMMENT 'create utc time',
    log_modified DATETIME(6) NOT NULL COMMENT 'modify utc time',
    UNIQUE KEY ux_undo_log (xid, branch_id)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT ='AT transaction mode undo table';
