/*
 Navicat Premium Dump SQL

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80012 (8.0.12)
 Source Host           : localhost:3306
 Source Schema         : aries_admin

 Target Server Type    : MySQL
 Target Server Version : 80012 (8.0.12)
 File Encoding         : 65001

 Date: 12/07/2026 23:14:17
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for sys_api_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_api_log`;
CREATE TABLE `sys_api_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `trace_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '链路ID',
  `request_method` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求方式',
  `request_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求地址',
  `class_method` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '处理方法',
  `oper_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作人员',
  `oper_ip` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作IP',
  `oper_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作地点',
  `browser` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '浏览器',
  `os` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作系统',
  `request_params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '请求参数',
  `response_body` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '响应结果',
  `response_code` int(11) NULL DEFAULT NULL COMMENT 'HTTP状态码',
  `status` tinyint(4) NULL DEFAULT 0 COMMENT '状态：0正常 1异常',
  `error_msg` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '错误信息',
  `cost_time` bigint(20) NULL DEFAULT NULL COMMENT '耗时(ms)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_api_log_create_time`(`create_time` ASC) USING BTREE,
  INDEX `idx_api_log_oper_name`(`oper_name` ASC) USING BTREE,
  INDEX `idx_api_log_request_url`(`request_url`(191) ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1047 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '接口请求日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_api_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '参数主键',
  `config_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '参数名称',
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '参数键名',
  `config_value` varchar(4000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '参数键值',
  `config_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'N' COMMENT '系统内置：Y-是，N-否',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
  `delete_time` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_config_key`(`config_key` ASC) USING BTREE,
  INDEX `idx_config_type`(`config_type` ASC) USING BTREE,
  INDEX `idx_is_deleted`(`is_deleted` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 87 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '参数配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName', 'skin-blue', 'Y', '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (2, '用户管理-账号初始密码', 'sys.user.initPassword', '123456', 'Y', '初始化密码 123456', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (3, '主框架页-侧边栏主题', 'sys.index.sideTheme', 'theme-dark', 'Y', '深色主题theme-dark，浅色主题theme-light', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (4, '站点名称', 'sys.site.name', 'AriesAdmin', 'Y', '系统配置-站点', '2026-07-12 21:16:01', '2026-07-12 23:11:45', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (5, '站点Logo', 'sys.site.logo', '', 'Y', '系统配置-站点', '2026-07-12 21:16:01', '2026-07-12 23:11:45', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (6, '版权信息', 'sys.site.copyright', '版权所有 © AriesAdmin 2025-2030', 'Y', '系统配置-站点', '2026-07-12 21:16:01', '2026-07-12 23:11:45', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (7, '水印开关', 'sys.watermark.enabled', '1', 'Y', '系统配置-水印', '2026-07-12 21:16:01', '2026-07-12 23:11:45', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (8, '水印文字', 'sys.watermark.text', 'AriesAdmin', 'Y', '系统配置-水印', '2026-07-12 21:16:01', '2026-07-12 23:11:45', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (9, '接口加密开关（RSA/AES-GCM，规范 10.4.2）', 'sys.security.encryptEnabled', '0', 'Y', '系统配置-安全；密钥由服务启动时自动生成并持久化，管理端只写不读', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (14, '站点描述', 'sys.site.description', '现代化企业级管理系统', 'Y', '系统配置-站点', '2026-07-12 21:51:06', '2026-07-12 23:11:45', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (15, 'ICP备案号', 'sys.site.icp', '', 'Y', '系统配置-站点', '2026-07-12 21:51:06', '2026-07-12 23:11:45', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (16, '水印内容类型', 'sys.watermark.contentType', 'custom', 'Y', '系统配置-水印', '2026-07-12 21:51:06', '2026-07-12 23:11:45', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (17, '水印透明度', 'sys.watermark.opacity', '4', 'Y', '系统配置-水印', '2026-07-12 21:51:06', '2026-07-12 23:11:45', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (18, '开放注册', 'sys.register.enabled', '0', 'Y', '系统配置-注册', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (19, '注册需验证码', 'sys.register.needCaptcha', '1', 'Y', '系统配置-注册', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (20, '注册需邮箱验证', 'sys.register.needEmail', '0', 'Y', '系统配置-注册', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (21, '注册默认角色', 'sys.register.defaultRole', 'user', 'Y', '系统配置-注册', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (22, '用户协议', 'sys.register.agreement', '', 'Y', '系统配置-注册', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (23, '登录验证码', 'sys.login.captchaEnabled', '1', 'Y', '系统配置-登录', '2026-07-12 21:51:06', '2026-07-12 23:04:01', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (24, '验证码类型', 'sys.login.captchaType', 'image', 'Y', '系统配置-登录', '2026-07-12 21:51:06', '2026-07-12 23:04:01', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (25, '最大失败次数', 'sys.login.maxRetry', '5', 'Y', '系统配置-登录', '2026-07-12 21:51:06', '2026-07-12 23:04:01', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (26, '锁定分钟数', 'sys.login.lockMinutes', '10', 'Y', '系统配置-登录', '2026-07-12 21:51:06', '2026-07-12 23:04:01', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (27, '单点登录', 'sys.login.singleDevice', '1', 'Y', '系统配置-登录', '2026-07-12 21:51:06', '2026-07-12 23:04:01', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (28, '记住我', 'sys.login.rememberMe', '1', 'Y', '系统配置-登录', '2026-07-12 21:51:06', '2026-07-12 23:04:01', 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (29, '密码最小长度', 'sys.password.minLength', '6', 'Y', '系统配置-密码', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (30, '密码最大长度', 'sys.password.maxLength', '20', 'Y', '系统配置-密码', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (31, '密码需大写', 'sys.password.requireUpper', '0', 'Y', '系统配置-密码', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (32, '密码需小写', 'sys.password.requireLower', '0', 'Y', '系统配置-密码', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (33, '密码需数字', 'sys.password.requireDigit', '1', 'Y', '系统配置-密码', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (34, '密码需特殊字符', 'sys.password.requireSpecial', '0', 'Y', '系统配置-密码', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (35, '密码过期天数', 'sys.password.expireDays', '0', 'Y', '系统配置-密码', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (36, '初始密码', 'sys.password.initPassword', '123456', 'Y', '系统配置-密码', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (37, '强制改密', 'sys.password.forceChange', '0', 'Y', '系统配置-密码', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (38, '启用邮件', 'sys.email.enabled', '0', 'Y', '系统配置-邮件', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (39, 'SMTP主机', 'sys.email.host', '', 'Y', '系统配置-邮件', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (40, 'SMTP端口', 'sys.email.port', '465', 'Y', '系统配置-邮件', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (41, '邮件SSL', 'sys.email.ssl', '1', 'Y', '系统配置-邮件', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (42, '发件账号', 'sys.email.username', '', 'Y', '系统配置-邮件', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (43, '发件密码', 'sys.email.password', '', 'Y', '系统配置-邮件', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (44, '发件人地址', 'sys.email.from', '', 'Y', '系统配置-邮件', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (45, '发件人名称', 'sys.email.fromName', 'AriesAdmin', 'Y', '系统配置-邮件', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (46, '注册邮件模板', 'sys.email.templateRegister', '欢迎注册 ${siteName}，您的账号：${username}', 'Y', '系统配置-邮件模板', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (47, '重置密码模板', 'sys.email.templateResetPwd', '您正在重置密码，验证码：${code}，${expire}分钟内有效', 'Y', '系统配置-邮件模板', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (48, '验证码邮件模板', 'sys.email.templateCaptcha', '您的验证码：${code}，${expire}分钟内有效，请勿泄露', 'Y', '系统配置-邮件模板', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (49, '启用短信', 'sys.sms.enabled', '0', 'Y', '系统配置-短信', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (50, '短信厂商', 'sys.sms.provider', 'aliyun', 'Y', '系统配置-短信', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (51, '短信AccessKey', 'sys.sms.accessKey', '', 'Y', '系统配置-短信', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (52, '短信SecretKey', 'sys.sms.secretKey', '', 'Y', '系统配置-短信', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (53, '短信签名', 'sys.sms.signName', '', 'Y', '系统配置-短信', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (54, '短信模板编码', 'sys.sms.templateCode', '', 'Y', '系统配置-短信', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (55, '短信地域', 'sys.sms.region', 'cn-hangzhou', 'Y', '系统配置-短信', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (56, '启用推送', 'sys.push.enabled', '0', 'Y', '系统配置-推送', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (57, '推送厂商', 'sys.push.provider', '', 'Y', '系统配置-推送', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (58, '推送AppKey', 'sys.push.appKey', '', 'Y', '系统配置-推送', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (59, '推送AppSecret', 'sys.push.appSecret', '', 'Y', '系统配置-推送', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (60, '微信登录开关', 'sys.oauth.wechatEnabled', '0', 'Y', '系统配置-第三方', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (61, '微信AppId', 'sys.oauth.wechatAppId', '', 'Y', '系统配置-第三方', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (62, '微信AppSecret', 'sys.oauth.wechatAppSecret', '', 'Y', '系统配置-第三方', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (63, 'QQ登录开关', 'sys.oauth.qqEnabled', '0', 'Y', '系统配置-第三方', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (64, 'QQ AppId', 'sys.oauth.qqAppId', '', 'Y', '系统配置-第三方', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (65, 'QQ AppSecret', 'sys.oauth.qqAppSecret', '', 'Y', '系统配置-第三方', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (66, 'GitHub登录开关', 'sys.oauth.githubEnabled', '0', 'Y', '系统配置-第三方', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (67, 'GitHub ClientId', 'sys.oauth.githubClientId', '', 'Y', '系统配置-第三方', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (68, 'GitHub ClientSecret', 'sys.oauth.githubClientSecret', '', 'Y', '系统配置-第三方', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (69, '微信支付开关', 'sys.pay.wechatEnabled', '0', 'Y', '系统配置-支付', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (70, '微信商户号', 'sys.pay.wechatMchId', '', 'Y', '系统配置-支付', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (71, '微信API密钥', 'sys.pay.wechatApiKey', '', 'Y', '系统配置-支付', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (72, '微信回调地址', 'sys.pay.wechatNotifyUrl', '', 'Y', '系统配置-支付', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (73, '支付宝开关', 'sys.pay.alipayEnabled', '0', 'Y', '系统配置-支付', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (74, '支付宝AppId', 'sys.pay.alipayAppId', '', 'Y', '系统配置-支付', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (75, '支付宝私钥', 'sys.pay.alipayPrivateKey', '', 'Y', '系统配置-支付', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (76, '支付宝公钥', 'sys.pay.alipayPublicKey', '', 'Y', '系统配置-支付', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (77, '支付宝回调', 'sys.pay.alipayNotifyUrl', '', 'Y', '系统配置-支付', '2026-07-12 21:51:06', '2026-07-12 21:51:06', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (78, '小程序开关', 'sys.mini.enabled', '0', 'Y', '系统配置-小程序', '2026-07-12 21:51:07', '2026-07-12 21:51:07', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (79, '小程序AppId', 'sys.mini.appId', '', 'Y', '系统配置-小程序', '2026-07-12 21:51:07', '2026-07-12 21:51:07', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (80, '小程序AppSecret', 'sys.mini.appSecret', '', 'Y', '系统配置-小程序', '2026-07-12 21:51:07', '2026-07-12 21:51:07', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (81, '公众号开关', 'sys.mp.enabled', '0', 'Y', '系统配置-公众号', '2026-07-12 21:51:07', '2026-07-12 21:51:07', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (82, '公众号AppId', 'sys.mp.appId', '', 'Y', '系统配置-公众号', '2026-07-12 21:51:07', '2026-07-12 21:51:07', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (83, '公众号AppSecret', 'sys.mp.appSecret', '', 'Y', '系统配置-公众号', '2026-07-12 21:51:07', '2026-07-12 21:51:07', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (84, '公众号Token', 'sys.mp.token', '', 'Y', '系统配置-公众号', '2026-07-12 21:51:07', '2026-07-12 21:51:07', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (85, '公众号AesKey', 'sys.mp.aesKey', '', 'Y', '系统配置-公众号', '2026-07-12 21:51:07', '2026-07-12 21:51:07', 1, NULL, 0, NULL);
INSERT INTO `sys_config` VALUES (86, '禁止前端调试', 'sys.security.disableDevtoolEnabled', '0', 'Y', '系统配置-安全', '2026-07-12 21:51:07', '2026-07-12 23:13:09', 1, 1, 0, NULL);

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  `parent_id` bigint(20) NULL DEFAULT 0 COMMENT '父部门ID，0为根部门',
  `ancestors` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '祖级列表',
  `dept_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '部门名称',
  `dept_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '部门编码',
  `order_num` int(11) NULL DEFAULT 0 COMMENT '显示顺序',
  `leader` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '负责人',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态：0-停用，1-正常',
  `is_system` tinyint(1) NULL DEFAULT 0 COMMENT '是否系统部门：0-否，1-是(不可删除)',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
  `delete_time` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_dept_code`(`dept_code` ASC) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_order_num`(`order_num` ASC) USING BTREE,
  INDEX `idx_is_deleted`(`is_deleted` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 109 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统部门表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dept
-- ----------------------------
INSERT INTO `sys_dept` VALUES (100, 0, '0', '总公司', 'HEAD_OFFICE', 0, 'admin', '18483678969', '123@qq.com', 1, 1, '1212111', '2025-06-25 16:34:16', '2025-06-28 23:29:14', 1, 1, 0, NULL);
INSERT INTO `sys_dept` VALUES (101, 100, '0,100', '技术部', 'TECH_DEPT', 1, 'admin', '18483678969', '123@qq.com', 1, 1, NULL, '2025-06-25 16:34:16', '2025-06-28 22:10:01', 1, NULL, 0, NULL);
INSERT INTO `sys_dept` VALUES (102, 100, '0,100', '运营部', 'OPERATION_DEPT', 2, 'admin', '18483678969', '123@qq.com', 1, 1, NULL, '2025-06-25 16:34:16', '2025-06-28 22:10:01', 1, NULL, 0, NULL);
INSERT INTO `sys_dept` VALUES (103, 100, '0,100', '财务部', 'FINANCE_DEPT', 3, 'admin', '18483678969', '123@qq.com', 1, 1, NULL, '2025-06-25 16:34:16', '2025-06-28 22:11:17', 1, NULL, 1, '2025-06-28 22:11:17');
INSERT INTO `sys_dept` VALUES (104, 100, '0,100', '11', '212', 0, '12', '18483678369', '123@qq.com', 1, NULL, '1212', '2025-06-28 22:16:30', '2025-06-28 23:27:43', 1, NULL, 1, '2025-06-28 23:27:43');
INSERT INTO `sys_dept` VALUES (105, 100, '0,100', '11', '11', 22, '11', '18483678369', '123@qq.com', 1, NULL, '', '2025-06-28 23:29:45', '2025-06-28 23:30:16', 1, NULL, 1, '2025-06-28 23:30:16');
INSERT INTO `sys_dept` VALUES (108, 100, '0,100', '11', '2121233', 0, '12', '18483678369', '123@qq.com', 1, NULL, '', '2025-06-28 23:33:59', '2025-06-28 23:34:17', 1, NULL, 1, '2025-06-28 23:34:17');

-- ----------------------------
-- Table structure for sys_dict_data
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '字典编码',
  `dict_sort` int(11) NULL DEFAULT 0 COMMENT '字典排序',
  `dict_label` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '字典标签',
  `dict_value` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '字典键值',
  `dict_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '字典类型',
  `css_class` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '样式属性',
  `list_class` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '表格回显样式',
  `is_default` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'N' COMMENT '是否默认：Y-是，N-否',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态：0-停用，1-正常',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
  `delete_time` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_dict_type`(`dict_type` ASC) USING BTREE,
  INDEX `idx_dict_sort`(`dict_sort` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_is_deleted`(`is_deleted` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '字典数据表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dict_data
-- ----------------------------
INSERT INTO `sys_dict_data` VALUES (1, 1, '男', '0', 'sys_user_sex', '', '', 'Y', 1, '性别男', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_data` VALUES (2, 2, '女', '1', 'sys_user_sex', '', '', 'N', 1, '性别女', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_data` VALUES (3, 3, '未知', '2', 'sys_user_sex', '', '', 'N', 1, '性别未知', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_data` VALUES (4, 1, '显示', '0', 'sys_show_hide', '', 'primary', 'Y', 1, '显示菜单', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_data` VALUES (5, 2, '隐藏', '1', 'sys_show_hide', '', 'danger', 'N', 1, '隐藏菜单', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_data` VALUES (6, 1, '正常', '0', 'sys_normal_disable', '', 'primary', 'Y', 1, '正常状态', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_data` VALUES (7, 2, '停用', '1', 'sys_normal_disable', '', 'danger', 'N', 1, '停用状态', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_data` VALUES (8, 1, '是', 'Y', 'sys_yes_no', '', 'primary', 'Y', 1, '系统默认是', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_data` VALUES (9, 2, '否', 'N', 'sys_yes_no', '', 'danger', 'N', 1, '系统默认否', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_data` VALUES (10, 0, '1', '1', 'test', '', '', 'N', 1, '', '2025-07-08 13:54:37', '2025-07-08 13:54:41', NULL, NULL, 1, '2025-07-08 13:54:41');

-- ----------------------------
-- Table structure for sys_dict_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '字典主键',
  `dict_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '字典名称',
  `dict_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '字典类型',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态：0-停用，1-正常',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
  `delete_time` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_dict_type`(`dict_type` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_is_deleted`(`is_deleted` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '字典类型表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dict_type
-- ----------------------------
INSERT INTO `sys_dict_type` VALUES (1, '用户性别', 'sys_user_sex', 1, '用户性别列表', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_type` VALUES (2, '菜单状态', 'sys_show_hide', 1, '菜单状态列表', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_type` VALUES (3, '系统开关', 'sys_normal_disable', 1, '系统开关列表', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_type` VALUES (4, '任务状态', 'sys_job_status', 1, '任务状态列表', '2025-06-25 16:34:16', '2025-07-01 11:43:42', 1, NULL, 1, '2025-07-01 11:43:42');
INSERT INTO `sys_dict_type` VALUES (5, '任务分组', 'sys_job_group', 1, '任务分组列表', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_type` VALUES (6, '系统是否', 'sys_yes_no', 1, '系统是否列表', '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_dict_type` VALUES (7, '测试', 'test', 1, '', '2025-07-08 13:54:29', '2025-07-08 13:54:44', 1, NULL, 1, '2025-07-08 13:54:44');

-- ----------------------------
-- Table structure for sys_job
-- ----------------------------
DROP TABLE IF EXISTS `sys_job`;
CREATE TABLE `sys_job`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `job_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '任务名称',
  `job_group` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DEFAULT' COMMENT '任务组名',
  `invoke_target` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '调用目标字符串',
  `cron_expression` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT 'cron执行表达式',
  `misfire_policy` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '3' COMMENT '计划执行错误策略（0默认 1立即执行 2执行一次 3放弃执行）',
  `concurrent` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '1' COMMENT '是否并发执行（0允许 1禁止）',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '1' COMMENT '状态（0正常 1暂停）',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(4) NULL DEFAULT 0 COMMENT '是否删除',
  `delete_time` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '定时任务调度表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_job
-- ----------------------------
INSERT INTO `sys_job` VALUES (1, '系统默认（无参）', 'DEFAULT', 'ariesTask.noParams', '0/10 * * * * ?', '3', '1', '1', '有参示例：ariesTask.params(\'hello\')', '2026-07-12 20:55:36', '2026-07-12 22:54:03', 1, 1, 0, NULL);

-- ----------------------------
-- Table structure for sys_job_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_job_log`;
CREATE TABLE `sys_job_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `job_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务名称',
  `job_group` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务组名',
  `invoke_target` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '调用目标字符串',
  `job_message` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '日志信息',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '执行状态（0成功 1失败）',
  `exception_info` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '异常信息',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_job_log_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 104 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '定时任务调度日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_job_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_logininfor
-- ----------------------------
DROP TABLE IF EXISTS `sys_logininfor`;
CREATE TABLE `sys_logininfor`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '访问ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户账号',
  `ipaddr` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '登录IP地址',
  `login_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '登录地点',
  `browser` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '浏览器类型',
  `os` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作系统',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '0' COMMENT '登录状态：0-成功，1-失败',
  `msg` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '提示消息',
  `login_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '访问时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_name`(`user_name` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_login_time`(`login_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 172 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统访问记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_logininfor
-- ----------------------------

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint(20) NULL DEFAULT 0 COMMENT '父菜单ID，0为根菜单',
  `menu_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单名称',
  `menu_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单编码',
  `menu_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单类型：M-目录，C-菜单，F-按钮',
  `route_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '路由名称',
  `route_path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '路由地址',
  `component` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '组件路径',
  `redirect` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '重定向地址',
  `query_param` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '路由参数',
  `is_frame` tinyint(1) NULL DEFAULT 1 COMMENT '是否为外链：0-是，1-否',
  `is_cache` tinyint(1) NULL DEFAULT 0 COMMENT '是否缓存：0-缓存，1-不缓存',
  `menu_type_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '菜单类型标识',
  `visible` tinyint(1) NULL DEFAULT 1 COMMENT '菜单状态：0-隐藏，1-显示',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '菜单状态：0-停用，1-正常',
  `perms` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '菜单图标',
  `order_num` int(11) NULL DEFAULT 0 COMMENT '显示顺序',
  `is_system` tinyint(1) NULL DEFAULT 0 COMMENT '是否系统菜单：0-否，1-是(不可删除)',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
  `delete_time` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_menu_code`(`menu_code` ASC) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE,
  INDEX `idx_menu_type`(`menu_type` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_visible`(`visible` ASC) USING BTREE,
  INDEX `idx_order_num`(`order_num` ASC) USING BTREE,
  INDEX `idx_is_deleted`(`is_deleted` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 30312 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统菜单权限表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (1, 0, '系统管理', 'SYSTEM', 'M', 'manage', '/manage', 'layout.base', NULL, NULL, 1, 0, '', 1, 1, '', 'hugeicons:ai-setting', 1, 1, NULL, '2025-06-25 16:34:16', '2025-07-08 14:46:38', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (2, 0, '系统运维', 'MONITOR', 'M', 'monitor', '/monitor', 'layout.base', NULL, NULL, 1, 0, '', 1, 1, '', 'pepicons-pencil:monitor', 2, 1, NULL, '2025-06-25 16:34:16', '2025-07-08 14:29:08', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (3, 0, '系统工具', 'TOOL', 'M', 'tool', '/tool', 'layout.base', NULL, NULL, 1, 0, '', 1, 1, '', 'tool', 3, 1, NULL, '2025-06-25 16:34:16', '2025-07-08 13:59:51', 1, NULL, 1, '2025-07-08 13:59:51');
INSERT INTO `sys_menu` VALUES (100, 1017, '用户列表', 'USER_MANAGE', 'C', 'manage_user', '/manage/user', 'view.manage_user', '', NULL, 1, 0, '', 1, 1, 'system:user:list', 'tabler:users', 1, 1, NULL, '2025-06-25 16:34:16', '2026-07-12 22:32:54', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (101, 1017, '角色管理', 'ROLE_MANAGE', 'C', 'manage_role', '/manage/role', 'view.manage_role', NULL, NULL, 1, 0, '', 1, 1, 'system:role:list', 'peoples', 2, 1, NULL, '2025-06-25 16:34:16', '2025-06-30 21:54:17', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (102, 1017, '菜单管理', 'MENU_MANAGE', 'C', 'manage_menu', '/manage/menu', 'view.manage_menu', NULL, NULL, 1, 0, '', 1, 1, 'system:menu:list', 'bi:menu-button-wide', 3, 1, NULL, '2025-06-25 16:34:16', '2025-07-08 14:35:09', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (103, 30306, '部门管理', 'DEPT_MANAGE', 'C', 'manage_dept', '/manage/dept', 'view.manage_dept', NULL, NULL, 1, 0, '', 1, 1, 'system:dept:list', 'fluent:organization-32-regular', 4, 1, NULL, '2025-06-25 16:34:16', '2025-07-08 14:23:43', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (104, 30306, '岗位管理', 'POST_MANAGE', 'C', 'manage_post', '/manage/post', 'view.manage_post', NULL, NULL, 1, 0, '', 1, 1, 'system:post:list', 'post', 5, 1, NULL, '2025-06-25 16:34:16', '2025-07-03 15:46:58', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (105, 1, '字典管理', 'DICT_MANAGE', 'C', 'manage_dict', '/manage/dict', 'view.manage_dict', NULL, NULL, 1, 0, '', 1, 1, 'system:dict:list', 'dict', 6, 1, NULL, '2025-06-25 16:34:16', '2025-06-26 15:02:40', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (106, 1, '参数设置', 'CONFIG_MANAGE', 'C', 'manage_config', '/manage/config', 'view.manage_config', NULL, NULL, 1, 0, '', 1, 1, 'system:config:list', 'edit', 7, 1, NULL, '2025-06-25 16:34:16', '2025-06-26 15:02:49', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (107, 2, '缓存监控', 'CACHE_MONITOR', 'C', 'manage_cache-monitor', '/manage/cache-monitor', 'view.manage_cache-monitor', NULL, NULL, 1, 0, '', 1, 1, 'system:cache:monitor', 'material-symbols:monitor-heart-outline', 8, 1, NULL, '2025-07-01 15:02:21', '2025-07-08 14:21:07', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (108, 2, '缓存列表', 'CACHE_LIST', 'C', 'manage_cache-list', '/manage/cache-list', 'view.manage_cache-list', NULL, NULL, 1, 0, '', 1, 1, 'system:cache:list', 'mdi:database-search', 9, 1, NULL, '2025-07-01 15:02:21', '2025-07-04 15:07:53', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (109, 2, '系统监控', 'SYSTEM_MONITOR', 'C', 'manage_system-monitor', '/manage/system-monitor', 'view.manage_system-monitor', NULL, NULL, 1, 0, '', 1, 1, 'system:monitor:info', 'pepicons-pencil:monitor', 1, 0, NULL, '2025-07-04 14:47:37', '2025-07-08 14:17:20', NULL, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (110, 1, '定时任务', 'JOB_MANAGE', 'C', 'manage_job', '/manage/job', 'view.manage_job', NULL, NULL, 1, 0, '', 1, 1, 'system:job:list', 'mdi:clock-outline', 8, 1, '定时任务菜单', '2026-07-12 20:55:36', '2026-07-12 20:55:36', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (111, 1, '系统配置', 'SYS_SETTING', 'C', 'manage_sys-setting', '/manage/sys-setting', 'view.manage_sys-setting', NULL, NULL, 1, 0, '', 1, 1, 'system:sysSetting:list', 'carbon:settings-adjust', 9, 1, '完整系统配置', '2026-07-12 21:16:01', '2026-07-12 21:51:07', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (301, 0, '文件管理', 'FILE_MANAGE', 'M', 'file-manage', '/file-manage', '', NULL, NULL, 1, 0, '', 1, 1, '', 'clarity:directory-line', 11, 0, '文件管理主菜单', '2025-07-01 20:04:43', '2026-07-12 22:34:22', 1, 1, 1, '2026-07-12 22:34:22');
INSERT INTO `sys_menu` VALUES (302, 1, '文件列表', 'FILE_LIST', 'C', 'manage_file-manage', '/manage/file-manage', 'view.manage_file-manage', '', NULL, 1, 0, '', 1, 1, 'system:file:list', 'octicon:file-directory-open-fill-24', 1, 0, '文件列表管理', '2025-07-01 20:04:43', '2026-07-12 22:33:42', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (303, 1, 'OSS配置', 'OSS_CONFIG', 'C', 'manage_oss-config', '/manage/oss-config', 'view.manage_oss-config', '', NULL, 1, 0, '', 0, 1, 'system:ossConfig:list', 'ic:round-storage', 2, 0, 'OSS配置（已迁移至系统配置-文件配置，仅保留权限）', '2025-07-01 20:04:43', '2026-07-12 22:34:18', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (1000, 100, '用户查询', 'USER_QUERY', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:user:query', '', 1, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1001, 100, '用户新增', 'USER_ADD', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:user:add', '', 2, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1002, 100, '用户修改', 'USER_EDIT', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:user:edit', '', 3, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1003, 100, '用户删除', 'USER_DELETE', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:user:remove', '', 4, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1004, 100, '用户导出', 'USER_EXPORT', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:user:export', '', 5, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1005, 100, '用户导入', 'USER_IMPORT', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:user:import', '', 6, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1006, 100, '重置密码', 'USER_RESET_PWD', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:user:resetPwd', '', 7, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1007, 101, '角色查询', 'ROLE_QUERY', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:role:query', '', 1, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1008, 101, '角色新增', 'ROLE_ADD', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:role:add', '', 2, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1009, 101, '角色修改', 'ROLE_EDIT', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:role:edit', '', 3, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1010, 101, '角色删除', 'ROLE_DELETE', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:role:remove', '', 4, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1011, 101, '角色导出', 'ROLE_EXPORT', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:role:export', '', 5, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1012, 102, '菜单查询', 'MENU_QUERY', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:menu:query', '', 1, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1013, 102, '菜单新增', 'MENU_ADD', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:menu:add', '', 2, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1014, 102, '菜单修改', 'MENU_EDIT', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:menu:edit', '', 3, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1015, 102, '菜单删除', 'MENU_DELETE', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:menu:remove', '', 4, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1016, 0, '首页', 'HOME', 'C', 'home', '/home', 'layout.base$view.home', NULL, NULL, 1, 0, '', 1, 1, NULL, 'ic:baseline-home', 0, 1, NULL, '2025-06-26 16:06:53', '2025-07-08 14:07:38', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1017, 0, '权限管理', 'POWER', 'M', 'power', '/power', '', '', NULL, 1, 0, '', 1, 1, '', 'icon-park-outline:permissions', 20, NULL, NULL, '2025-06-30 21:51:59', '2025-07-08 14:33:08', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1018, 0, '用户管理', 'USER', 'M', 'user', '/user', '', '', NULL, 1, 0, '', 1, 1, '', 'tabler:users', 30, NULL, NULL, '2025-06-30 21:56:53', '2026-07-12 22:32:59', 1, 1, 1, '2026-07-12 22:32:59');
INSERT INTO `sys_menu` VALUES (1070, 107, '缓存监控查询', 'CACHE_MONITOR_QUERY', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:cache:monitor:query', '', 1, 1, NULL, '2025-07-01 15:02:52', '2025-07-01 15:02:52', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1071, 107, '缓存监控刷新', 'CACHE_MONITOR_REFRESH', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:cache:monitor:refresh', '', 2, 1, NULL, '2025-07-01 15:02:52', '2025-07-01 15:02:52', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1072, 107, '缓存统计查询', 'CACHE_STATS_QUERY', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:cache:stats:query', '', 3, 1, NULL, '2025-07-01 15:02:52', '2025-07-01 15:02:52', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1080, 108, '缓存列表查询', 'CACHE_LIST_QUERY', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:cache:list:query', '', 1, 1, NULL, '2025-07-01 15:02:58', '2025-07-01 15:02:58', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1081, 108, '缓存详情查看', 'CACHE_DETAIL_VIEW', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:cache:detail:view', '', 2, 1, NULL, '2025-07-01 15:02:58', '2025-07-01 15:02:58', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1082, 108, '缓存删除', 'CACHE_DELETE', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:cache:delete', '', 3, 1, NULL, '2025-07-01 15:02:58', '2025-07-01 15:02:58', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1083, 108, '缓存批量删除', 'CACHE_BATCH_DELETE', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:cache:batch:delete', '', 4, 1, NULL, '2025-07-01 15:02:58', '2025-07-01 15:02:58', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1084, 108, '缓存空间清空', 'CACHE_SPACE_CLEAR', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:cache:space:clear', '', 5, 1, NULL, '2025-07-01 15:02:58', '2025-07-01 15:02:58', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1100, 110, '任务查询', 'JOB_QUERY', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:job:query', '', 1, 1, NULL, '2026-07-12 20:55:37', '2026-07-12 20:55:37', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1101, 110, '任务新增', 'JOB_ADD', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:job:add', '', 2, 1, NULL, '2026-07-12 20:55:37', '2026-07-12 20:55:37', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1102, 110, '任务修改', 'JOB_EDIT', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:job:edit', '', 3, 1, NULL, '2026-07-12 20:55:37', '2026-07-12 20:55:37', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (1103, 110, '任务删除', 'JOB_REMOVE', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:job:remove', '', 4, 1, NULL, '2026-07-12 20:55:37', '2026-07-12 20:55:37', 1, NULL, 0, NULL);
INSERT INTO `sys_menu` VALUES (2100, 0, '日志管理', 'LOG_MANAGE', 'M', 'log-manage', '/log-manage', '', NULL, NULL, 1, 0, '', 1, 1, '', 'ix:log', 10, 0, '日志管理目录', '2025-01-02 10:00:00', '2025-07-08 14:25:14', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2101, 2100, '操作日志', 'OPERATION_LOG', 'C', 'manage_operation-log', '/manage/operation-log', 'view.manage_operation-log', NULL, NULL, 1, 0, '', 1, 1, 'system:operlog:list', 'ix:log', 1, 0, '操作日志菜单', '2025-01-02 10:00:00', '2025-07-08 14:35:46', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2102, 2100, '登录日志', 'LOGIN_LOG', 'C', 'manage_login-log', '/manage/login-log', 'view.manage_login-log', NULL, NULL, 1, 0, '', 1, 1, 'system:logininfor:list', 'ix:log', 2, 0, '登录日志菜单', '2025-01-02 10:00:00', '2025-07-02 13:58:40', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2103, 2101, '操作查询', 'OPERLOG_QUERY', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:operlog:query', '', 1, 0, '操作日志查询权限', '2025-01-02 10:00:00', '2025-01-02 10:00:00', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2104, 2101, '操作删除', 'OPERLOG_REMOVE', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:operlog:remove', '', 2, 0, '操作日志删除权限', '2025-01-02 10:00:00', '2025-01-02 10:00:00', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2105, 2101, '日志导出', 'OPERLOG_EXPORT', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:operlog:export', '', 3, 0, '操作日志导出权限', '2025-01-02 10:00:00', '2025-01-02 10:00:00', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2106, 2101, '详情查看', 'OPERLOG_DETAIL', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:operlog:detail', '', 4, 0, '操作日志详情权限', '2025-01-02 10:00:00', '2025-01-02 10:00:00', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2107, 2101, '日志清空', 'OPERLOG_CLEAR', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:operlog:clear', '', 5, 0, '操作日志清空权限', '2025-01-02 10:00:00', '2025-01-02 10:00:00', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2108, 2102, '登录查询', 'LOGININFOR_QUERY', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:logininfor:query', '', 1, 0, '登录日志查询权限', '2025-01-02 10:00:00', '2025-01-02 10:00:00', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2109, 2102, '登录删除', 'LOGININFOR_REMOVE', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:logininfor:remove', '', 2, 0, '登录日志删除权限', '2025-01-02 10:00:00', '2025-01-02 10:00:00', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2110, 2102, '日志导出', 'LOGININFOR_EXPORT', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:logininfor:export', '', 3, 0, '登录日志导出权限', '2025-01-02 10:00:00', '2025-01-02 10:00:00', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2111, 2102, '账户解锁', 'LOGININFOR_UNLOCK', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:logininfor:unlock', '', 4, 0, '登录日志解锁权限', '2025-01-02 10:00:00', '2025-01-02 10:00:00', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2112, 2102, '详情查看', 'LOGININFOR_DETAIL', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:logininfor:detail', '', 5, 0, '登录日志详情权限', '2025-01-02 10:00:00', '2025-01-02 10:00:00', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2113, 2102, '日志清空', 'LOGININFOR_CLEAR', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:logininfor:clear', '', 6, 0, '登录日志清空权限', '2025-01-02 10:00:00', '2025-01-02 10:00:00', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2114, 2100, '接口日志', 'API_LOG', 'C', 'manage_api-log', '/manage/api-log', 'view.manage_api-log', NULL, NULL, 1, 0, '', 1, 1, 'system:apilog:list', 'ix:log', 3, 0, '接口日志菜单', '2026-06-19 09:49:45', '2026-06-19 09:49:45', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2115, 2114, '接口查询', 'APILOG_QUERY', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:apilog:query', '', 1, 0, '接口日志查询权限', '2026-06-19 09:49:45', '2026-06-19 09:49:45', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2116, 2114, '接口删除', 'APILOG_REMOVE', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:apilog:remove', '', 2, 0, '接口日志删除权限', '2026-06-19 09:49:45', '2026-06-19 09:49:45', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2117, 2114, '日志导出', 'APILOG_EXPORT', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:apilog:export', '', 3, 0, '接口日志导出权限', '2026-06-19 09:49:45', '2026-06-19 09:49:45', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2118, 2114, '详情查看', 'APILOG_DETAIL', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:apilog:detail', '', 4, 0, '接口日志详情权限', '2026-06-19 09:49:45', '2026-06-19 09:49:45', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (2119, 2114, '日志清空', 'APILOG_CLEAR', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:apilog:clear', '', 5, 0, '接口日志清空权限', '2026-06-19 09:49:45', '2026-06-19 09:49:45', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (30201, 302, '文件上传', 'FILE_UPLOAD', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:file:upload', '', 1, 0, '文件上传权限', '2025-07-01 20:04:43', '2025-07-01 20:22:45', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (30202, 302, '文件下载', 'FILE_DOWNLOAD', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:file:download', '', 2, 0, '文件下载权限', '2025-07-01 20:04:43', '2025-07-01 20:22:55', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (30203, 302, '文件删除', 'FILE_DELETE', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:file:delete', '', 3, 0, '文件删除权限', '2025-07-01 20:04:43', '2025-07-01 20:23:06', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (30204, 302, '文件预览', 'FILE_PREVIEW', 'F', '', '', '', NULL, NULL, 1, 0, '', 1, 1, 'system:file:preview', '', 4, 0, '文件预览权限', '2025-07-01 20:04:43', '2025-07-01 20:23:15', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (30301, 111, '配置新增', 'OSS_COMFIG_ADD', 'F', '', '', '', NULL, NULL, 1, 0, '', 0, 1, 'system:ossConfig:add', '', 1, 0, 'OSS配置新增权限', '2025-07-01 20:04:43', '2026-07-12 22:15:01', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (30302, 111, '配置编辑', 'OSS_COMFIG_EDIT', 'F', '', '', '', NULL, NULL, 1, 0, '', 0, 1, 'system:ossConfig:edit', '', 2, 0, 'OSS配置编辑权限', '2025-07-01 20:04:43', '2026-07-12 22:15:01', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (30303, 111, '配置删除', 'OSS_COMFIG_REMOVE', 'F', '', '', '', NULL, NULL, 1, 0, '', 0, 1, 'system:ossConfig:remove', '', 3, 0, 'OSS配置删除权限', '2025-07-01 20:04:43', '2026-07-12 22:15:01', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (30304, 111, '配置查询', 'OSS_COMFIG_QUERY', 'F', '', '', '', NULL, NULL, 1, 0, '', 0, 1, 'system:ossConfig:query', '', 4, 0, 'OSS配置查询权限', '2025-07-01 20:04:43', '2026-07-12 22:15:01', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (30305, 111, '配置测试', 'OSS_COMFIG_TEST', 'F', '', '', '', NULL, NULL, 1, 0, '', 0, 1, 'system:ossConfig:test', '', 5, 0, 'OSS配置测试权限', '2025-07-01 20:04:43', '2026-07-12 22:15:01', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (30306, 0, '组织管理', 'org', 'M', 'org', '/org', '', '', NULL, 1, 0, '', 1, 1, '', 'eos-icons:organization-outlined', 3, 0, NULL, '2025-07-03 15:46:07', '2025-07-08 14:22:46', 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (30307, 0, '系统运维', 'maintenance', 'M', 'maintenance', '/maintenance', '', '', NULL, 0, 0, '', 1, 1, '', 'pepicons-pencil:monitor', 0, 0, NULL, '2025-07-03 15:59:01', '2025-07-08 14:26:17', 1, NULL, 1, '2025-07-08 11:50:10');
INSERT INTO `sys_menu` VALUES (30308, 2, '连接监控', 'mysqlconn', 'C', 'mysqlconn', 'http://localhost:8080/druid/index.html', '', 'http://localhost:8080/druid/index.html', NULL, 0, 0, '', 1, 1, '', 'ic:outline-monitor-heart', 0, 0, NULL, '2025-07-03 16:01:20', '2026-06-19 09:25:35', 1, 1, 0, NULL);

-- ----------------------------
-- Table structure for sys_oper_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '模块标题',
  `business_type` int(11) NULL DEFAULT 0 COMMENT '业务类型：0-其它，1-新增，2-修改，3-删除',
  `method` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '方法名称',
  `request_method` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求方式',
  `operator_type` int(11) NULL DEFAULT 0 COMMENT '操作类别：0-其它，1-后台用户，2-手机端用户',
  `oper_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作人员',
  `dept_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '部门名称',
  `oper_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求URL',
  `oper_ip` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '主机地址',
  `oper_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作地点',
  `oper_param` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求参数',
  `json_result` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '返回参数',
  `status` int(11) NULL DEFAULT 0 COMMENT '操作状态：0-正常，1-异常',
  `error_msg` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '错误消息',
  `oper_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `cost_time` bigint(20) NULL DEFAULT 0 COMMENT '消耗时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_business_type`(`business_type` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_oper_time`(`oper_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 107 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '操作日志记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_oper_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_oss
-- ----------------------------
DROP TABLE IF EXISTS `sys_oss`;
CREATE TABLE `sys_oss`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '对象存储主键',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件名',
  `original_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '原名',
  `file_suffix` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件后缀名',
  `url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件地址',
  `size` bigint(20) NULL DEFAULT 0 COMMENT '文件大小',
  `config_key` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置key',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件路径',
  `content_type` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件类型',
  `upload_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '上传ID(用于分片上传)',
  `upload_status` tinyint(1) NULL DEFAULT 1 COMMENT '上传状态：0-失败，1-成功',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
  `delete_time` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_config_key`(`config_key` ASC) USING BTREE,
  INDEX `idx_upload_status`(`upload_status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  INDEX `idx_is_deleted`(`is_deleted` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '对象存储表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_oss
-- ----------------------------
INSERT INTO `sys_oss` VALUES (1, '59e354e153c64b9886e4f5c7a83f214d.jpg', 'logo.jpg', 'jpg', 'http://150.158.49.140:9000/test/upload/2025/06/28/59e354e153c64b9886e4f5c7a83f214d.jpg', 60453, 'minio', 'upload/2025/06/28/59e354e153c64b9886e4f5c7a83f214d.jpg', 'image/jpeg', NULL, 1, NULL, '2025-06-28 11:55:40', '2025-06-28 11:55:40', 1, NULL, 0, NULL);
INSERT INTO `sys_oss` VALUES (2, 'b5f0f4fbb41c489fa1799c50db6247de.jpg', 'img_v3_02mm_6eaf2ac0-71ba-43ed-a56f-3913e28ab79g.jpg', 'jpg', 'http://150.158.49.140:9000/test/upload/2025/07/03/b5f0f4fbb41c489fa1799c50db6247de.jpg', 100276, 'minio', 'upload/2025/07/03/b5f0f4fbb41c489fa1799c50db6247de.jpg', 'image/jpeg', NULL, 1, NULL, '2025-07-03 13:44:25', '2025-07-03 13:44:25', NULL, NULL, 0, NULL);
INSERT INTO `sys_oss` VALUES (3, '55afdcc5602c458ea03a22a2bc55bf16.jpeg', '头像.jpeg', 'jpeg', 'http://150.158.49.140:9000/test/upload/2025/07/04/55afdcc5602c458ea03a22a2bc55bf16.jpeg', 8838, 'minio', 'upload/2025/07/04/55afdcc5602c458ea03a22a2bc55bf16.jpeg', 'image/jpeg', NULL, 1, NULL, '2025-07-04 11:04:33', '2025-07-04 11:04:33', NULL, NULL, 0, NULL);
INSERT INTO `sys_oss` VALUES (4, 'ce27368b3efa4c1d81c0dc8c49ea8f89.jpg', 'Bears.jpg', 'jpg', 'http://150.158.49.140:9000/test/upload/2025/07/04/ce27368b3efa4c1d81c0dc8c49ea8f89.jpg', 123500, 'minio', 'upload/2025/07/04/ce27368b3efa4c1d81c0dc8c49ea8f89.jpg', 'image/jpeg', NULL, 1, NULL, '2025-07-04 11:18:33', '2025-07-04 11:18:33', NULL, NULL, 0, NULL);
INSERT INTO `sys_oss` VALUES (5, '7af03b4667b14d4ba3f274a194365c19.jpeg', '头像.jpeg', 'jpeg', 'http://150.158.49.140:9000/test/upload/2025/07/04/7af03b4667b14d4ba3f274a194365c19.jpeg', 8838, 'minio', 'upload/2025/07/04/7af03b4667b14d4ba3f274a194365c19.jpeg', 'image/jpeg', NULL, 1, NULL, '2025-07-04 11:18:40', '2025-07-04 11:18:40', NULL, NULL, 0, NULL);
INSERT INTO `sys_oss` VALUES (6, 'fdebb9be36184ceaa0bebf3c49f63b00.jpg', 'sex.jpg', 'jpg', 'http://150.158.49.140:9000/test/upload/2025/07/08/fdebb9be36184ceaa0bebf3c49f63b00.jpg', 39854, 'minio', 'upload/2025/07/08/fdebb9be36184ceaa0bebf3c49f63b00.jpg', 'image/jpeg', NULL, 1, NULL, '2025-07-08 13:56:10', '2025-07-08 13:58:54', NULL, NULL, 1, '2025-07-08 13:58:54');
INSERT INTO `sys_oss` VALUES (7, '3098111a10b340d79926b877bedbb8ea.jpg', 'img_v3_02mm_6eaf2ac0-71ba-43ed-a56f-3913e28ab79g.jpg', 'jpg', 'http://150.158.49.140:9000/test/upload/2025/07/08/3098111a10b340d79926b877bedbb8ea.jpg', 100276, 'minio', 'upload/2025/07/08/3098111a10b340d79926b877bedbb8ea.jpg', 'image/jpeg', NULL, 1, NULL, '2025-07-08 15:55:44', '2025-07-08 15:55:44', NULL, NULL, 0, NULL);
INSERT INTO `sys_oss` VALUES (8, '05d75ad7b8aa400183ea2712293ca9c4.jpg', 'profile.jpg', 'jpg', 'http://150.158.49.140:9000/test/upload/2025/07/08/05d75ad7b8aa400183ea2712293ca9c4.jpg', 93672, 'minio', 'upload/2025/07/08/05d75ad7b8aa400183ea2712293ca9c4.jpg', 'image/jpeg', NULL, 1, NULL, '2025-07-08 15:56:26', '2025-07-08 15:56:26', NULL, NULL, 0, NULL);
INSERT INTO `sys_oss` VALUES (9, '6a6007c5eea44aca847344b0ea689c36.jpg', 'profile.jpg', 'jpg', '', 93672, 'minio', 'upload/2025/07/08/6a6007c5eea44aca847344b0ea689c36.jpg', 'image/jpeg', NULL, 1, NULL, '2025-07-08 15:57:00', '2025-07-08 15:57:00', NULL, NULL, 0, NULL);
INSERT INTO `sys_oss` VALUES (10, '2e6040c282ca4023b99154d64e256b1c.jpg', 'profile.jpg', 'jpg', 'http://localhost:8080/file/2025/07/09/2e6040c282ca4023b99154d64e256b1c.jpg', 93672, 'local', '2025/07/09\\2e6040c282ca4023b99154d64e256b1c.jpg', 'image/jpeg', NULL, 1, NULL, '2025-07-09 15:23:25', '2025-07-09 15:23:25', NULL, NULL, 0, NULL);
INSERT INTO `sys_oss` VALUES (11, '738b8d79e4ae4354958001222ddd4004.jpg', 'profile.jpg', 'jpg', 'http://150.158.49.140:9000/test/upload/2025/07/09/738b8d79e4ae4354958001222ddd4004.jpg', 93672, 'minio', 'upload/2025/07/09/738b8d79e4ae4354958001222ddd4004.jpg', 'image/jpeg', NULL, 1, NULL, '2025-07-09 15:35:51', '2025-07-09 15:35:51', NULL, NULL, 0, NULL);
INSERT INTO `sys_oss` VALUES (12, '0a6fadf4d7804fdf86a1b371f819c0cb.jpg', 'profile.jpg', 'jpg', 'http://150.158.49.140:9000/test/upload/2025/07/09/0a6fadf4d7804fdf86a1b371f819c0cb.jpg', 93672, 'minio', 'upload/2025/07/09/0a6fadf4d7804fdf86a1b371f819c0cb.jpg', 'image/jpeg', NULL, 1, NULL, '2025-07-09 15:41:53', '2025-07-09 15:41:53', NULL, NULL, 0, NULL);
INSERT INTO `sys_oss` VALUES (13, '541f2175a8d94b85bbaa2e89f3c82643.jpg', 'profile.jpg', 'jpg', 'http://150.158.49.140:9000/test/upload/2025/07/09/541f2175a8d94b85bbaa2e89f3c82643.jpg', 93672, 'minio', 'upload/2025/07/09/541f2175a8d94b85bbaa2e89f3c82643.jpg', 'image/jpeg', NULL, 1, NULL, '2025-07-09 15:43:43', '2025-07-09 15:43:43', NULL, NULL, 0, NULL);
INSERT INTO `sys_oss` VALUES (14, '7c035439baca475e9434b9e2daec2c00.jpg', 'profile.jpg', 'jpg', 'http://150.158.49.140:9000/test/upload/2025/07/09/7c035439baca475e9434b9e2daec2c00.jpg', 93672, 'minio', 'upload/2025/07/09/7c035439baca475e9434b9e2daec2c00.jpg', 'image/jpeg', NULL, 1, NULL, '2025-07-09 16:29:10', '2025-07-09 16:29:10', NULL, NULL, 0, NULL);

-- ----------------------------
-- Table structure for sys_oss_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_oss_config`;
CREATE TABLE `sys_oss_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置key',
  `access_key` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'accessKey',
  `secret_key` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'secretKey',
  `bucket_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '桶名称',
  `prefix` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '前缀',
  `endpoint` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '访问站点',
  `domain` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '自定义域名',
  `is_https` tinyint(1) NULL DEFAULT 0 COMMENT '是否https：0-否，1-是',
  `region` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '区域',
  `access_policy` tinyint(1) NULL DEFAULT 1 COMMENT '桶权限类型：0-private，1-public，2-custom',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态：0-停用，1-启用',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '扩展字段1',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
  `delete_time` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_config_key`(`config_key` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_is_deleted`(`is_deleted` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'OSS配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_oss_config
-- ----------------------------
INSERT INTO `sys_oss_config` VALUES (1, 'minio', 'minioadmin', 'minioadmin', '', '', 'http://localhost:9000', 'http://localhost:9000', 0, 'us-east-1', 1, 1, NULL, 'MinIO本地存储配置', '2025-06-27 16:00:00', '2025-06-28 11:43:15', 1, NULL, 0, NULL);
INSERT INTO `sys_oss_config` VALUES (2, 'aliyun', '', '', '', '', '', '', 1, 'oss-cn-beijing', 0, 0, NULL, '阿里云OSS配置', '2025-06-27 16:00:00', '2025-06-27 16:00:00', 1, NULL, 0, NULL);
INSERT INTO `sys_oss_config` VALUES (3, 'local', '', '', '', 'upload', '', '', 0, '', 1, 1, NULL, '本地存储配置', '2025-06-27 16:00:00', '2025-06-27 16:00:00', 1, NULL, 0, NULL);
INSERT INTO `sys_oss_config` VALUES (4, 'cos', '', '', '', 'upload', '', '', 1, 'ap-guangzhou', 1, 0, NULL, '腾讯云COS', '2026-07-12 21:16:01', '2026-07-12 21:16:01', 1, NULL, 0, NULL);

-- ----------------------------
-- Table structure for sys_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_post`;
CREATE TABLE `sys_post`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  `post_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '岗位编码',
  `post_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '岗位名称',
  `post_sort` int(11) NULL DEFAULT 0 COMMENT '显示顺序',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态：0-停用，1-正常',
  `is_system` tinyint(1) NULL DEFAULT 0 COMMENT '是否系统岗位：0-否，1-是(不可删除)',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
  `delete_time` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_post_code`(`post_code` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_post_sort`(`post_sort` ASC) USING BTREE,
  INDEX `idx_is_deleted`(`is_deleted` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统岗位表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_post
-- ----------------------------
INSERT INTO `sys_post` VALUES (1, 'CEO', '董事长', 1, 1, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_post` VALUES (2, 'CTO', '技术总监', 2, 1, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_post` VALUES (3, 'DEV', '开发工程师', 3, 1, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_post` VALUES (4, 'TEST', '测试工程师', 4, 1, 1, NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_post` VALUES (5, 'test111', 'test', 0, 1, 0, '', '2025-07-09 16:10:42', '2025-07-09 16:31:42', 1, NULL, 1, '2025-07-09 16:31:42');
INSERT INTO `sys_post` VALUES (6, '2323', 'test1213', 0, 1, 0, '', '2025-07-09 16:30:04', '2025-07-09 16:31:40', 1, 1, 1, '2025-07-09 16:31:40');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色编码',
  `role_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色权限字符串',
  `role_sort` int(11) NULL DEFAULT 0 COMMENT '显示顺序',
  `data_scope` tinyint(1) NULL DEFAULT 1 COMMENT '数据范围：1-全部，2-自定义，3-本部门，4-本部门及以下，5-仅本人',
  `menu_check_strictly` tinyint(1) NULL DEFAULT 1 COMMENT '菜单树选择项是否关联显示',
  `dept_check_strictly` tinyint(1) NULL DEFAULT 1 COMMENT '部门树选择项是否关联显示',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `is_system` tinyint(1) NULL DEFAULT 0 COMMENT '是否系统角色：0-否，1-是(不可删除)',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '角色描述',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
  `delete_time` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_code`(`role_code` ASC) USING BTREE,
  UNIQUE INDEX `uk_role_key`(`role_key` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_role_sort`(`role_sort` ASC) USING BTREE,
  INDEX `idx_is_deleted`(`is_deleted` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统角色表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '超级管理员', 'SUPER_ADMIN', 'admin', 1, 1, 1, 1, 1, 1, '超级管理员', '', '2025-06-25 16:34:16', '2025-07-08 11:33:30', 1, 1, 0, NULL);
INSERT INTO `sys_role` VALUES (2, '系统管理员', 'SYSTEM_ADMIN', 'system', 2, 2, 1, 1, 1, 1, '系统管理员', NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);
INSERT INTO `sys_role` VALUES (3, '普通用户', 'COMMON_USER', 'common', 3, 5, 1, 1, 1, 0, '普通用户', NULL, '2025-06-25 16:34:16', '2025-06-25 16:34:16', 1, NULL, 0, NULL);

-- ----------------------------
-- Table structure for sys_role_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_dept`;
CREATE TABLE `sys_role_dept`  (
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `dept_id` bigint(20) NOT NULL COMMENT '部门ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`role_id`, `dept_id`) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE,
  INDEX `idx_dept_id`(`dept_id` ASC) USING BTREE,
  CONSTRAINT `fk_sys_role_dept_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_sys_role_dept_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色和部门关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_dept
-- ----------------------------

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `menu_id` bigint(20) NOT NULL COMMENT '菜单ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`role_id`, `menu_id`) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE,
  INDEX `idx_menu_id`(`menu_id` ASC) USING BTREE,
  CONSTRAINT `fk_sys_role_menu_menu` FOREIGN KEY (`menu_id`) REFERENCES `sys_menu` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_sys_role_menu_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色菜单关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (1, 1, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 100, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 101, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 102, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 103, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 104, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 105, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 106, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 107, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 108, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 109, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 110, '2026-07-12 20:55:37', 1);
INSERT INTO `sys_role_menu` VALUES (1, 111, '2026-07-12 21:16:02', 1);
INSERT INTO `sys_role_menu` VALUES (1, 302, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 303, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1000, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1001, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1002, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1003, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1004, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1005, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1006, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1007, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1008, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1009, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1010, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1011, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1012, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1013, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1014, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1015, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1016, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1017, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1070, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1071, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1072, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1080, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1081, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1082, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1083, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1084, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1100, '2026-07-12 20:55:37', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1101, '2026-07-12 20:55:37', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1102, '2026-07-12 20:55:37', 1);
INSERT INTO `sys_role_menu` VALUES (1, 1103, '2026-07-12 20:55:37', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2100, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2101, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2102, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2103, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2104, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2105, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2106, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2107, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2108, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2109, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2110, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2111, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2112, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2113, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2114, '2026-06-19 09:49:45', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2115, '2026-06-19 09:49:45', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2116, '2026-06-19 09:49:45', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2117, '2026-06-19 09:49:45', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2118, '2026-06-19 09:49:45', 1);
INSERT INTO `sys_role_menu` VALUES (1, 2119, '2026-06-19 09:49:45', 1);
INSERT INTO `sys_role_menu` VALUES (1, 30201, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 30202, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 30203, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 30204, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 30301, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 30302, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 30303, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 30304, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 30305, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 30306, '2025-07-08 11:33:28', 1);
INSERT INTO `sys_role_menu` VALUES (1, 30308, '2025-07-08 11:33:28', 1);


-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码(MD5加密)',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '昵称',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机号',
  `open_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '微信OpenId，用于小程序登录',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像URL',
  `gender` tinyint(1) NULL DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
  `birthday` date NULL DEFAULT NULL COMMENT '生日',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `user_type` tinyint(1) NULL DEFAULT 1 COMMENT '用户类型：1-系统用户，2-普通用户',
  `login_count` int(11) NULL DEFAULT 0 COMMENT '登录次数',
  `last_login_time` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '最后登录IP',
  `password_update_time` datetime NULL DEFAULT NULL COMMENT '密码修改时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除：0-否，1-是',
  `delete_time` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `uk_email`(`email` ASC) USING BTREE,
  UNIQUE INDEX `uk_phone`(`phone` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_user_type`(`user_type` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  INDEX `idx_is_deleted`(`is_deleted` ASC) USING BTREE,
  INDEX `idx_open_id`(`open_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$LMBlmxZGYPBJyHcAbcyys.gPDAm5yT3UOyU4Flcr/BjwXwL0N71J6', '超级管理员', '系统管理员', 'admin@aries.com', '184****8369', NULL, '', 0, '2025-07-03', 1, 1, 127, '2026-07-12 23:06:04', '0:0:0:0:0:0:0:1', '2025-07-04 11:19:05', '系统默认超级管理员', '2025-06-25 16:34:16', '2026-07-12 23:06:04', 1, 1, 0, NULL);

-- ----------------------------
-- Table structure for sys_user_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_dept`;
CREATE TABLE `sys_user_dept`  (
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `dept_id` bigint(20) NOT NULL COMMENT '部门ID',
  `is_main` tinyint(1) NULL DEFAULT 0 COMMENT '是否主部门：0-否，1-是',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`user_id`, `dept_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_dept_id`(`dept_id` ASC) USING BTREE,
  INDEX `idx_is_main`(`is_main` ASC) USING BTREE,
  CONSTRAINT `fk_sys_user_dept_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_sys_user_dept_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户部门关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_dept
-- ----------------------------
INSERT INTO `sys_user_dept` VALUES (1, 100, 1, '2025-06-25 16:34:16', 1);

-- ----------------------------
-- Table structure for sys_user_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_post`;
CREATE TABLE `sys_user_post`  (
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `post_id` bigint(20) NOT NULL COMMENT '岗位ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`user_id`, `post_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  CONSTRAINT `fk_sys_user_post_post` FOREIGN KEY (`post_id`) REFERENCES `sys_post` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_sys_user_post_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户岗位关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_post
-- ----------------------------
INSERT INTO `sys_user_post` VALUES (1, 1, '2025-06-25 16:34:16', 1);

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`user_id`, `role_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE,
  CONSTRAINT `fk_sys_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_sys_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户角色关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (1, 1, '2025-06-25 16:34:16', 1);

-- ----------------------------
-- ----------------------------

-- =============================================================
-- 等保三员（三权分立）初始化段（规范 10.4.3，自 three-member.sql 并入）
--   id=4 SEC_ADMIN  (security) 安全管理员
--   id=5 AUDIT_ADMIN (audit)   审计管理员
-- 使用：admin 登录后创建三员独立账号并分配对应角色（一人一员）
-- =============================================================
INSERT INTO `sys_role`
  (`id`, `role_name`, `role_code`, `role_key`, `role_sort`, `data_scope`,
   `menu_check_strictly`, `dept_check_strictly`, `status`, `is_system`,
   `description`, `remark`, `create_time`, `update_time`, `create_by`, `update_by`, `is_deleted`, `delete_time`)
VALUES
  (4, '安全管理员', 'SEC_ADMIN', 'security', 4, 7, 1, 1, 1, 1,
   '负责安全策略与权限分配（角色、菜单）', '', NOW(), NOW(), 1, NULL, 0, NULL),
  (5, '审计管理员', 'AUDIT_ADMIN', 'audit', 5, 8, 1, 1, 1, 1,
   '负责审计日志查看与监督', '', NOW(), NOW(), 1, NULL, 0, NULL);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
VALUES
  -- SYSTEM_ADMIN（系统运行维护）
  (2,100),(2,1000),(2,1001),(2,1002),(2,1003),(2,1004),(2,1005),(2,1006),
  (2,103),(2,104),(2,105),(2,1016),(2,1017),(2,1018),(2,1019),
  (2,106),(2,1020),(2,1021),(2,1022),(2,107),(2,108),(2,1080),(2,1081),(2,1082),(2,1083),(2,1084),
  (2,109),(2,110),(2,1100),(2,1101),(2,1102),(2,1103),(2,302),(2,30201),(2,30202),(2,30203),(2,30204);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
VALUES
  -- SEC_ADMIN（安全管理员）
  (4,101),(4,1007),(4,1008),(4,1009),(4,1010),(4,1011),
  (4,102),(4,1012),(4,1013),(4,1014),(4,1015),
  (4,105),(4,1016),(4,1017),(4,1018),(4,1019),
  (4,106),(4,1020),(4,1021),(4,1022),
  (4,303),(4,30301),(4,30302),(4,30303),(4,30304),(4,30305),(4,30306),(4,30307),(4,30308))
  (4,111),(4,100),(4,1000),(4,1001),(4,1002),(4,1003),(4,1004),(4,1005),(4,1006);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
VALUES
  -- AUDIT_ADMIN（审计管理员：仅日志查看，无删除/清空）
  (5,2101),(5,2103),(5,2105),
  (5,2102),(5,2108),(5,2110),
  (5,2114),(5,2115),(5,2117);

-- 权限码缺口补齐（v0.9）：系统配置编辑按钮（PUT /settings 保存操作依赖）
INSERT INTO `sys_menu` VALUES (30312, 111, '系统配置编辑', 'SYS_SETTING_EDIT', 'F', '', '', '', NULL, NULL, 1, 0, '', 0, 1, 'system:sysSetting:edit', '', 2, 1, '系统配置保存按钮权限', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_role_menu` VALUES (1, 30312, NOW(), 1);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (4, 30312);


-- 唯一索引合规改造（规范 4.4：唯一索引必须包含 is_deleted，防已删数据占坑）
ALTER TABLE `sys_config` DROP INDEX `uk_config_key`, ADD UNIQUE INDEX `uk_config_key` (`config_key`, `is_deleted`);
ALTER TABLE `sys_dept` DROP INDEX `uk_dept_code`, ADD UNIQUE INDEX `uk_dept_code` (`dept_code`, `is_deleted`);
ALTER TABLE `sys_dict_type` DROP INDEX `uk_dict_type`, ADD UNIQUE INDEX `uk_dict_type` (`dict_type`, `is_deleted`);
ALTER TABLE `sys_menu` DROP INDEX `uk_menu_code`, ADD UNIQUE INDEX `uk_menu_code` (`menu_code`, `is_deleted`);
ALTER TABLE `sys_oss_config` DROP INDEX `uk_config_key`, ADD UNIQUE INDEX `uk_config_key` (`config_key`, `is_deleted`);
ALTER TABLE `sys_post` DROP INDEX `uk_post_code`, ADD UNIQUE INDEX `uk_post_code` (`post_code`, `is_deleted`);
ALTER TABLE `sys_role` DROP INDEX `uk_role_code`, ADD UNIQUE INDEX `uk_role_code` (`role_code`, `is_deleted`);
ALTER TABLE `sys_role` DROP INDEX `uk_role_key`, ADD UNIQUE INDEX `uk_role_key` (`role_key`, `is_deleted`);
ALTER TABLE `sys_user` DROP INDEX `uk_email`, ADD UNIQUE INDEX `uk_email` (`email`, `is_deleted`);
ALTER TABLE `sys_user` DROP INDEX `uk_phone`, ADD UNIQUE INDEX `uk_phone` (`phone`, `is_deleted`);
ALTER TABLE `sys_user` DROP INDEX `uk_username`, ADD UNIQUE INDEX `uk_username` (`username`, `is_deleted`);

-- 登录日志状态约定修复（v0.9：0=成功 1=失败，与前端 Tag 渲染对齐）

-- ============================================================
-- SmartAdmin 借鉴功能补丁（2026-11-11）：心跳/热更新/单号/帮助文档/通知
-- ============================================================

-- 表结构（9 张）

CREATE TABLE `sys_heartbeat_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `project_path` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '应用名称',
  `server_ip` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '服务器IP',
  `process_no` int NOT NULL COMMENT '进程号',
  `process_start_time` datetime NOT NULL COMMENT '进程启动时间',
  `heart_beat_time` datetime NOT NULL COMMENT '心跳时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`),
  KEY `idx_beat_time` (`heart_beat_time`)
) ENGINE=InnoDB AUTO_INCREMENT=60 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='应用心跳记录';
CREATE TABLE `sys_reload_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `tag` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '热更新项标识',
  `item_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '名称',
  `args` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '可选参数',
  `identification` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '触发标识(时间戳)',
  `last_result` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '最近执行结果',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_reload_tag` (`tag`,`is_deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='配置热更新项';
CREATE TABLE `sys_serial_number` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `business_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '业务名称(唯一)',
  `format` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '格式: [yyyy][mm][dd]日期, [n]数字位数(n为位数)',
  `rule_type` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '周期规则: none/year/month/day',
  `init_number` bigint NOT NULL DEFAULT '1' COMMENT '初始值',
  `step_random_range` int NOT NULL DEFAULT '0' COMMENT '步长随机增量上限(0为固定步长1)',
  `last_number` bigint DEFAULT NULL COMMENT '上次产生的数字部分',
  `last_time` datetime DEFAULT NULL COMMENT '上次产生时间',
  `remark` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_serial_business` (`business_name`,`is_deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='单号生成规则';
CREATE TABLE `sys_help_doc_catalog` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '目录名称',
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '父级ID(0为顶级)',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='帮助文档目录';
CREATE TABLE `sys_help_doc` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `catalog_id` bigint NOT NULL COMMENT '目录ID',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标题',
  `content_md` text COLLATE utf8mb4_unicode_ci COMMENT 'Markdown 内容',
  `content_html` text COLLATE utf8mb4_unicode_ci COMMENT '渲染后 HTML（浏览端直显）',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序',
  `page_view_count` int NOT NULL DEFAULT '0' COMMENT '页面浏览量PV',
  `user_view_count` int NOT NULL DEFAULT '0' COMMENT '用户浏览量UV',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`),
  KEY `idx_catalog` (`catalog_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='帮助文档';
CREATE TABLE `sys_help_doc_view_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `doc_id` bigint NOT NULL COMMENT '文档ID',
  `user_id` bigint NOT NULL COMMENT '浏览用户ID',
  `view_count` int NOT NULL DEFAULT '1' COMMENT '查看次数',
  `first_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '首次浏览',
  `last_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '最近浏览',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_doc_user` (`doc_id`,`user_id`,`is_deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='帮助文档浏览记录';
CREATE TABLE `sys_notice` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标题',
  `notice_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '公告' COMMENT '通知类型(字典 sys_notice_type)',
  `content_md` text COLLATE utf8mb4_unicode_ci COMMENT 'Markdown 内容',
  `content_html` text COLLATE utf8mb4_unicode_ci COMMENT '渲染后 HTML',
  `all_visible_flag` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否全员可见',
  `publish_time` datetime NOT NULL COMMENT '发布时间(到点可见)',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态 0已发布 1草稿',
  `page_view_count` int NOT NULL DEFAULT '0' COMMENT '浏览量PV',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`),
  KEY `idx_publish_time` (`publish_time`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='站内通知';
CREATE TABLE `sys_notice_visible_range` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `notice_id` bigint NOT NULL COMMENT '通知ID',
  `data_type` tinyint NOT NULL COMMENT '范围数据类型 1用户 2部门',
  `data_id` bigint NOT NULL COMMENT '用户ID或部门ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`),
  KEY `idx_notice` (`notice_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='通知可见范围';
CREATE TABLE `sys_notice_view_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `notice_id` bigint NOT NULL COMMENT '通知ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `view_count` int NOT NULL DEFAULT '1' COMMENT '查看次数',
  `first_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '首次查看',
  `last_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '最近查看',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_notice_user` (`notice_id`,`user_id`,`is_deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='通知查看记录';

-- 种子：热更新项
INSERT INTO `sys_reload_item` VALUES (1,'cryptoKeys','加密密钥重载','','0','待首次执行',NOW(),NOW(),1,1,0,NULL);
INSERT INTO `sys_reload_item` VALUES (2,'configCache','系统配置缓存刷新','','0','待首次执行',NOW(),NOW(),1,1,0,NULL);

-- 种子：单号规则示例
INSERT INTO `sys_serial_number` VALUES (1,'工单单号','WO[yyyy][mm][dd][nnnn]','day',1,0,0,NULL,NULL,'工单业务示例规则',NOW(),NOW(),1,1,0,NULL);

-- 种子：通知类型字典
INSERT INTO `sys_dict_type` VALUES (400, '通知类型', 'sys_notice_type', 1, '站内通知类型', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_dict_data` VALUES (4001, 1, '公告', '公告', 'sys_notice_type', '', 'primary', 'Y', 1, '通知公告', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_dict_data` VALUES (4002, 2, '动态', '动态', 'sys_notice_type', '', 'cyan', 'N', 1, '产品动态', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_dict_data` VALUES (4003, 3, '系统', '系统', 'sys_notice_type', '', 'warning', 'N', 1, '系统通知', NOW(), NOW(), 1, 1, 0, NULL);

-- 种子：SM4 算法切换配置
INSERT INTO `sys_config` VALUES (9001, '响应加密算法', 'sys.security.encryptAlgorithm', 'aes', 'Y', 'aes=AES-GCM; sm4=国密SM4-ECB（热更新管理页切换生效）', NOW(), NOW(), 1, 1, 0, NULL);

-- 菜单：心跳 4000 / 热更新 4001+4100 / 单号 4002+4200 / 文档管理 4003+4300 / 通知管理 4004+4400 / 文档浏览 4005
INSERT INTO `sys_menu` VALUES (4000, 2, '心跳监控', 'HEARTBEAT', 'C', 'manage_heartbeat', '/manage/heartbeat', 'view.manage_heartbeat', NULL, NULL, 1, 0, '', 1, 1, 'system:heartbeat:list', 'mdi:heart-pulse', 4, 1, '应用心跳监控', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (4001, 2, '热更新管理', 'RELOAD', 'C', 'manage_reload', '/manage/reload', 'view.manage_reload', NULL, NULL, 1, 0, '', 1, 1, 'system:reload:list', 'mdi:refresh-circle', 5, 1, '配置热更新管理', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (4002, 2, '单号生成器', 'SERIAL_NUMBER', 'C', 'manage_serial-number', '/manage/serial-number', 'view.manage_serial-number', NULL, NULL, 1, 0, '', 1, 1, 'system:serialNumber:list', 'mdi:numeric', 6, 1, '单号生成规则管理', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (4100, 4001, '热更新执行', 'RELOAD_EXEC', 'F', '', '', '', NULL, NULL, 1, 0, '', 0, 1, 'system:reload:edit', '', 1, 1, '触发热更新项执行', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (4200, 4002, '单号规则编辑', 'SERIAL_NUMBER_EDIT', 'F', '', '', '', NULL, NULL, 1, 0, '', 0, 1, 'system:serialNumber:edit', '', 1, 1, '新增/编辑/试生成', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (4003, 1, '帮助文档管理', 'HELP_DOC_MGMT', 'C', 'manage_help-doc', '/manage/help-doc', 'view.manage_help-doc', NULL, NULL, 1, 0, '', 1, 1, 'system:helpDoc:list', 'mdi:book-edit', 8, 1, '系统说明文档管理', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (4300, 4003, '帮助文档编辑', 'HELP_DOC_EDIT', 'F', '', '', '', NULL, NULL, 1, 0, '', 0, 1, 'system:helpDoc:edit', '', 1, 1, '文档/目录增改', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (4004, 1, '通知管理', 'NOTICE_MGMT', 'C', 'manage_notice', '/manage/notice', 'view.manage_notice', NULL, NULL, 1, 0, '', 1, 1, 'system:notice:list', 'mdi:bell-ring', 9, 1, '站内通知管理', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (4400, 4004, '通知编辑', 'NOTICE_EDIT', 'F', '', '', '', NULL, NULL, 1, 0, '', 0, 1, 'system:notice:edit', '', 1, 1, '通知增改发', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (4005, 1, '帮助文档', 'HELP_DOC', 'C', 'manage_help-doc-view', '/manage/help-doc-view', 'view.manage_help-doc-view', NULL, NULL, 1, 0, '', 1, 1, '', 'mdi:book-open-page-variant', 10, 1, '全员文档浏览', NOW(), NOW(), 1, 1, 0, NULL);

-- 授权：超管全量
INSERT INTO `sys_role_menu` VALUES (1, 4000, NOW(), 1);
INSERT INTO `sys_role_menu` VALUES (1, 4001, NOW(), 1);
INSERT INTO `sys_role_menu` VALUES (1, 4100, NOW(), 1);
INSERT INTO `sys_role_menu` VALUES (1, 4002, NOW(), 1);
INSERT INTO `sys_role_menu` VALUES (1, 4200, NOW(), 1);
INSERT INTO `sys_role_menu` VALUES (1, 4003, NOW(), 1);
INSERT INTO `sys_role_menu` VALUES (1, 4300, NOW(), 1);
INSERT INTO `sys_role_menu` VALUES (1, 4004, NOW(), 1);
INSERT INTO `sys_role_menu` VALUES (1, 4400, NOW(), 1);
INSERT INTO `sys_role_menu` VALUES (1, 4005, NOW(), 1);

-- 单号取号留痕（trace_flag 开关控制是否落库，2026-11-12）
CREATE TABLE `sys_serial_number_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `business_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '业务名称',
  `serial_number` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '完整单号',
  `user_id` bigint DEFAULT NULL COMMENT '取号人(服务调用可为空)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '取号时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`),
  KEY `idx_business` (`business_name`),
  KEY `idx_serial` (`serial_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='单号取号留痕';

-- ============================================================
-- 等保配置集中化 + datatracer（2026-11-14）：sys_password_log / sys_data_tracer / 等保配置页
-- ============================================================

CREATE TABLE `sys_password_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `old_hash` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '旧密码哈希(BCrypt)',
  `new_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '新密码哈希(BCrypt)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='密码修改历史(哈希,防重复使用)';
CREATE TABLE `sys_data_tracer` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `data_id` bigint NOT NULL COMMENT '业务数据ID',
  `type` int NOT NULL COMMENT '业务类型(枚举: 1用户)',
  `content` text COLLATE utf8mb4_unicode_ci COMMENT '变更内容(diff 文本, <br/> 分隔)',
  `diff_old` text COLLATE utf8mb4_unicode_ci COMMENT '变更前快照',
  `diff_new` text COLLATE utf8mb4_unicode_ci COMMENT '变更后快照',
  `user_id` bigint DEFAULT NULL COMMENT '操作人ID',
  `user_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '操作人用户名',
  `ip` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '操作IP',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`),
  KEY `idx_data` (`data_id`,`type`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='字段级数据变动记录';

-- 等保配置键（3 个新增）
INSERT INTO `sys_config` VALUES (9002, '会话无操作冻结(分钟)', 'sys.security.activeTimeoutMinutes', '-1', 'Y', '-1 不限制; N 分钟无操作冻结会话', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (9003, '双因子登录开关', 'sys.security.twoFactorEnabled', '0', 'Y', '预留项:需邮件/短信验证通道', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_config` VALUES (9004, '近N次密码不可重复', 'sys.password.notAllowRepeatTimes', '3', 'Y', '改密时与最近N条历史哈希比对', NOW(), NOW(), 1, 1, 0, NULL);

-- 菜单：等保配置 4500+4600 / 数据轨迹按钮 4700
INSERT INTO `sys_menu` VALUES (4500, 1, '等保配置', 'LEVEL3_PROTECT', 'C', 'manage_level3', '/manage/level3', 'view.manage_level3', NULL, NULL, 1, 0, '', 1, 1, 'system:level3:list', 'mdi:security', 11, 1, '三级等保安全配置', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (4600, 4500, '等保配置编辑', 'LEVEL3_EDIT', 'F', '', '', '', NULL, NULL, 1, 0, '', 0, 1, 'system:level3:edit', '', 1, 1, '等保参数保存', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_menu` VALUES (4700, 100, '数据轨迹查询', 'DATA_TRACER', 'F', '', '', '', NULL, NULL, 1, 0, '', 0, 1, 'system:dataTracer:list', '', 5, 1, '查看用户字段级变更轨迹', NOW(), NOW(), 1, 1, 0, NULL);
INSERT INTO `sys_role_menu` VALUES (1, 4500, NOW(), 1);
INSERT INTO `sys_role_menu` VALUES (1, 4600, NOW(), 1);
INSERT INTO `sys_role_menu` VALUES (1, 4700, NOW(), 1);
