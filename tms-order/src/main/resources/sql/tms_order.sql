CREATE TABLE IF NOT EXISTS `t_order` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` varchar(64) NOT NULL COMMENT '订单号',
  `start_address` varchar(255) DEFAULT NULL COMMENT '发货地址',
  `end_address` varchar(255) DEFAULT NULL COMMENT '收货地址',
  `goods_name` varchar(100) DEFAULT NULL COMMENT '货物名称',
  `goods_weight` decimal(10,2) DEFAULT NULL COMMENT '货物重量(吨)',
  `freight_price` decimal(10,2) DEFAULT NULL COMMENT '运费(元)',
  `order_type` int(11) DEFAULT '1' COMMENT '订单类型 1:普通 2:加急',
  `status` int(11) DEFAULT '0' COMMENT '状态 0:待接单 1:已接单 2:已完成',
  `shipper_id` bigint(20) DEFAULT NULL COMMENT '货主ID',
  `driver_id` bigint(20) DEFAULT NULL COMMENT '司机ID',
  `vehicle_id` bigint(20) DEFAULT NULL COMMENT '车辆ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';
