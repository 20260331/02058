-- 测试环境数据库初始化脚本

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id INT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(50) NOT NULL,
    role_code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(200) NOT NULL,
    real_name VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    student_no VARCHAR(50),
    role_id INT NOT NULL,
    dorm_room_id BIGINT,
    avatar VARCHAR(500),
    status TINYINT DEFAULT 1,
    deleted TINYINT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 报修类型表
CREATE TABLE IF NOT EXISTS repair_type (
    id INT PRIMARY KEY AUTO_INCREMENT,
    type_name VARCHAR(50) NOT NULL,
    description VARCHAR(200),
    sort_order INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 报修工单表
CREATE TABLE IF NOT EXISTS repair_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    repair_type_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    location VARCHAR(200),
    images VARCHAR(1000),
    status TINYINT DEFAULT 0,
    handler_id BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    assign_time TIMESTAMP,
    complete_time TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 报修评价表
CREATE TABLE IF NOT EXISTS repair_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    rating TINYINT NOT NULL,
    content TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 宿舍楼表
CREATE TABLE IF NOT EXISTS dorm_building (
    id INT PRIMARY KEY AUTO_INCREMENT,
    building_name VARCHAR(50) NOT NULL,
    building_code VARCHAR(20) NOT NULL UNIQUE,
    floor_count INT DEFAULT 1,
    description VARCHAR(200),
    status TINYINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 宿舍房间表
CREATE TABLE IF NOT EXISTS dorm_room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    building_id INT NOT NULL,
    room_no VARCHAR(20) NOT NULL,
    floor INT NOT NULL,
    capacity INT DEFAULT 4,
    current_count INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (building_id, room_no)
);

-- 宿舍申请表
CREATE TABLE IF NOT EXISTS dorm_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_no VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    type TINYINT NOT NULL,
    from_room_id BIGINT,
    to_room_id BIGINT,
    reason TEXT,
    status TINYINT DEFAULT 0,
    handler_id BIGINT,
    handle_remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    handle_time TIMESTAMP
);

-- 资产分类表
CREATE TABLE IF NOT EXISTS asset_category (
    id INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(50) NOT NULL,
    description VARCHAR(200),
    sort_order INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 资产表
CREATE TABLE IF NOT EXISTS asset (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    asset_code VARCHAR(50) NOT NULL UNIQUE,
    asset_name VARCHAR(100) NOT NULL,
    category_id INT NOT NULL,
    specification VARCHAR(200),
    location VARCHAR(200),
    status TINYINT DEFAULT 1,
    purchase_price DECIMAL(10,2),
    purchase_date DATE,
    deleted TINYINT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 资产借用表
CREATE TABLE IF NOT EXISTS asset_borrow (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    borrow_no VARCHAR(50) NOT NULL UNIQUE,
    asset_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    borrow_time TIMESTAMP NOT NULL,
    expected_return_time TIMESTAMP NOT NULL,
    actual_return_time TIMESTAMP,
    status TINYINT DEFAULT 0,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 资产维护表
CREATE TABLE IF NOT EXISTS asset_maintenance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    asset_id BIGINT NOT NULL,
    handler_id BIGINT NOT NULL,
    description TEXT,
    cost DECIMAL(10,2),
    maintenance_time TIMESTAMP NOT NULL,
    complete_time TIMESTAMP,
    status TINYINT DEFAULT 0,
    previous_status TINYINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 公告表
CREATE TABLE IF NOT EXISTS announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    type TINYINT DEFAULT 1,
    publisher_id BIGINT NOT NULL,
    status TINYINT DEFAULT 0,
    is_top TINYINT DEFAULT 0,
    publish_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
