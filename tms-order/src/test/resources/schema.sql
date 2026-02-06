DROP TABLE IF EXISTS `t_order`;
CREATE TABLE `t_order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(64) DEFAULT NULL COMMENT '订单号',
  `start_address` varchar(255) DEFAULT NULL COMMENT '发货地',
  `end_address` varchar(255) DEFAULT NULL COMMENT '目的地',
  `goods_name` varchar(64) DEFAULT NULL COMMENT '货物名称',
  `goods_weight` decimal(10,2) DEFAULT NULL COMMENT '货物重量',
  `freight_price` decimal(10,2) DEFAULT NULL COMMENT '运费',
  `order_type` int DEFAULT NULL COMMENT '订单类型 1:普通 2:加急',
  `status` int DEFAULT '0' COMMENT '状态 0:待接单 1:已接单 2:运输中 3:已送达 4:已完成',
  `shipper_id` bigint DEFAULT NULL COMMENT '货主ID',
  `driver_id` bigint DEFAULT NULL COMMENT '司机ID',
  `vehicle_id` bigint DEFAULT NULL COMMENT '车辆ID',
  `pay_status` int DEFAULT '0' COMMENT '支付状态 0:未支付 1:已支付',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
);
