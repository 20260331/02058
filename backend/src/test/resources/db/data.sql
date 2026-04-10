-- 测试环境初始化数据

-- 初始化角色数据
INSERT INTO sys_role (id, role_name, role_code, description) VALUES
(1, '系统管理员', 'ADMIN', '系统最高权限管理员'),
(2, '学生', 'STUDENT', '在校学生'),
(3, '教职工', 'TEACHER', '学校教职工'),
(4, '维修人员', 'REPAIR', '后勤维修人员'),
(5, '宿舍管理员', 'DORM_ADMIN', '宿舍管理人员'),
(6, '资产管理员', 'ASSET_ADMIN', '资产管理人员');

-- 初始化报修类型
INSERT INTO repair_type (id, type_name, description, sort_order) VALUES
(1, '水电维修', '水管、电路等问题', 1),
(2, '门窗维修', '门锁、窗户等问题', 2),
(3, '家具维修', '桌椅、床铺等问题', 3),
(4, '网络故障', '网络连接问题', 4),
(5, '空调维修', '空调设备问题', 5),
(6, '其他', '其他维修问题', 99);

-- 初始化宿舍楼
INSERT INTO dorm_building (id, building_name, building_code, floor_count, description) VALUES
(1, '1号楼', 'A01', 6, '男生宿舍'),
(2, '2号楼', 'A02', 6, '男生宿舍'),
(3, '3号楼', 'B01', 6, '女生宿舍'),
(4, '4号楼', 'B02', 6, '女生宿舍');

-- 初始化资产分类
INSERT INTO asset_category (id, category_name, description, sort_order) VALUES
(1, '电子设备', '电脑、投影仪等', 1),
(2, '办公家具', '桌椅、柜子等', 2),
(3, '教学设备', '实验器材等', 3),
(4, '体育器材', '运动设备等', 4),
(5, '其他', '其他资产', 99);

-- 初始化管理员账号 (密码: admin123)
-- BCrypt hash for 'admin123'
INSERT INTO sys_user (id, username, password, real_name, phone, role_id, status) VALUES
(1, 'admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '系统管理员', '13800000000', 1, 1);

-- 初始化测试账号 (密码: 123456)
-- BCrypt hash for '123456'
INSERT INTO sys_user (id, username, password, real_name, phone, student_no, role_id, status) VALUES
(2, 'student', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ0fEnxRbPYAFK7jy', '张三', '13800000001', '2024001', 2, 1),
(3, 'teacher', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ0fEnxRbPYAFK7jy', '李老师', '13800000002', 'T2024001', 3, 1),
(4, 'repair', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ0fEnxRbPYAFK7jy', '王维修', '13800000003', 'R001', 4, 1),
(5, 'dorm', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ0fEnxRbPYAFK7jy', '赵宿管', '13800000004', 'D001', 5, 1),
(6, 'asset', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ0fEnxRbPYAFK7jy', '钱资产', '13800000005', 'AS001', 6, 1);

-- 初始化宿舍房间
INSERT INTO dorm_room (id, building_id, room_no, floor, capacity, current_count, status) VALUES
(1, 1, '101', 1, 4, 2, 1),
(2, 1, '102', 1, 4, 4, 1),
(3, 1, '201', 2, 4, 3, 1),
(4, 1, '202', 2, 4, 1, 1),
(5, 2, '101', 1, 4, 2, 1),
(6, 2, '102', 1, 4, 0, 1),
(7, 3, '101', 1, 4, 4, 1),
(8, 3, '102', 1, 4, 3, 1),
(9, 4, '101', 1, 4, 2, 1),
(10, 4, '102', 1, 4, 1, 1);

-- 更新学生宿舍信息
UPDATE sys_user SET dorm_room_id = 1 WHERE username = 'student';

-- 初始化资产数据
INSERT INTO asset (id, asset_code, asset_name, category_id, specification, location, status, purchase_price, purchase_date) VALUES
(1, 'E001', '联想笔记本电脑', 1, 'ThinkPad E14', '行政楼101', 1, 5999.00, '2024-01-15'),
(2, 'E002', '投影仪', 1, 'EPSON CB-X06', '教学楼301', 2, 3500.00, '2024-02-20'),
(3, 'F001', '办公桌', 2, '1.4m*0.7m', '行政楼102', 2, 800.00, '2023-09-01'),
(4, 'T001', '示波器', 3, 'DS1102E', '实验楼201', 1, 2800.00, '2023-06-15'),
(5, 'S001', '篮球', 4, '标准7号', '体育馆', 1, 150.00, '2024-03-01');

-- 初始化公告数据
INSERT INTO announcement (id, title, content, type, publisher_id, status, is_top, publish_time) VALUES
(1, '关于暑期宿舍维修的通知', '各位同学：暑期将对宿舍进行统一维修，请提前做好物品整理。', 1, 1, 1, 1, CURRENT_TIMESTAMP()),
(2, '后勤服务中心工作时间调整', '自即日起，后勤服务中心工作时间调整为：周一至周五 8:00-17:00。', 2, 1, 1, 0, CURRENT_TIMESTAMP());
