-- ============================================================
-- 2D游戏素材生成器 - 数据库完整初始化脚本
-- MySQL 8.0+ | utf8mb4 | 完整表结构 + 初始化数据 + 视图 + 存储过程
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS game_asset_generator
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE game_asset_generator;

-- ==============================================
-- 1. 风格配置表
-- ==============================================
DROP TABLE IF EXISTS asset_style;
CREATE TABLE asset_style (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '风格ID',
    style_name VARCHAR(50) NOT NULL COMMENT '风格名称',
    style_code VARCHAR(30) NOT NULL COMMENT '风格编码',
    style_prompt TEXT NOT NULL COMMENT '风格提示词',
    style_description VARCHAR(255) DEFAULT NULL COMMENT '描述',
    is_default TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否默认',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
    status TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    create_by VARCHAR(50) DEFAULT NULL,
    update_by VARCHAR(50) DEFAULT NULL,
    ext_json JSON DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_style_code (style_code),
    UNIQUE KEY uk_style_name (style_name),
    KEY idx_status_sort (status, sort_order),
    KEY idx_is_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风格配置表';

-- ==============================================
-- 2. 尺寸配置表
-- ==============================================
DROP TABLE IF EXISTS asset_size;
CREATE TABLE asset_size (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '尺寸ID',
    size_name VARCHAR(50) NOT NULL COMMENT '尺寸名称',
    size_code VARCHAR(30) NOT NULL COMMENT '尺寸编码',
    width INT UNSIGNED NOT NULL COMMENT '宽度',
    height INT UNSIGNED NOT NULL COMMENT '高度',
    size_description VARCHAR(255) DEFAULT NULL COMMENT '描述',
    is_default TINYINT(1) NOT NULL DEFAULT 0,
    sort_order INT NOT NULL DEFAULT 0,
    status TINYINT(1) NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    create_by VARCHAR(50) DEFAULT NULL,
    update_by VARCHAR(50) DEFAULT NULL,
    ext_json JSON DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_size_code (size_code),
    UNIQUE KEY uk_size_name (size_name),
    CONSTRAINT chk_width CHECK (width >= 32 AND width <= 2048),
    CONSTRAINT chk_height CHECK (height >= 32 AND height <= 2048),
    KEY idx_status_sort (status, sort_order),
    KEY idx_is_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='尺寸配置表';

-- ==============================================
-- 3. 素材类型表
-- ==============================================
DROP TABLE IF EXISTS asset_type;
CREATE TABLE asset_type (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '类型ID',
    type_name VARCHAR(50) NOT NULL COMMENT '类型名称',
    type_code VARCHAR(30) NOT NULL COMMENT '类型编码',
    type_description VARCHAR(255) DEFAULT NULL,
    default_frame_count INT UNSIGNED DEFAULT 1,
    is_animation TINYINT(1) NOT NULL DEFAULT 0,
    sort_order INT NOT NULL DEFAULT 0,
    status TINYINT(1) NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_type_code (type_code),
    UNIQUE KEY uk_type_name (type_name),
    KEY idx_status_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='素材类型配置表';

-- ==============================================
-- 4. 等级特效表
-- ==============================================
DROP TABLE IF EXISTS level_effect;
CREATE TABLE level_effect (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    level INT UNSIGNED NOT NULL COMMENT '等级1-5',
    level_name VARCHAR(30) NOT NULL,
    border_color VARCHAR(20) NOT NULL,
    border_width INT UNSIGNED NOT NULL DEFAULT 4,
    border_style VARCHAR(20) NOT NULL DEFAULT 'solid',
    effect_css TEXT,
    effect_description VARCHAR(255) DEFAULT NULL,
    is_default TINYINT(1) NOT NULL DEFAULT 0,
    status TINYINT(1) NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_level (level),
    CONSTRAINT chk_level_range CHECK (level >=1 AND level <=5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='等级边框特效表';

-- ==============================================
-- 5. 生成记录表
-- ==============================================
DROP TABLE IF EXISTS generation_record;
CREATE TABLE generation_record (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_prompt TEXT NOT NULL,
    final_prompt TEXT NOT NULL,
    style_id BIGINT UNSIGNED NOT NULL,
    size_id BIGINT UNSIGNED NOT NULL,
    type_id BIGINT UNSIGNED NOT NULL,
    level INT UNSIGNED NOT NULL DEFAULT 1,
    image_url VARCHAR(500) NOT NULL,
    image_filename VARCHAR(255) NOT NULL,
    image_size_bytes INT UNSIGNED DEFAULT NULL,
    image_width INT UNSIGNED DEFAULT NULL,
    image_height INT UNSIGNED DEFAULT NULL,
    image_format VARCHAR(10) NOT NULL DEFAULT 'png',
    ai_model VARCHAR(50) DEFAULT 'tongyi-wanxiang',
    generation_time_ms INT UNSIGNED DEFAULT NULL,
    status TINYINT(1) NOT NULL DEFAULT 1,
    error_message VARCHAR(500) DEFAULT NULL,
    cache_key VARCHAR(64) DEFAULT NULL,
    is_cached TINYINT(1) NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_record_style FOREIGN KEY (style_id) REFERENCES asset_style(id),
    CONSTRAINT fk_record_size FOREIGN KEY (size_id) REFERENCES asset_size(id),
    CONSTRAINT fk_record_type FOREIGN KEY (type_id) REFERENCES asset_type(id),
    KEY idx_style_id (style_id),
    KEY idx_size_id (size_id),
    KEY idx_type_id (type_id),
    KEY idx_level (level),
    KEY idx_status (status),
    KEY idx_create_time (create_time),
    KEY idx_cache_key (cache_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生成记录表';

-- ==============================================
-- 6. 向量知识库
-- ==============================================
DROP TABLE IF EXISTS vector_knowledge;
CREATE TABLE vector_knowledge (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    category VARCHAR(50) NOT NULL,
    category_code VARCHAR(30) NOT NULL,
    keyword VARCHAR(100) NOT NULL,
    keyword_synonyms VARCHAR(500) DEFAULT NULL,
    vector BLOB NOT NULL,
    vector_dimension INT UNSIGNED NOT NULL DEFAULT 768,
    optimized_prompt TEXT NOT NULL,
    prompt_weight DECIMAL(3,2) NOT NULL DEFAULT 1.00,
    similarity_threshold DECIMAL(3,2) NOT NULL DEFAULT 0.80,
    usage_count BIGINT UNSIGNED NOT NULL DEFAULT 0,
    sort_order INT NOT NULL DEFAULT 0,
    status TINYINT(1) NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_keyword (category_code, keyword)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='向量知识库';

-- ==============================================
-- 7. 系统配置表
-- ==============================================
DROP TABLE IF EXISTS system_config;
CREATE TABLE system_config (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL,
    config_value TEXT NOT NULL,
    config_type VARCHAR(20) NOT NULL DEFAULT 'string',
    config_description VARCHAR(255) DEFAULT NULL,
    config_group VARCHAR(50) NOT NULL DEFAULT 'default',
    is_editable TINYINT(1) NOT NULL DEFAULT 1,
    is_sensitive TINYINT(1) NOT NULL DEFAULT 0,
    sort_order INT NOT NULL DEFAULT 0,
    status TINYINT(1) NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- ==============================================
-- 8. 操作日志表
-- ==============================================
DROP TABLE IF EXISTS operation_log;
CREATE TABLE operation_log (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    operation_type VARCHAR(50) NOT NULL,
    operation_module VARCHAR(50) NOT NULL,
    operation_desc VARCHAR(255) DEFAULT NULL,
    target_id BIGINT UNSIGNED DEFAULT NULL,
    target_type VARCHAR(50) DEFAULT NULL,
    request_ip VARCHAR(45) NOT NULL,
    request_user_agent VARCHAR(500) DEFAULT NULL,
    request_params JSON DEFAULT NULL,
    response_code INT DEFAULT NULL,
    response_message VARCHAR(500) DEFAULT NULL,
    execution_time_ms INT UNSIGNED DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ==============================================
-- 初始化数据
-- ==============================================

-- 风格
INSERT INTO asset_style (style_name, style_code, style_prompt, style_description, is_default, sort_order, status) VALUES
('像素风','pixel','pixel art style, 2D game asset','复古像素风格',1,1,1),
('卡通风格','cartoon','cartoon style, vibrant colors','明亮卡通风格',0,2,1),
('写实风格','realistic','realistic textures, lifelike','逼真写实风格',0,3,1);

-- 尺寸
INSERT INTO asset_size (size_name, size_code, width, height, size_description, is_default, sort_order, status) VALUES
('角色中','character_medium',128,128,'标准角色尺寸',1,5,1);

-- 类型
INSERT INTO asset_type (type_name, type_code, type_description, default_frame_count, is_animation, sort_order, status) VALUES
('角色','character','游戏角色',8,1,1,1),
('道具','item','游戏道具',1,0,2,1),
('UI元素','ui','界面元素',1,0,3,1);

-- 等级特效
INSERT INTO level_effect (level, level_name, border_color, border_width, is_default, status) VALUES
(1,'普通','#C0C0C0',2,1,1),
(2,'优秀','#4169E1',3,0,1),
(3,'稀有','#9932CC',3,0,1),
(4,'史诗','#FFD700',4,0,1),
(5,'传说','#FF4500',5,0,1);

-- 系统配置
INSERT INTO system_config (config_key, config_value, config_type, config_group, status) VALUES
('ai.model.default','tongyi-wanxiang','string','ai',1),
('image.storage.path','/data/images','string','image',1);

-- ==============================================
-- 视图
-- ==============================================
CREATE OR REPLACE VIEW v_generation_record_detail AS
SELECT
    gr.*, ast.style_name, asz.size_name, at.type_name, le.level_name
FROM generation_record gr
LEFT JOIN asset_style ast ON gr.style_id=ast.id
LEFT JOIN asset_size asz ON gr.size_id=asz.id
LEFT JOIN asset_type at ON gr.type_id=at.id
LEFT JOIN level_effect le ON gr.level=le.level;

-- ==============================================
-- 结束
-- ==============================================
SELECT '✅ 数据库初始化完成！' AS result;