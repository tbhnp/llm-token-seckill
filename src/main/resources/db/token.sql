SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `tb_token_sku`;
CREATE TABLE `tb_token_sku` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Token SKU ID',
  `name` varchar(128) NOT NULL COMMENT 'token package name',
  `description` varchar(512) DEFAULT NULL COMMENT 'token package description',
  `model_code` varchar(64) DEFAULT NULL COMMENT 'target model code',
  `token_amount` bigint(20) UNSIGNED NOT NULL COMMENT 'granted token amount',
  `valid_days` int(8) UNSIGNED DEFAULT NULL COMMENT 'valid days',
  `status` tinyint(2) UNSIGNED DEFAULT 1 COMMENT '1 enabled, 0 disabled',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='token sku';

DROP TABLE IF EXISTS `tb_model_price`;
CREATE TABLE `tb_model_price` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'primary key',
  `model_code` varchar(64) NOT NULL COMMENT 'model code',
  `input_token_price` bigint(20) UNSIGNED NOT NULL DEFAULT 0 COMMENT 'input token unit price',
  `output_token_price` bigint(20) UNSIGNED NOT NULL DEFAULT 0 COMMENT 'output token unit price',
  `status` tinyint(2) UNSIGNED DEFAULT 1 COMMENT '1 enabled, 0 disabled',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_model_code` (`model_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='model price config';

DROP TABLE IF EXISTS `tb_token_activity`;
CREATE TABLE `tb_token_activity` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'activity id',
  `sku_id` bigint(20) UNSIGNED NOT NULL COMMENT 'token sku id',
  `title` varchar(128) NOT NULL COMMENT 'activity title',
  `description` varchar(512) DEFAULT NULL COMMENT 'activity description',
  `status` varchar(32) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/READY/ONLINE/CLOSED',
  `begin_time` timestamp NULL DEFAULT NULL COMMENT 'begin time',
  `end_time` timestamp NULL DEFAULT NULL COMMENT 'end time',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`),
  KEY `idx_sku_id` (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='token activity';

DROP TABLE IF EXISTS `tb_token_seckill_sku`;
CREATE TABLE `tb_token_seckill_sku` (
  `sku_id` bigint(20) UNSIGNED NOT NULL COMMENT 'token sku id',
  `stock` int(8) NOT NULL COMMENT 'seckill stock',
  `begin_time` timestamp NULL DEFAULT NULL COMMENT 'begin time',
  `end_time` timestamp NULL DEFAULT NULL COMMENT 'end time',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='token seckill sku';

DROP TABLE IF EXISTS `tb_token_grant_order`;
CREATE TABLE `tb_token_grant_order` (
  `id` bigint(20) UNSIGNED NOT NULL COMMENT 'grant order id',
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT 'user id',
  `sku_id` bigint(20) UNSIGNED NOT NULL COMMENT 'token sku id',
  `token_amount` bigint(20) UNSIGNED NOT NULL COMMENT 'granted token amount',
  `status` varchar(32) NOT NULL COMMENT 'PROCESSING/SUCCESS/FAILED',
  `fail_reason` varchar(255) DEFAULT NULL COMMENT 'failure reason',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `finish_time` timestamp NULL DEFAULT NULL COMMENT 'finish time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_sku` (`user_id`, `sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='token grant order';

DROP TABLE IF EXISTS `tb_token_ledger`;
CREATE TABLE `tb_token_ledger` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'primary key',
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT 'user id',
  `order_id` bigint(20) UNSIGNED NOT NULL COMMENT 'grant order id',
  `sku_id` bigint(20) UNSIGNED NOT NULL COMMENT 'token sku id',
  `change_amount` bigint(20) NOT NULL COMMENT 'token change amount',
  `type` varchar(32) NOT NULL COMMENT 'ledger type',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='token ledger';

DROP TABLE IF EXISTS `tb_user_token_account`;
CREATE TABLE `tb_user_token_account` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'primary key',
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT 'user id',
  `available_tokens` bigint(20) UNSIGNED NOT NULL DEFAULT 0 COMMENT 'available tokens',
  `total_granted_tokens` bigint(20) UNSIGNED NOT NULL DEFAULT 0 COMMENT 'total granted tokens',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='user token account';

SET FOREIGN_KEY_CHECKS = 1;
