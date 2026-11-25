-- 为已有数据库添加 school（学校名称）字段
-- sys_user 表
ALTER TABLE sys_user ADD COLUMN school VARCHAR(100) COMMENT '学校名称' AFTER college;

-- campus_auth 表
ALTER TABLE campus_auth ADD COLUMN school VARCHAR(100) COMMENT '学校名称' AFTER college;

-- book 表添加漂流续传字段
ALTER TABLE book ADD COLUMN original_book_id BIGINT COMMENT '漂流续传：原始图书ID' AFTER exchange_count;
