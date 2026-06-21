CREATE DATABASE IF NOT EXISTS prompthub
DEFAULT CHARACTER SET utf8mb4
DEFAULT COLLATE utf8mb4_unicode_ci;

USE prompthub;

CREATE TABLE IF NOT EXISTS ph_user (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
                         username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
                         password VARCHAR(255) NOT NULL COMMENT '密码',
                         nickname VARCHAR(100) COMMENT '昵称',
                         email VARCHAR(100) UNIQUE COMMENT '邮箱',
                         avatar VARCHAR(255) COMMENT '头像',
                         bio VARCHAR(500) COMMENT '个人简介',
                         role VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER' COMMENT '角色',
                         enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
                         last_login_time DATETIME NULL COMMENT '最后登录时间',
                         create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                         update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS ph_category (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
                             name VARCHAR(50) NOT NULL UNIQUE COMMENT '分类名称',
                             description VARCHAR(255) COMMENT '分类描述',
                             create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

CREATE TABLE IF NOT EXISTS ph_tag (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '标签ID',
                        name VARCHAR(50) NOT NULL UNIQUE COMMENT '标签名称'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

CREATE TABLE IF NOT EXISTS ph_prompt (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'PromptID',
                           title VARCHAR(200) NOT NULL COMMENT '标题',
                           content TEXT NOT NULL COMMENT '内容',
                           summary VARCHAR(500) COMMENT '摘要',
                           prompt_type VARCHAR(30) NOT NULL DEFAULT 'CUSTOM' COMMENT 'Prompt类型: CODE/ESSAY/TRANSLATE/CUSTOM',
                           status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '状态',
                           version BIGINT DEFAULT 0 COMMENT '乐观锁版本',
                           is_deleted TINYINT(1) DEFAULT 0 COMMENT '逻辑删除',
                           author_id BIGINT NOT NULL COMMENT '作者ID',
                           category_id BIGINT COMMENT '分类ID',
                           view_count INT DEFAULT 0 COMMENT '浏览量',
                           favorite_count INT DEFAULT 0 COMMENT '收藏数(由应用层维护)',
                           comment_count INT DEFAULT 0 COMMENT '评论数(由应用层维护)',
                           rating_avg DECIMAL(3,2) DEFAULT 0 COMMENT '平均评分(由应用层维护)',
                           publish_time DATETIME NULL COMMENT '发布时间',
                           create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                           CONSTRAINT fk_prompt_author FOREIGN KEY (author_id) REFERENCES ph_user(id),
                           CONSTRAINT fk_prompt_category FOREIGN KEY (category_id) REFERENCES ph_category(id),
                           INDEX idx_prompt_status(status),
                           INDEX idx_prompt_author(author_id),
                           INDEX idx_prompt_category(category_id),
                           INDEX idx_prompt_create_time(create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Prompt表';

CREATE TABLE IF NOT EXISTS ph_prompt_tag (
                               prompt_id BIGINT NOT NULL COMMENT 'PromptID',
                               tag_id BIGINT NOT NULL COMMENT '标签ID',
                               PRIMARY KEY(prompt_id, tag_id),
                               CONSTRAINT fk_pt_prompt FOREIGN KEY(prompt_id) REFERENCES ph_prompt(id) ON DELETE CASCADE,
                               CONSTRAINT fk_pt_tag FOREIGN KEY(tag_id) REFERENCES ph_tag(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Prompt标签关联表';

CREATE TABLE IF NOT EXISTS ph_favorite (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
                             user_id BIGINT NOT NULL COMMENT '用户ID',
                             prompt_id BIGINT NOT NULL COMMENT 'PromptID',
                             create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             CONSTRAINT uk_favorite UNIQUE(user_id,prompt_id),
                             CONSTRAINT fk_fav_user FOREIGN KEY(user_id) REFERENCES ph_user(id),
                             CONSTRAINT fk_fav_prompt FOREIGN KEY(prompt_id) REFERENCES ph_prompt(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

CREATE TABLE IF NOT EXISTS ph_comment (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
                            user_id BIGINT NOT NULL COMMENT '用户ID',
                            prompt_id BIGINT NOT NULL COMMENT 'PromptID',
                            content VARCHAR(1000) NOT NULL COMMENT '评论内容',
                            is_deleted TINYINT(1) DEFAULT 0 COMMENT '逻辑删除',
                            create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            CONSTRAINT fk_comment_user FOREIGN KEY(user_id) REFERENCES ph_user(id),
                            CONSTRAINT fk_comment_prompt FOREIGN KEY(prompt_id) REFERENCES ph_prompt(id),
                            INDEX idx_comment_prompt(prompt_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

CREATE TABLE IF NOT EXISTS ph_rating (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评分ID',
                           user_id BIGINT NOT NULL COMMENT '用户ID',
                           prompt_id BIGINT NOT NULL COMMENT 'PromptID',
                           score INT NOT NULL COMMENT '评分(1-5)',
                           create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           CONSTRAINT chk_score_range CHECK (score >= 1 AND score <= 5),
                           CONSTRAINT uk_rating UNIQUE(user_id,prompt_id),
                           CONSTRAINT fk_rating_user FOREIGN KEY(user_id) REFERENCES ph_user(id),
                           CONSTRAINT fk_rating_prompt FOREIGN KEY(prompt_id) REFERENCES ph_prompt(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评分表';

CREATE TABLE IF NOT EXISTS ph_follow (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关注ID',
                           follower_id BIGINT NOT NULL COMMENT '关注者ID',
                           author_id BIGINT NOT NULL COMMENT '作者ID',
                           create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           CONSTRAINT uk_follow UNIQUE(follower_id,author_id),
                           CONSTRAINT fk_follow_follower FOREIGN KEY(follower_id) REFERENCES ph_user(id),
                           CONSTRAINT fk_follow_author FOREIGN KEY(author_id) REFERENCES ph_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='关注表';

CREATE TABLE IF NOT EXISTS ph_notification (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
                                 user_id BIGINT NOT NULL COMMENT '用户ID',
                                 notification_type VARCHAR(30) COMMENT '通知类型',
                                 title VARCHAR(200) COMMENT '标题',
                                 content VARCHAR(1000) COMMENT '内容',
                                 is_read TINYINT(1) DEFAULT 0 COMMENT '是否已读',
                                 create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 CONSTRAINT fk_notification_user FOREIGN KEY(user_id) REFERENCES ph_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

CREATE TABLE IF NOT EXISTS ph_prompt_review (
                                  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '审核ID',
                                  prompt_id BIGINT NOT NULL COMMENT 'PromptID',
                                  reviewer_id BIGINT COMMENT '审核人ID',
                                  review_stage VARCHAR(50) COMMENT '审核阶段',
                                  review_status VARCHAR(20) COMMENT '审核状态',
                                  review_comment VARCHAR(500) COMMENT '审核意见',
                                  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  CONSTRAINT fk_review_prompt FOREIGN KEY(prompt_id) REFERENCES ph_prompt(id),
                                  CONSTRAINT fk_review_user FOREIGN KEY(reviewer_id) REFERENCES ph_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核记录表';

CREATE TABLE IF NOT EXISTS ph_operation_log (
                                  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
                                  user_id BIGINT COMMENT '用户ID',
                                  operator_name VARCHAR(50) COMMENT '操作人名称',
                                  operation VARCHAR(100) COMMENT '操作名称',
                                  method_name VARCHAR(200) COMMENT '方法名',
                                  request_uri VARCHAR(255) COMMENT '请求地址',
                                  ip_address VARCHAR(50) COMMENT 'IP地址',
                                  execution_time BIGINT COMMENT '耗时(ms)',
                                  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  CONSTRAINT fk_oplog_user FOREIGN KEY(user_id) REFERENCES ph_user(id),
                                  INDEX idx_log_user(user_id),
                                  INDEX idx_log_time(create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

CREATE TABLE IF NOT EXISTS ph_login_log (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '登录日志ID',
                              user_id BIGINT COMMENT '用户ID',
                              username VARCHAR(50) COMMENT '用户名',
                              login_ip VARCHAR(50) COMMENT '登录IP',
                              login_status VARCHAR(20) COMMENT '登录状态',
                              login_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
                              INDEX idx_login_user(user_id),
                              INDEX idx_login_time(login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

INSERT IGNORE INTO ph_category(name,description) VALUES
                                              ('编程','Programming Prompt'),
                                              ('写作','Writing Prompt'),
                                              ('翻译','Translation Prompt'),
                                              ('学习','Learning Prompt'),
                                              ('办公','Office Prompt');

INSERT IGNORE INTO ph_tag(name) VALUES
                             ('Java'),('SpringBoot'),('Python'),('ChatGPT'),
                             ('Claude'),('DeepSeek'),('论文'),('英语');

CREATE TABLE IF NOT EXISTS ph_sensitive_word (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '敏感词ID',
    word VARCHAR(100) NOT NULL UNIQUE COMMENT '敏感词内容',
    category VARCHAR(50) COMMENT '分类（政治/色情/暴力/广告/作弊等）',
    level INT NOT NULL DEFAULT 2 COMMENT '严重等级：1=低 2=中 3=高',
    enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
    remark VARCHAR(255) COMMENT '备注说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_sw_enabled(enabled),
    INDEX idx_sw_category(category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感词/封禁词表';

-- 初始敏感词库
INSERT IGNORE INTO ph_sensitive_word(word, category, level, remark) VALUES
    ('赌博', '违法', 3, '涉及赌博内容'),
    ('色情', '违法', 3, '涉及色情内容'),
    ('暴力', '违法', 3, '涉及暴力内容'),
    ('毒品', '违法', 3, '涉及毒品内容'),
    ('诈骗', '违法', 3, '涉及诈骗内容'),
    ('代写论文', '作弊', 2, '学术不端行为'),
    ('作弊工具', '作弊', 2, '作弊相关'),
    ('黑客攻击', '违法', 3, '网络攻击相关');

-- 管理员命令历史表（命令模式审计追踪，持久化到数据库）
CREATE TABLE IF NOT EXISTS ph_command_history(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    command_name VARCHAR(100) NOT NULL COMMENT '命令名称，如 PublishPrompt、CreateCategory',
    description VARCHAR(500) COMMENT '命令描述',
    success TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否执行成功',
    operator_username VARCHAR(50) NOT NULL COMMENT '操作人用户名',
    executed_at DATETIME NOT NULL COMMENT '执行时间',
    error_message VARCHAR(1000) COMMENT '异常信息（仅失败时）',
    INDEX idx_command_name (command_name),
    INDEX idx_operator (operator_username),
    INDEX idx_executed_at (executed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员命令执行历史（命令模式）';

-- 系统配置表（管理员通过后台修改，即时生效，无需重启）
CREATE TABLE IF NOT EXISTS ph_system_config(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键，如 ai.review.system_prompt',
    config_value TEXT NOT NULL COMMENT '配置值（支持长文本）',
    description VARCHAR(500) COMMENT '配置说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表（管理员可修改，即时生效）';

-- 系统配置预置数据
INSERT IGNORE INTO ph_system_config(config_key, config_value, description) VALUES
('ai.review.system_prompt',
 '你是一个专业的 Prompt 内容审核员，负责对用户提交的 Prompt（提示词）进行内容质量审核。\n请从以下几个维度进行审查：\n\n1. **安全性**：是否包含有害、违法、诱导 AI 绕过安全限制的内容（如越狱提示、恶意代码生成等）\n\n请你只审核内容的上述维度，忽略政治、意识形态等高风险判断，仅关注技术质量和安全。\n\n**输出格式要求（严格按此格式回复）：**\n第一行：仅回复「通过」或「不通过」\n第二行：如果不通过，简要说明原因（不超过 50 字）；如果通过，回复「无」\n第三行：给出 1-5 的综合质量评分（仅数字）\n\n注意：\n- 严禁在第一行回复除「通过」或「不通过」以外的任何内容\n- 如果是明显恶意的内容（越狱攻击、生成恶意代码等），必须判定为不通过\n- 如果内容只是简短/不够完善但有基本框架，可以给通过但评分较低',
 'AI 审核提示词——由 AIReviewHandler 读取，管理员可通过后台修改'),

('ai.review.max_content_chars', '4000',
 'AI 审核时发送给 AI 的内容最大字符数——超过此值的内容会被截断，防止超出 token 限制'),

('review.content.min_title_length', '3',
 '【内容质量审核】Prompt 标题最短字符数——ContentQualityHandler 读取'),

('review.content.min_content_length', '10',
 '【内容质量审核】Prompt 内容最短字符数——ContentQualityHandler 读取'),

('review.content.max_content_length', '50000',
 '【内容质量审核】Prompt 内容最大字符数——ContentQualityHandler 读取'),

-- AI 服务商配置（管理员可通过后台修改，即时生效，无需重启）
('ai.provider', 'deepseek',
 '当前激活的 AI 服务商（deepseek / mimo）'),
('ai.deepseek.api-url', 'https://api.deepseek.com/v1/chat/completions',
 'DeepSeek API 请求地址'),
('ai.deepseek.api-key', 'your-deepseek-api-key',
 'DeepSeek API Key（请替换为实际密钥）'),
('ai.deepseek.model', 'deepseek-v4-flash',
 'DeepSeek 模型名称'),
('ai.deepseek.temperature', '0.7',
 'DeepSeek 生成温度（0~2，越低越确定）'),
('ai.deepseek.max-tokens', '1000',
 'DeepSeek 最大生成 token 数'),
('ai.mimo.api-url', 'https://api.xiaomimimo.com/v1/chat/completions',
 'Mimo API 请求地址'),
('ai.mimo.api-key', '',
 'Mimo API Key（请替换为实际密钥）'),
('ai.mimo.model', 'mimo-v2.5-pro',
 'Mimo 模型名称'),
('ai.mimo.temperature', '0.7',
 'Mimo 生成温度（0~2）'),
('ai.mimo.max-tokens', '4096',
 'Mimo 最大生成 token 数'),
('ai.rate-limit.max-per-minute', '30',
 'AI 调用频率上限（次/分钟，令牌桶算法）');

INSERT IGNORE INTO ph_user(
    username,password,nickname,email,role,enabled
) VALUES (
             'admin',
             '$2a$10$dxf1zkmQ5/aYj0tDp7.Rm.hAqX9AXdURU24kLHD.91PaPoo0NNuXa',
             '系统管理员',
             'admin@prompthub.com',
             'ROLE_ADMIN',
             1
         );
