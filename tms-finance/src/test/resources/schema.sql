DROP TABLE IF EXISTS `t_payment_record`;
CREATE TABLE `t_payment_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `pay_no` varchar(64) DEFAULT NULL COMMENT '支付流水号',
  `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  `order_type` int DEFAULT NULL COMMENT '订单类型',
  `amount` decimal(10,2) DEFAULT NULL COMMENT '支付金额',
  `pay_channel` int DEFAULT NULL COMMENT '支付渠道 1:支付宝 2:微信',
  `trade_no` varchar(64) DEFAULT NULL COMMENT '第三方交易号',
  `status` int DEFAULT '0' COMMENT '状态 0:待支付 1:支付成功 2:支付失败',
  `pay_time` datetime DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
);
