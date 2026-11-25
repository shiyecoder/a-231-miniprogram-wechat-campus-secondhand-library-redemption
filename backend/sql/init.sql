-- ============================================================
-- 校园二手图书漂流兑换平台 数据库初始化脚本
-- ============================================================

CREATE DATABASE IF NOT EXISTS campus_book DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE campus_book;

-- ==================== 表结构 ====================

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  password VARCHAR(100) NOT NULL COMMENT '密码(SHA-256)',
  nickname VARCHAR(50) COMMENT '昵称',
  avatar VARCHAR(255) COMMENT '头像路径',
  phone VARCHAR(20) COMMENT '手机号',
  email VARCHAR(100) COMMENT '邮箱',
  gender TINYINT DEFAULT 0 COMMENT '性别 0未知 1男 2女',
  student_id VARCHAR(50) COMMENT '学号',
  college VARCHAR(100) COMMENT '学院',
  school VARCHAR(100) COMMENT '学校名称',
  credit_level INT DEFAULT 100 COMMENT '信用等级 0-100',
  points INT DEFAULT 0 COMMENT '积分余额',
  status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
  user_type TINYINT DEFAULT 1 COMMENT '用户类型 0管理端 1用户端',
  auth_status TINYINT DEFAULT 0 COMMENT '认证状态 0未认证 1待审核 2已通过 3未通过',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
  role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
  role_key VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识',
  description VARCHAR(200) COMMENT '描述',
  status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '角色表';

-- 菜单表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
  parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
  menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
  path VARCHAR(200) COMMENT '路由路径',
  component VARCHAR(200) COMMENT '组件路径',
  icon VARCHAR(100) COMMENT '图标',
  sort_order INT DEFAULT 0 COMMENT '排序',
  menu_type TINYINT DEFAULT 0 COMMENT '菜单类型 0目录 1菜单 2按钮',
  visible TINYINT DEFAULT 1 COMMENT '是否可见 0隐藏 1显示',
  status TINYINT DEFAULT 1 COMMENT '状态',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '菜单表';

-- 角色菜单关联表
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
  role_id BIGINT NOT NULL COMMENT '角色ID',
  menu_id BIGINT NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (role_id, menu_id)
) COMMENT '角色菜单关联表';

-- 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
  user_id BIGINT NOT NULL COMMENT '用户ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  PRIMARY KEY (user_id, role_id)
) COMMENT '用户角色关联表';

-- 校园认证表
DROP TABLE IF EXISTS campus_auth;
CREATE TABLE campus_auth (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  real_name VARCHAR(50) COMMENT '真实姓名',
  student_id VARCHAR(50) COMMENT '学号',
  college VARCHAR(100) COMMENT '学院',
  school VARCHAR(100) COMMENT '学校名称',
  card_image VARCHAR(255) COMMENT '证件照片',
  status TINYINT DEFAULT 0 COMMENT '状态 0待审核 1已通过 2未通过',
  reject_reason VARCHAR(500) COMMENT '拒绝原因',
  reviewer_id BIGINT COMMENT '审核人ID',
  review_time DATETIME COMMENT '审核时间',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '校园认证表';

-- 图书分类表
DROP TABLE IF EXISTS book_category;
CREATE TABLE book_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
  category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
  sort_order INT DEFAULT 0 COMMENT '排序',
  status TINYINT DEFAULT 1 COMMENT '状态',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '图书分类表';

-- 图书表
DROP TABLE IF EXISTS book;
CREATE TABLE book (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图书ID',
  title VARCHAR(200) NOT NULL COMMENT '书名',
  author VARCHAR(100) COMMENT '作者',
  isbn VARCHAR(20) COMMENT 'ISBN',
  description TEXT COMMENT '描述',
  condition_desc VARCHAR(200) COMMENT '品相描述',
  images VARCHAR(1000) COMMENT '图片(JSON数组)',
  category_id BIGINT COMMENT '分类ID',
  publisher_id BIGINT NOT NULL COMMENT '发布者ID',
  status TINYINT DEFAULT 0 COMMENT '状态 0待审核 1已上架 2已下架 3已兑换 4审核拒绝',
  can_pickup TINYINT DEFAULT 1 COMMENT '是否可线下自提',
  reject_reason VARCHAR(500) COMMENT '拒绝原因',
  reviewer_id BIGINT COMMENT '审核人ID',
  review_time DATETIME COMMENT '审核时间',
  points_value INT DEFAULT 10 COMMENT '兑换所需积分',
  exchange_count INT DEFAULT 0 COMMENT '被兑换次数',
  original_book_id BIGINT COMMENT '漂流续传：原始图书ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '图书表';

-- 兑换订单表
DROP TABLE IF EXISTS exchange_order;
CREATE TABLE exchange_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
  order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
  book_id BIGINT NOT NULL COMMENT '图书ID',
  requester_id BIGINT NOT NULL COMMENT '申请者ID',
  publisher_id BIGINT NOT NULL COMMENT '发布者ID',
  points_cost INT NOT NULL COMMENT '消耗积分',
  status TINYINT DEFAULT 0 COMMENT '状态 0申请中 1待自提 2已完成 3已取消 4已拒绝',
  cancel_reason VARCHAR(500) COMMENT '取消原因',
  reject_reason VARCHAR(500) COMMENT '拒绝原因',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  complete_time DATETIME COMMENT '完成时间'
) COMMENT '兑换订单表';

-- 订单操作日志表
DROP TABLE IF EXISTS order_log;
CREATE TABLE order_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  order_id BIGINT NOT NULL COMMENT '订单ID',
  operator_id BIGINT COMMENT '操作人ID',
  operator_name VARCHAR(50) COMMENT '操作人姓名',
  operation VARCHAR(50) COMMENT '操作',
  detail VARCHAR(500) COMMENT '详情',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '订单操作日志表';

-- 图书漂流轨迹表
DROP TABLE IF EXISTS book_trail;
CREATE TABLE book_trail (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  book_id BIGINT NOT NULL COMMENT '图书ID',
  from_user_id BIGINT COMMENT '来源用户ID',
  from_username VARCHAR(50) COMMENT '来源用户名',
  to_user_id BIGINT COMMENT '接收用户ID',
  to_username VARCHAR(50) COMMENT '接收用户名',
  order_id BIGINT COMMENT '订单ID',
  exchange_time DATETIME COMMENT '兑换时间',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '图书漂流轨迹表';

-- 积分记录表
DROP TABLE IF EXISTS points_record;
CREATE TABLE points_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  points INT NOT NULL COMMENT '积分变动(正获取负消耗)',
  type TINYINT COMMENT '类型 0捐赠获取 1兑换消耗 2活动获取 3认证奖励 4完善资料 5新手任务 6分享获取 7退回 8管理员调整',
  source VARCHAR(100) COMMENT '来源',
  description VARCHAR(500) COMMENT '描述',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '积分记录表';

-- 消息通知表
DROP TABLE IF EXISTS notification;
CREATE TABLE notification (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  title VARCHAR(200) COMMENT '标题',
  content VARCHAR(1000) COMMENT '内容',
  type TINYINT DEFAULT 0 COMMENT '类型 0系统 1审核 2订单 3积分',
  is_read TINYINT DEFAULT 0 COMMENT '是否已读 0未读 1已读',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '消息通知表';

-- 公告表
DROP TABLE IF EXISTS announcement;
CREATE TABLE announcement (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  title VARCHAR(200) NOT NULL COMMENT '标题',
  content TEXT COMMENT '内容',
  status TINYINT DEFAULT 1 COMMENT '状态 0下架 1发布',
  publisher_id BIGINT COMMENT '发布者ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '公告表';

-- 轮播图表
DROP TABLE IF EXISTS banner;
CREATE TABLE banner (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  title VARCHAR(200) COMMENT '标题',
  image_url VARCHAR(500) NOT NULL COMMENT '图片路径',
  link_url VARCHAR(500) COMMENT '链接地址',
  sort_order INT DEFAULT 0 COMMENT '排序',
  status TINYINT DEFAULT 1 COMMENT '状态',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '轮播图表';

-- 积分活动表
DROP TABLE IF EXISTS points_activity;
CREATE TABLE points_activity (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  title VARCHAR(200) NOT NULL COMMENT '活动名称',
  description TEXT COMMENT '活动描述',
  multiplier DECIMAL(3,1) DEFAULT 1.0 COMMENT '积分倍数',
  reward_points INT DEFAULT 0 COMMENT '参与活动奖励积分',
  start_time DATETIME COMMENT '开始时间',
  end_time DATETIME COMMENT '结束时间',
  status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '积分活动表';

-- 推荐图书表
DROP TABLE IF EXISTS recommend_book;
CREATE TABLE recommend_book (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  book_id BIGINT NOT NULL COMMENT '图书ID',
  sort_order INT DEFAULT 0 COMMENT '排序',
  is_top TINYINT DEFAULT 0 COMMENT '是否置顶',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '推荐图书表';

-- 系统日志表
DROP TABLE IF EXISTS system_log;
CREATE TABLE system_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  user_id BIGINT COMMENT '用户ID',
  username VARCHAR(50) COMMENT '用户名',
  operation VARCHAR(200) COMMENT '操作',
  method VARCHAR(200) COMMENT '方法',
  params TEXT COMMENT '参数',
  ip VARCHAR(50) COMMENT 'IP地址',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '系统日志表';

-- 帮助中心表
DROP TABLE IF EXISTS help_article;
CREATE TABLE help_article (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  title VARCHAR(200) NOT NULL COMMENT '标题',
  content TEXT COMMENT '内容',
  sort_order INT DEFAULT 0 COMMENT '排序',
  status TINYINT DEFAULT 1 COMMENT '状态',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '帮助中心表';

-- ==================== 测试数据 ====================

-- 密码统一为 123456，SHA-256: 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92

-- 用户数据
INSERT INTO sys_user (id, username, password, nickname, phone, email, gender, student_id, college, credit_level, points, status, user_type, auth_status, create_time) VALUES
(1,  'admin',     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '系统管理员', '13800000001', 'admin@campus.com',    1, NULL,         NULL,           100, 0,   1, 0, 0, '2026-01-05 09:00:00'),
(2,  'reviewer1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '审核员张三', '13800000002', 'reviewer1@campus.com',1, NULL,         NULL,           100, 0,   1, 0, 0, '2026-01-08 10:30:00'),
(3,  'reviewer2', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '审核员李四', '13800000003', 'reviewer2@campus.com',2, NULL,         NULL,           100, 0,   1, 0, 0, '2026-01-10 14:20:00'),
(4,  'operator1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '运营王五',   '13800000004', 'operator1@campus.com',1, NULL,         NULL,           100, 0,   1, 0, 0, '2026-01-12 08:45:00'),
(5,  'zhangming', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '张明',       '13900000001', 'zhangming@stu.edu',   1, '2022001001', '计算机学院',   95,  180, 1, 1, 2, '2026-01-15 11:20:00'),
(6,  'lihua',     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '李华',       '13900000002', 'lihua@stu.edu',       1, '2022001002', '文学院',       90,  250, 1, 1, 2, '2026-01-18 16:40:00'),
(7,  'wangxiao',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '王晓',       '13900000003', 'wangxiao@stu.edu',    2, '2022002001', '数学学院',     100, 120, 1, 1, 2, '2026-01-20 09:15:00'),
(8,  'zhaolei',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '赵磊',       '13900000004', 'zhaolei@stu.edu',     1, '2023001001', '物理学院',     100, 50,  1, 1, 1, '2026-02-01 13:00:00'),
(9,  'sunmei',    '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '孙美',       '13900000005', 'sunmei@stu.edu',      2, '2022003001', '经济管理学院', 85,  300, 1, 1, 2, '2026-02-05 10:30:00'),
(10, 'qianfeng',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '钱峰',       '13900000006', 'qianfeng@stu.edu',    1, '2023002001', '机械学院',     100, 30,  1, 1, 0, '2026-02-10 15:20:00'),
(11, 'zhoujie',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '周杰',       '13900000007', 'zhoujie@stu.edu',     1, '2022004001', '电子工程学院', 92,  200, 1, 1, 2, '2026-02-15 08:50:00'),
(12, 'wuqing',    '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '吴青',       '13900000008', 'wuqing@stu.edu',      2, '2022005001', '外语学院',     88,  160, 1, 1, 2, '2026-02-20 11:10:00'),
(13, 'zhengyang', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '郑阳',       '13900000009', 'zhengyang@stu.edu',   1, '2023003001', '艺术学院',     100, 20,  1, 1, 3, '2026-02-25 14:30:00'),
(14, 'hanjing',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '韩静',       '13900000010', 'hanjing@stu.edu',     2, '2022006001', '化学学院',     96,  280, 1, 1, 2, '2026-03-01 09:40:00'),
(15, 'linbo',     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '林波',       '13900000011', 'linbo@stu.edu',       1, '2022007001', '历史学院',     93,  140, 1, 1, 2, '2026-03-05 16:00:00');

-- 角色数据
INSERT INTO sys_role (id, role_name, role_key, description, status, create_time) VALUES
(1, '超级管理员', 'admin',    '拥有系统所有权限',     1, '2026-01-05 09:00:00'),
(2, '审核员',     'reviewer', '负责图书和认证审核',   1, '2026-01-05 09:00:00'),
(3, '运营人员',   'operator', '负责运营和内容管理',   1, '2026-01-05 09:00:00'),
(4, '普通用户',   'user',     '普通注册用户',         1, '2026-01-05 09:00:00');

-- 菜单数据
INSERT INTO sys_menu (id, parent_id, menu_name, path, component, icon, sort_order, menu_type, visible, status, create_time) VALUES
(1,  0,  '首页',         '/dashboard',              'dashboard/index',         'Odometer',        1,  1, 1, 1, '2026-01-05 09:00:00'),
(2,  0,  '用户管理',     '/user',                   '',                        'User',            2,  0, 1, 1, '2026-01-05 09:00:00'),
(3,  2,  '用户列表',     '/user/list',              'user/index',              'List',            1,  1, 1, 1, '2026-01-05 09:00:00'),
(4,  2,  '校园认证审核', '/user/campus-auth',       'user/campusAuth',         'CircleCheck',     2,  1, 1, 1, '2026-01-05 09:00:00'),
(5,  0,  '图书管理',     '/book',                   '',                        'Reading',         3,  0, 1, 1, '2026-01-05 09:00:00'),
(6,  5,  '图书列表',     '/book/list',              'book/index',              'Notebook',        1,  1, 1, 1, '2026-01-05 09:00:00'),
(7,  5,  '图书审核',     '/book/audit',             'book/audit',              'Select',          2,  1, 1, 1, '2026-01-05 09:00:00'),
(8,  5,  '图书分类',     '/book/category',          'book/category',           'Collection',      3,  1, 1, 1, '2026-01-05 09:00:00'),
(9,  5,  '推荐图书',     '/book/recommend',         'book/recommend',          'StarFilled',      4,  1, 1, 1, '2026-01-05 09:00:00'),
(10, 0,  '订单管理',     '/order',                  '',                        'Document',        4,  0, 1, 1, '2026-01-05 09:00:00'),
(11, 10, '订单列表',     '/order/list',             'order/index',             'List',            1,  1, 1, 1, '2026-01-05 09:00:00'),
(12, 0,  '积分管理',     '/points',                 '',                        'Coin',            5,  0, 1, 1, '2026-01-05 09:00:00'),
(13, 12, '积分记录',     '/points/records',         'points/records',          'Tickets',         1,  1, 1, 1, '2026-01-05 09:00:00'),
(14, 12, '积分活动',     '/points/activity',        'points/activity',         'Trophy',          2,  1, 1, 1, '2026-01-05 09:00:00'),
(15, 0,  '运营管理',     '/operation',              '',                        'Promotion',       6,  0, 1, 1, '2026-01-05 09:00:00'),
(16, 15, '公告管理',     '/operation/announcement', 'operation/announcement',  'Bell',            1,  1, 1, 1, '2026-01-05 09:00:00'),
(17, 15, '轮播图管理',   '/operation/banner',       'operation/banner',        'PictureFilled',   2,  1, 1, 1, '2026-01-05 09:00:00'),
(18, 15, '帮助中心',     '/operation/help',         'operation/help',          'QuestionFilled',  3,  1, 1, 1, '2026-01-05 09:00:00'),
(19, 0,  '消息管理',     '/notification',           '',                        'ChatDotSquare',   7,  0, 1, 1, '2026-01-05 09:00:00'),
(20, 19, '消息列表',     '/notification/list',      'notification/index',      'List',            1,  1, 1, 1, '2026-01-05 09:00:00'),
(21, 0,  '系统管理',     '/system',                 '',                        'Setting',         8,  0, 1, 1, '2026-01-05 09:00:00'),
(22, 21, '菜单管理',     '/system/menu',            'system/menu',             'Menu',            1,  1, 0, 1, '2026-01-05 09:00:00'),
(23, 21, '角色管理',     '/system/role',            'system/role',             'UserFilled',      2,  1, 1, 1, '2026-01-05 09:00:00'),
(24, 21, '系统日志',     '/system/log',             'system/log',              'Memo',            3,  1, 1, 1, '2026-01-05 09:00:00');

-- 角色菜单关联（超级管理员拥有所有菜单）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),(1,19),(1,20),(1,21),(1,22),(1,23),(1,24),
-- 审核员
(2,1),(2,2),(2,3),(2,4),(2,5),(2,6),(2,7),(2,8),(2,10),(2,11),(2,19),(2,20),
-- 运营人员
(3,1),(3,5),(3,6),(3,8),(3,9),(3,12),(3,13),(3,14),(3,15),(3,16),(3,17),(3,18),(3,19),(3,20);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), -- admin -> 超级管理员
(2, 2), -- reviewer1 -> 审核员
(3, 2), -- reviewer2 -> 审核员
(4, 3), -- operator1 -> 运营人员
(5, 4), -- zhangming -> 普通用户
(6, 4), -- lihua -> 普通用户
(7, 4), -- wangxiao -> 普通用户
(8, 4), -- zhaolei -> 普通用户
(9, 4), -- sunmei -> 普通用户
(10, 4), -- qianfeng -> 普通用户
(11, 4), -- zhoujie -> 普通用户
(12, 4), -- wuqing -> 普通用户
(13, 4), -- zhengyang -> 普通用户
(14, 4), -- hanjing -> 普通用户
(15, 4); -- linbo -> 普通用户

-- 校园认证数据
INSERT INTO campus_auth (id, user_id, real_name, student_id, college, card_image, status, reject_reason, reviewer_id, review_time, create_time) VALUES
(1,  5,  '张明', '2022001001', '计算机学院',   '/uploads/auth/zhangming.jpg', 1, NULL,               2, '2026-01-16 10:00:00', '2026-01-15 14:00:00'),
(2,  6,  '李华', '2022001002', '文学院',       '/uploads/auth/lihua.jpg',     1, NULL,               2, '2026-01-19 09:30:00', '2026-01-18 17:00:00'),
(3,  7,  '王晓', '2022002001', '数学学院',     '/uploads/auth/wangxiao.jpg',  1, NULL,               3, '2026-01-21 11:00:00', '2026-01-20 10:00:00'),
(4,  8,  '赵磊', '2023001001', '物理学院',     '/uploads/auth/zhaolei.jpg',   0, NULL,               NULL, NULL,              '2026-02-01 14:00:00'),
(5,  9,  '孙美', '2022003001', '经济管理学院', '/uploads/auth/sunmei.jpg',    1, NULL,               2, '2026-02-06 09:00:00', '2026-02-05 11:00:00'),
(6,  11, '周杰', '2022004001', '电子工程学院', '/uploads/auth/zhoujie.jpg',   1, NULL,               3, '2026-02-16 14:00:00', '2026-02-15 09:30:00'),
(7,  12, '吴青', '2022005001', '外语学院',     '/uploads/auth/wuqing.jpg',    1, NULL,               2, '2026-02-21 10:00:00', '2026-02-20 12:00:00'),
(8,  13, '郑阳', '2023003001', '艺术学院',     '/uploads/auth/zhengyang.jpg', 2, '证件照片不清晰',   3, '2026-02-26 15:00:00', '2026-02-25 15:00:00'),
(9,  14, '韩静', '2022006001', '化学学院',     '/uploads/auth/hanjing.jpg',   1, NULL,               2, '2026-03-02 09:00:00', '2026-03-01 10:00:00'),
(10, 15, '林波', '2022007001', '历史学院',     '/uploads/auth/linbo.jpg',     1, NULL,               3, '2026-03-06 11:00:00', '2026-03-05 16:30:00');

-- 图书分类数据
INSERT INTO book_category (id, category_name, sort_order, status, create_time) VALUES
(1, '文学小说',   1, 1, '2026-01-05 09:00:00'),
(2, '科技工程',   2, 1, '2026-01-05 09:00:00'),
(3, '教材教辅',   3, 1, '2026-01-05 09:00:00'),
(4, '历史哲学',   4, 1, '2026-01-05 09:00:00'),
(5, '经济管理',   5, 1, '2026-01-05 09:00:00'),
(6, '艺术设计',   6, 1, '2026-01-06 09:00:00'),
(7, '外语学习',   7, 1, '2026-01-06 09:00:00'),
(8, '计算机科学', 8, 1, '2026-01-06 09:00:00');

-- 图书数据
INSERT INTO book (id, title, author, isbn, description, condition_desc, images, category_id, publisher_id, status, can_pickup, reject_reason, reviewer_id, review_time, points_value, exchange_count, create_time) VALUES
(1,  '平凡的世界',           '路遥',             '9787530216781', '茅盾文学奖获奖作品，描绘了中国70年代中期到80年代中期的社会生活', '九成新，无涂写',   '[]', 1, 5,  1, 1, NULL,             2, '2026-01-20 10:00:00', 15, 1, '2026-01-19 14:30:00'),
(2,  '活着',                 '余华',             '9787506365437', '讲述一个人一生的故事，经历内战、三反五反、大跃进、文化大革命等社会变革', '八成新，有少量折痕', '[]', 1, 6,  1, 1, NULL,             2, '2026-01-22 11:00:00', 12, 0, '2026-01-21 16:00:00'),
(3,  '高等数学(第七版)上册',  '同济大学数学系',   '9787040396638', '高等数学经典教材，适合理工科本科生使用', '七成新，有笔记标注', '[]', 3, 5,  1, 1, NULL,             3, '2026-01-25 09:00:00', 8,  1, '2026-01-24 10:20:00'),
(4,  '数据结构与算法分析',   'Mark Allen Weiss', '9787111528395', 'C语言版，经典数据结构教材', '九成新，无损坏',     '[]', 8, 11, 1, 1, NULL,             2, '2026-02-18 14:00:00', 10, 0, '2026-02-17 09:30:00'),
(5,  '线性代数',             '同济大学数学系',   '9787040396621', '同济版线性代数教材，考研必备', '八成新',             '[]', 3, 7,  1, 1, NULL,             3, '2026-01-28 10:00:00', 8,  0, '2026-01-27 15:40:00'),
(6,  '大学物理',             '马文蔚',           '9787040397420', '大学物理实验教程', '七成新',             '[]', 3, 7,  2, 1, NULL,             2, '2026-02-02 09:00:00', 8,  0, '2026-02-01 16:00:00'),
(7,  '百年孤独',             '加西亚·马尔克斯',  '9787544253994', '魔幻现实主义文学代表作', '全新未拆封',         '[]', 1, 9,  1, 1, NULL,             3, '2026-02-08 11:00:00', 18, 0, '2026-02-07 13:20:00'),
(8,  '人类简史',             '尤瓦尔·赫拉利',   '9787508647357', '从认知革命到人工智能，跨越250万年的人类历史', '九成新',             '[]', 4, 9,  1, 1, NULL,             2, '2026-02-10 09:30:00', 15, 0, '2026-02-09 11:00:00'),
(9,  '经济学原理(微观经济学)', '曼昆',           '9787301256510', '哈佛大学经典经济学入门教材', '八成新，有少量笔记', '[]', 5, 12, 1, 1, NULL,             3, '2026-02-22 14:00:00', 10, 0, '2026-02-21 15:30:00'),
(10, '设计心理学',           '唐纳德·诺曼',     '9787508648330', '关于设计的经典之作，阐述以人为本的设计哲学', '九成新',             '[]', 6, 14, 1, 1, NULL,             2, '2026-03-03 10:00:00', 12, 0, '2026-03-02 14:00:00'),
(11, 'Java核心技术 卷I',     'Cay S. Horstmann','9787111547426', 'Java编程经典教材，涵盖Java SE核心功能', '八成新',             '[]', 8, 11, 1, 1, NULL,             3, '2026-02-19 09:00:00', 15, 0, '2026-02-18 10:45:00'),
(12, 'Python编程从入门到实践','Eric Matthes',    '9787115428028', 'Python入门经典教材，适合零基础学习', '七成新，有折痕',     '[]', 8, 7,  3, 1, NULL,             2, '2026-01-30 11:00:00', 10, 1, '2026-01-29 08:30:00'),
(13, '英语语法大全',         '张道真',           '9787560013466', '全面系统的英语语法参考书', '八成新',             '[]', 7, 12, 1, 1, NULL,             3, '2026-02-23 10:00:00', 8,  0, '2026-02-22 16:10:00'),
(14, '三体',                 '刘慈欣',           '9787536692930', '雨果奖获奖科幻小说', '全新',               '[]', 1, 6,  1, 1, NULL,             2, '2026-01-23 14:00:00', 20, 0, '2026-01-22 17:30:00'),
(15, '红楼梦',               '曹雪芹',           '9787020002207', '中国古典四大名著之一', '八成新，精装版',     '[]', 1, 9,  3, 1, NULL,             3, '2026-02-09 09:00:00', 15, 1, '2026-02-08 14:00:00'),
(16, '概率论与数理统计',     '浙江大学',         '9787040238969', '经典概率统计教材', '七成新',             '[]', 3, 15, 1, 1, NULL,             2, '2026-03-08 10:00:00', 8,  0, '2026-03-07 15:20:00'),
(17, '运筹学',               '教材编委会',       '9787302198703', '运筹学基础教材', '八成新',             '[]', 5, 12, 3, 1, NULL,             3, '2026-02-24 11:00:00', 10, 1, '2026-02-23 09:00:00'),
(18, '电路分析基础',         '李瀚荪',           '9787040196719', '电路分析入门教材', '七成新，有笔记',     '[]', 2, 14, 3, 1, NULL,             2, '2026-03-04 09:00:00', 8,  1, '2026-03-03 16:00:00'),
(19, '材料力学',             '刘鸿文',           '9787040206425', '材料力学经典教材', '六成新',             '[]', 2, 11, 4, 1, '图片模糊不清',   3, '2026-02-20 10:00:00', 8,  0, '2026-02-19 14:30:00'),
(20, '新概念英语第二册',     '亚历山大',         '9787560013459', '经典英语教材', '九成新，光盘齐全', '[]', 7, 15, 1, 1, NULL,             2, '2026-03-09 11:00:00', 10, 0, '2026-03-08 13:00:00'),
(21, '社会学概论',           '郑杭生',           '9787300108186', '社会学入门教材', '八成新',             '[]', 4, 6,  0, 1, NULL, NULL, NULL, 10, 0, '2026-03-20 09:30:00'),
(22, '操作系统概念',         'Silberschatz',     '9787111609537', '经典操作系统教材', '九成新',             '[]', 8, 5,  0, 1, NULL, NULL, NULL, 12, 0, '2026-03-22 14:00:00'),
(23, '数字电子技术基础',     '阎石',             '9787040444933', '数字电路经典教材', '八成新',             '[]', 2, 11, 0, 1, NULL, NULL, NULL, 8,  0, '2026-03-25 10:20:00'),
(24, '西方哲学史',           '罗素',             '9787100004930', '哲学经典著作', '九成新',             '[]', 4, 15, 1, 1, NULL,             3, '2026-03-10 11:00:00', 15, 0, '2026-03-09 16:00:00'),
(25, '管理学原理',           '罗宾斯',           '9787300236544', '管理学经典教材', '八成新',             '[]', 5, 9,  1, 1, NULL,             2, '2026-02-12 09:00:00', 10, 0, '2026-02-11 11:30:00');

-- 兑换订单数据
INSERT INTO exchange_order (id, order_no, book_id, requester_id, publisher_id, points_cost, status, cancel_reason, reject_reason, create_time, update_time, complete_time) VALUES
(1,  'ORD20260201001', 1,  6,  5,  15, 2, NULL, NULL,               '2026-02-01 10:00:00', '2026-02-03 16:00:00', '2026-02-03 16:00:00'),
(2,  'ORD20260205001', 3,  7,  5,  8,  1, NULL, NULL,               '2026-02-05 14:30:00', '2026-02-06 09:00:00', NULL),
(3,  'ORD20260210001', 12, 9,  7,  10, 2, NULL, NULL,               '2026-02-10 11:00:00', '2026-02-12 15:00:00', '2026-02-12 15:00:00'),
(4,  'ORD20260215001', 15, 12, 9,  15, 2, NULL, NULL,               '2026-02-15 09:20:00', '2026-02-17 14:00:00', '2026-02-17 14:00:00'),
(5,  'ORD20260220001', 17, 6,  12, 10, 2, NULL, NULL,               '2026-02-20 16:00:00', '2026-02-22 11:00:00', '2026-02-22 11:00:00'),
(6,  'ORD20260225001', 18, 5,  14, 8,  2, NULL, NULL,               '2026-02-25 10:30:00', '2026-02-27 14:00:00', '2026-02-27 14:00:00'),
(7,  'ORD20260301001', 2,  11, 6,  12, 0, NULL, NULL,               '2026-03-01 09:00:00', '2026-03-01 09:00:00', NULL),
(8,  'ORD20260305001', 4,  14, 11, 10, 4, NULL, '本人也需要使用',   '2026-03-05 14:00:00', '2026-03-06 10:00:00', NULL),
(9,  'ORD20260310001', 7,  15, 9,  18, 0, NULL, NULL,               '2026-03-10 11:30:00', '2026-03-10 11:30:00', NULL),
(10, 'ORD20260312001', 8,  11, 9,  15, 1, NULL, NULL,               '2026-03-12 16:00:00', '2026-03-13 09:30:00', NULL),
(11, 'ORD20260315001', 14, 7,  6,  20, 3, '不再需要', NULL,         '2026-03-15 10:00:00', '2026-03-16 08:00:00', NULL),
(12, 'ORD20260318001', 9,  5,  12, 10, 1, NULL, NULL,               '2026-03-18 13:00:00', '2026-03-19 10:00:00', NULL),
(13, 'ORD20260320001', 10, 6,  14, 12, 0, NULL, NULL,               '2026-03-20 09:00:00', '2026-03-20 09:00:00', NULL),
(14, 'ORD20260325001', 11, 9,  11, 15, 0, NULL, NULL,               '2026-03-25 15:00:00', '2026-03-25 15:00:00', NULL),
(15, 'ORD20260328001', 24, 12, 15, 15, 1, NULL, NULL,               '2026-03-28 11:00:00', '2026-03-29 09:00:00', NULL);

-- 订单操作日志
INSERT INTO order_log (order_id, operator_id, operator_name, operation, detail, create_time) VALUES
(1, 6,  '李华', '提交申请', '李华申请兑换《平凡的世界》',       '2026-02-01 10:00:00'),
(1, 5,  '张明', '同意申请', '发布者同意兑换申请',               '2026-02-02 09:00:00'),
(1, 6,  '李华', '确认完成', '兑换完成，线下自提成功',           '2026-02-03 16:00:00'),
(2, 7,  '王晓', '提交申请', '王晓申请兑换《高等数学》',         '2026-02-05 14:30:00'),
(2, 5,  '张明', '同意申请', '发布者同意兑换申请',               '2026-02-06 09:00:00'),
(3, 9,  '孙美', '提交申请', '孙美申请兑换《Python编程》',       '2026-02-10 11:00:00'),
(3, 7,  '王晓', '同意申请', '发布者同意兑换申请',               '2026-02-11 10:00:00'),
(3, 9,  '孙美', '确认完成', '兑换完成',                         '2026-02-12 15:00:00'),
(4, 12, '吴青', '提交申请', '吴青申请兑换《红楼梦》',           '2026-02-15 09:20:00'),
(4, 9,  '孙美', '同意申请', '发布者同意兑换申请',               '2026-02-16 11:00:00'),
(4, 12, '吴青', '确认完成', '兑换完成',                         '2026-02-17 14:00:00'),
(5, 6,  '李华', '提交申请', '李华申请兑换《运筹学》',           '2026-02-20 16:00:00'),
(5, 12, '吴青', '同意申请', '发布者同意兑换申请',               '2026-02-21 09:00:00'),
(5, 6,  '李华', '确认完成', '兑换完成',                         '2026-02-22 11:00:00'),
(6, 5,  '张明', '提交申请', '张明申请兑换《电路分析基础》',     '2026-02-25 10:30:00'),
(6, 14, '韩静', '同意申请', '发布者同意兑换申请',               '2026-02-26 14:00:00'),
(6, 5,  '张明', '确认完成', '兑换完成',                         '2026-02-27 14:00:00'),
(7, 11, '周杰', '提交申请', '周杰申请兑换《活着》',             '2026-03-01 09:00:00'),
(8, 14, '韩静', '提交申请', '韩静申请兑换《数据结构》',         '2026-03-05 14:00:00'),
(8, 11, '周杰', '拒绝申请', '拒绝原因：本人也需要使用',         '2026-03-06 10:00:00'),
(11,7,  '王晓', '提交申请', '王晓申请兑换《三体》',             '2026-03-15 10:00:00'),
(11,7,  '王晓', '取消订单', '取消原因：不再需要',               '2026-03-16 08:00:00');

-- 图书漂流轨迹
INSERT INTO book_trail (book_id, from_user_id, from_username, to_user_id, to_username, order_id, exchange_time, create_time) VALUES
(1,  5,  '张明', 6,  '李华', 1,  '2026-02-03 16:00:00', '2026-02-03 16:00:00'),
(12, 7,  '王晓', 9,  '孙美', 3,  '2026-02-12 15:00:00', '2026-02-12 15:00:00'),
(15, 9,  '孙美', 12, '吴青', 4,  '2026-02-17 14:00:00', '2026-02-17 14:00:00'),
(17, 12, '吴青', 6,  '李华', 5,  '2026-02-22 11:00:00', '2026-02-22 11:00:00'),
(18, 14, '韩静', 5,  '张明', 6,  '2026-02-27 14:00:00', '2026-02-27 14:00:00');

-- 积分记录
INSERT INTO points_record (user_id, points, type, source, description, create_time) VALUES
-- 张明的积分记录
(5,  50,  5, '新手任务', '完成新手任务奖励',             '2026-01-15 11:30:00'),
(5,  20,  3, '校园认证', '完成校园认证奖励',             '2026-01-16 10:00:00'),
(5,  30,  0, '捐赠图书', '捐赠《平凡的世界》获得积分',   '2026-01-19 14:30:00'),
(5,  30,  0, '捐赠图书', '捐赠《高等数学》获得积分',     '2026-01-24 10:20:00'),
(5,  -8,  1, '兑换图书', '兑换《电路分析基础》消耗积分', '2026-02-25 10:30:00'),
(5,  50,  0, '捐赠图书', '捐赠《操作系统概念》获得积分', '2026-03-22 14:00:00'),
-- 李华的积分记录
(6,  50,  5, '新手任务', '完成新手任务奖励',             '2026-01-18 17:00:00'),
(6,  20,  3, '校园认证', '完成校园认证奖励',             '2026-01-19 09:30:00'),
(6,  30,  0, '捐赠图书', '捐赠《活着》获得积分',         '2026-01-21 16:00:00'),
(6,  40,  0, '捐赠图书', '捐赠《三体》获得积分',         '2026-01-22 17:30:00'),
(6,  -15, 1, '兑换图书', '兑换《平凡的世界》消耗积分',   '2026-02-01 10:00:00'),
(6,  -10, 1, '兑换图书', '兑换《运筹学》消耗积分',       '2026-02-20 16:00:00'),
(6,  30,  0, '捐赠图书', '捐赠《社会学概论》获得积分',   '2026-03-20 09:30:00'),
(6,  100, 2, '双倍积分', '双倍积分日活动奖励',           '2026-03-15 12:00:00'),
-- 王晓的积分记录
(7,  50,  5, '新手任务', '完成新手任务奖励',             '2026-01-20 10:00:00'),
(7,  20,  3, '校园认证', '完成校园认证奖励',             '2026-01-21 11:00:00'),
(7,  30,  0, '捐赠图书', '捐赠《线性代数》获得积分',     '2026-01-27 15:40:00'),
(7,  30,  0, '捐赠图书', '捐赠《大学物理》获得积分',     '2026-02-01 16:00:00'),
(7,  -8,  1, '兑换图书', '兑换《高等数学》消耗积分',     '2026-02-05 14:30:00'),
(7,  20,  7, '积分退回', '取消兑换《三体》积分退回',     '2026-03-16 08:00:00'),
-- 孙美的积分记录
(9,  50,  5, '新手任务', '完成新手任务奖励',             '2026-02-05 11:30:00'),
(9,  20,  3, '校园认证', '完成校园认证奖励',             '2026-02-06 09:00:00'),
(9,  40,  0, '捐赠图书', '捐赠《百年孤独》获得积分',     '2026-02-07 13:20:00'),
(9,  30,  0, '捐赠图书', '捐赠《人类简史》获得积分',     '2026-02-09 11:00:00'),
(9,  30,  0, '捐赠图书', '捐赠《红楼梦》获得积分',       '2026-02-08 14:00:00'),
(9,  40,  0, '捐赠图书', '捐赠《管理学原理》获得积分',   '2026-02-11 11:30:00'),
(9,  -10, 1, '兑换图书', '兑换《Python编程》消耗积分',   '2026-02-10 11:00:00'),
(9,  50,  2, '双倍积分', '双倍积分日活动奖励',           '2026-03-15 12:00:00'),
-- 周杰的积分记录
(11, 50,  5, '新手任务', '完成新手任务奖励',             '2026-02-15 09:00:00'),
(11, 20,  3, '校园认证', '完成校园认证奖励',             '2026-02-16 14:00:00'),
(11, 30,  0, '捐赠图书', '捐赠《数据结构》获得积分',     '2026-02-17 09:30:00'),
(11, 30,  0, '捐赠图书', '捐赠《Java核心技术》获得积分', '2026-02-18 10:45:00'),
(11, 30,  0, '捐赠图书', '捐赠《数字电子技术》获得积分', '2026-03-25 10:20:00'),
(11, -12, 1, '兑换图书', '兑换《活着》消耗积分',         '2026-03-01 09:00:00'),
-- 吴青的积分记录
(12, 50,  5, '新手任务', '完成新手任务奖励',             '2026-02-20 12:30:00'),
(12, 20,  3, '校园认证', '完成校园认证奖励',             '2026-02-21 10:00:00'),
(12, 30,  0, '捐赠图书', '捐赠图书获得积分',             '2026-02-22 16:10:00'),
(12, 30,  0, '捐赠图书', '捐赠《运筹学》获得积分',       '2026-02-23 09:00:00'),
(12, -15, 1, '兑换图书', '兑换《红楼梦》消耗积分',       '2026-02-15 09:20:00'),
(12, 10,  6, '分享平台', '分享平台至朋友圈获得积分',     '2026-03-01 10:00:00'),
-- 韩静的积分记录
(14, 50,  5, '新手任务', '完成新手任务奖励',             '2026-03-01 10:30:00'),
(14, 20,  3, '校园认证', '完成校园认证奖励',             '2026-03-02 09:00:00'),
(14, 30,  0, '捐赠图书', '捐赠《电路分析基础》获得积分', '2026-03-03 16:00:00'),
(14, 30,  0, '捐赠图书', '捐赠《设计心理学》获得积分',   '2026-03-02 14:00:00'),
(14, 100, 2, '读书打卡', '读书打卡连续7天奖励',          '2026-03-20 09:00:00'),
(14, 50,  4, '完善资料', '完善个人资料奖励',             '2026-03-05 10:00:00'),
-- 林波的积分记录
(15, 50,  5, '新手任务', '完成新手任务奖励',             '2026-03-05 16:30:00'),
(15, 20,  3, '校园认证', '完成校园认证奖励',             '2026-03-06 11:00:00'),
(15, 30,  0, '捐赠图书', '捐赠《概率论》获得积分',       '2026-03-07 15:20:00'),
(15, 30,  0, '捐赠图书', '捐赠《新概念英语》获得积分',   '2026-03-08 13:00:00'),
(15, 10,  6, '分享平台', '分享平台获得积分',             '2026-03-10 09:00:00');

-- 消息通知
INSERT INTO notification (user_id, title, content, type, is_read, create_time) VALUES
(5,  '认证通过', '您的校园认证已通过审核',                 1, 1, '2026-01-16 10:00:00'),
(6,  '认证通过', '您的校园认证已通过审核',                 1, 1, '2026-01-19 09:30:00'),
(5,  '图书审核通过', '您发布的《平凡的世界》已通过审核',   1, 1, '2026-01-20 10:00:00'),
(6,  '图书审核通过', '您发布的《活着》已通过审核',         1, 1, '2026-01-22 11:00:00'),
(5,  '收到兑换申请', '李华申请兑换您发布的《平凡的世界》', 2, 1, '2026-02-01 10:00:00'),
(6,  '兑换成功', '您已成功兑换《平凡的世界》',             2, 1, '2026-02-03 16:00:00'),
(5,  '积分变动', '捐赠图书获得30积分',                     3, 1, '2026-01-19 14:30:00'),
(7,  '认证通过', '您的校园认证已通过审核',                 1, 1, '2026-01-21 11:00:00'),
(8,  '认证待审核', '您的校园认证申请已提交，请等待审核',   1, 0, '2026-02-01 14:00:00'),
(9,  '认证通过', '您的校园认证已通过审核',                 1, 1, '2026-02-06 09:00:00'),
(13, '认证未通过', '您的校园认证未通过，原因：证件照片不清晰', 1, 0, '2026-02-26 15:00:00'),
(11, '图书审核拒绝', '您发布的《材料力学》审核未通过，原因：图片模糊不清', 1, 1, '2026-02-20 10:00:00'),
(14, '收到兑换申请', '韩静申请兑换您发布的图书',           2, 0, '2026-03-05 14:00:00'),
(14, '兑换被拒绝', '您的兑换申请被拒绝，积分已退回',       2, 0, '2026-03-06 10:00:00'),
(6,  '系统公告', '平台将于3月15日举行双倍积分活动',        0, 1, '2026-03-10 09:00:00'),
(7,  '系统公告', '平台将于3月15日举行双倍积分活动',        0, 0, '2026-03-10 09:00:00'),
(9,  '系统公告', '平台将于3月15日举行双倍积分活动',        0, 1, '2026-03-10 09:00:00'),
(11, '订单提醒', '您有一个待自提订单，请及时完成',         2, 0, '2026-03-08 09:00:00'),
(5,  '积分变动', '兑换图书消耗8积分',                      3, 1, '2026-02-25 10:30:00'),
(12, '兑换成功', '您已成功兑换《红楼梦》',                 2, 1, '2026-02-17 14:00:00');

-- 公告数据
INSERT INTO announcement (title, content, status, publisher_id, create_time) VALUES
('平台上线公告',         '校园二手图书漂流兑换平台正式上线，欢迎同学们注册使用！平台支持图书捐赠、积分兑换和线下自提功能。', 1, 1, '2026-01-05 09:00:00'),
('校园认证流程说明',     '为保障平台安全，请同学们完成校园认证后再使用图书发布和兑换功能。认证需上传校园一卡通或学生证照片。', 1, 1, '2026-01-10 10:00:00'),
('双倍积分活动来袭',     '3月15日-3月21日期间，所有捐赠图书获得的积分翻倍！快来参与吧！',                                   1, 4, '2026-03-10 09:00:00'),
('线下自提安全提醒',     '请同学们在进行线下自提时注意人身安全，建议在校园内公共区域完成交易。如遇问题请及时联系平台客服。', 1, 1, '2026-02-15 14:00:00'),
('春季读书打卡活动',     '参与春季读书打卡活动，连续7天打卡可获得100积分奖励！活动时间：3月15日至4月15日。',               1, 4, '2026-03-12 09:00:00');

-- 轮播图数据
INSERT INTO banner (title, image_url, link_url, sort_order, status, create_time) VALUES
('平台介绍',     'banner/banner1.jpg', '/pages/help/help',     1, 1, '2026-01-05 09:00:00'),
('双倍积分活动', 'banner/banner2.jpg', '/pages/points/points', 2, 1, '2026-03-10 09:00:00'),
('读书打卡活动', 'banner/banner3.jpg', '/pages/points/points', 3, 1, '2026-03-12 09:00:00'),
('新书上架',     'banner/banner4.jpg', '/pages/bookList/bookList', 4, 1, '2026-02-01 09:00:00');

-- 积分活动数据
INSERT INTO points_activity (title, description, multiplier, reward_points, start_time, end_time, status, create_time) VALUES
('双倍积分日',   '活动期间所有捐赠图书获得的积分翻倍',                2.0, 20, '2026-03-15 00:00:00', '2026-03-21 23:59:59', 1, '2026-03-10 09:00:00'),
('读书打卡奖励', '连续7天读书打卡，可获得100积分奖励',                1.0, 100, '2026-03-15 00:00:00', '2026-04-15 23:59:59', 1, '2026-03-12 09:00:00'),
('新用户福利',   '新注册用户完成认证后，首次捐赠图书积分额外增加50%', 1.5, 15, '2026-01-05 00:00:00', '2026-06-30 23:59:59', 1, '2026-01-05 09:00:00');

-- 推荐图书
INSERT INTO recommend_book (book_id, sort_order, is_top, create_time) VALUES
(14, 1, 1, '2026-01-23 14:00:00'),
(7,  2, 0, '2026-02-08 11:00:00'),
(1,  3, 0, '2026-01-20 10:00:00'),
(8,  4, 0, '2026-02-10 09:30:00'),
(10, 5, 0, '2026-03-03 10:00:00');

-- 系统日志
INSERT INTO system_log (user_id, username, operation, method, params, ip, create_time) VALUES
(1, 'admin',     '用户登录',     'AuthController.login',     '{"username":"admin"}',     '192.168.1.100', '2026-01-05 09:00:00'),
(2, 'reviewer1', '用户登录',     'AuthController.login',     '{"username":"reviewer1"}', '192.168.1.101', '2026-01-08 10:30:00'),
(2, 'reviewer1', '审核认证',     'CampusAuthController.review', '{"id":1,"status":1}',  '192.168.1.101', '2026-01-16 10:00:00'),
(2, 'reviewer1', '审核图书',     'BookController.review',    '{"id":1,"status":1}',      '192.168.1.101', '2026-01-20 10:00:00'),
(1, 'admin',     '创建角色',     'RoleController.add',       '{"roleName":"审核员"}',    '192.168.1.100', '2026-01-05 09:00:00'),
(1, 'admin',     '分配菜单',     'MenuController.assign',    '{"roleId":2}',             '192.168.1.100', '2026-01-05 09:30:00'),
(3, 'reviewer2', '用户登录',     'AuthController.login',     '{"username":"reviewer2"}', '192.168.1.102', '2026-01-10 14:20:00'),
(3, 'reviewer2', '审核认证',     'CampusAuthController.review', '{"id":3,"status":1}',  '192.168.1.102', '2026-01-21 11:00:00'),
(4, 'operator1', '用户登录',     'AuthController.login',     '{"username":"operator1"}', '192.168.1.103', '2026-01-12 08:45:00'),
(4, 'operator1', '发布公告',     'AnnouncementController.add', '{"title":"平台上线"}',   '192.168.1.103', '2026-01-05 09:00:00'),
(1, 'admin',     '用户登录',     'AuthController.login',     '{"username":"admin"}',     '192.168.1.100', '2026-02-01 09:00:00'),
(2, 'reviewer1', '审核图书',     'BookController.review',    '{"id":7,"status":1}',      '192.168.1.101', '2026-02-08 11:00:00'),
(3, 'reviewer2', '审核认证',     'CampusAuthController.review', '{"id":8,"status":2}',  '192.168.1.102', '2026-02-26 15:00:00'),
(1, 'admin',     '用户登录',     'AuthController.login',     '{"username":"admin"}',     '192.168.1.100', '2026-03-01 09:00:00'),
(4, 'operator1', '发布公告',     'AnnouncementController.add', '{"title":"双倍积分"}',   '192.168.1.103', '2026-03-10 09:00:00'),
(2, 'reviewer1', '审核图书',     'BookController.review',    '{"id":16,"status":1}',     '192.168.1.101', '2026-03-08 10:00:00'),
(1, 'admin',     '修改用户状态', 'UserController.update',    '{"userId":13}',            '192.168.1.100', '2026-03-01 10:00:00'),
(4, 'operator1', '配置轮播图',   'BannerController.add',     '{"title":"双倍积分活动"}', '192.168.1.103', '2026-03-10 09:30:00'),
(1, 'admin',     '查看日志',     'SystemLogController.list', '{}',                       '192.168.1.100', '2026-03-20 14:00:00'),
(2, 'reviewer1', '用户登录',     'AuthController.login',     '{"username":"reviewer1"}', '192.168.1.101', '2026-03-25 09:00:00');

-- 帮助中心文章
INSERT INTO help_article (title, content, sort_order, status, create_time) VALUES
('如何获取积分？',       '积分获取方式包括：\n1. 捐赠图书（每本可获得8-20积分）\n2. 完成校园认证（20积分）\n3. 完成新手任务（50积分）\n4. 参与平台活动（积分不等）\n5. 分享平台（每日上限30积分）\n6. 完善个人资料（50积分）', 1, 1, '2026-01-05 09:00:00'),
('图书如何漂流？',       '图书漂流流程：\n1. 认证用户发布捐赠图书\n2. 管理员审核图书信息\n3. 审核通过后图书上架漂流池\n4. 其他用户使用积分发起兑换申请\n5. 发布者确认后双方联系进行线下自提\n6. 完成交易后确认完成', 2, 1, '2026-01-05 09:00:00'),
('如何进行校园认证？',   '校园认证步骤：\n1. 登录平台后进入个人中心\n2. 点击"校园认证"\n3. 上传校园一卡通或学生证照片\n4. 填写真实姓名、学号、学院信息\n5. 提交认证申请等待审核\n6. 审核通过后即可使用全部功能', 3, 1, '2026-01-05 09:00:00'),
('线下自提流程说明',     '线下自提流程：\n1. 兑换申请通过后，双方可见对方联系方式\n2. 通过微信或手机号联系对方\n3. 约定校内公共区域作为交易地点\n4. 交易完成后在平台确认完成\n注意：请在校园内公共区域进行交易，注意人身和财产安全', 4, 1, '2026-01-05 09:00:00'),
('积分规则与防刷说明',   '积分使用规则：\n1. 积分是兑换图书的唯一凭证\n2. 每日通过分享等行为获得积分上限为30分\n3. 禁止积分买卖或转让\n4. 短时间内异常行为将触发风控预警\n5. 违规操作将扣除积分并降低信用等级', 5, 1, '2026-01-05 09:00:00');
