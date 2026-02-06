SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for t_payment_record
-- ----------------------------
DROP TABLE IF EXISTS `t_payment_record`;
CREATE TABLE `t_payment_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `pay_no` varchar(32) NOT NULL COMMENT '支付流水号',
  `order_id` bigint(20) NOT NULL COMMENT '业务订单ID',
  `order_type` int(2) NOT NULL COMMENT '业务类型 1:运费支付',
  `amount` decimal(10,2) NOT NULL COMMENT '支付金额',
  `pay_channel` int(2) DEFAULT '1' COMMENT '支付渠道 1:支付宝 2:微信',
  `trade_no` varchar(64) DEFAULT NULL COMMENT '第三方交易号',
  `status` int(2) DEFAULT '0' COMMENT '状态 0:待支付 1:支付成功 2:支付失败',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pay_no` (`pay_no`),
  UNIQUE KEY `uk_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

SET FOREIGN_KEY_CHECKS = 1;
