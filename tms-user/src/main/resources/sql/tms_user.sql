/*
 Navicat Premium Data Transfer

 Source Server         : LocalHost
 Source Server Type    : MySQL
 Source Server Version : 80033
 Source Host           : localhost:3306
 Source Schema         : tms_user

 Target Server Type    : MySQL
 Target Server Version : 80033
 File Encoding         : 65001

 Date: 05/02/2026 10:00:00
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for t_user
-- ----------------------------
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `mobile` varchar(20) NOT NULL COMMENT '手机号',
  `password` varchar(100) DEFAULT NULL COMMENT '密码',
  `user_type` int(2) NOT NULL COMMENT '用户类型 1:货主 2:车队长 3:司机',
  `status` int(2) DEFAULT '1' COMMENT '状态 1:正常 0:禁用',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_mobile` (`mobile`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- Table structure for t_driver_info
-- ----------------------------
DROP TABLE IF EXISTS `t_driver_info`;
CREATE TABLE `t_driver_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '关联用户ID',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `id_card` varchar(20) DEFAULT NULL COMMENT '身份证号',
  `qualification_cert` varchar(50) DEFAULT NULL COMMENT '从业资格证号',
  `id_card_front_img` varchar(255) DEFAULT NULL COMMENT '身份证正面',
  `id_card_back_img` varchar(255) DEFAULT NULL COMMENT '身份证背面',
  `driver_license_img` varchar(255) DEFAULT NULL COMMENT '驾驶证图片',
  `qualification_img` varchar(255) DEFAULT NULL COMMENT '从业资格证图片',
  `auth_status` int(2) DEFAULT '0' COMMENT '认证状态 0:未认证 1:审核中 2:已认证 3:认证失败',
  `zjxl_check_status` int(2) DEFAULT '0' COMMENT '中交兴路核验状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='司机信息表';

-- ----------------------------
-- Table structure for t_vehicle
-- ----------------------------
DROP TABLE IF EXISTS `t_vehicle`;
CREATE TABLE `t_vehicle` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `plate_number` varchar(20) NOT NULL COMMENT '车牌号',
  `vehicle_type` varchar(20) DEFAULT NULL COMMENT '车辆类型',
  `vehicle_length` decimal(4,1) DEFAULT NULL COMMENT '车长(米)',
  `load_weight` decimal(10,2) DEFAULT NULL COMMENT '核定载重(吨)',
  `road_transport_cert` varchar(50) DEFAULT NULL COMMENT '道路运输证号',
  `vehicle_license_img` varchar(255) DEFAULT NULL COMMENT '行驶证图片',
  `transport_cert_img` varchar(255) DEFAULT NULL COMMENT '道路运输证图片',
  `auth_status` int(2) DEFAULT '0' COMMENT '认证状态',
  `owner_id` bigint(20) DEFAULT NULL COMMENT '车主/所属车队ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plate` (`plate_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆信息表';

SET FOREIGN_KEY_CHECKS = 1;
