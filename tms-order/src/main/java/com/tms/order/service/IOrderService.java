package com.tms.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tms.order.dto.OrderPublishDTO;
import com.tms.order.entity.Order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface IOrderService extends IService<Order> {
    Long publish(OrderPublishDTO dto);
    
    /**
     * 司机接单
     * @param orderId 订单ID
     * @param driverId 司机ID
     * @param vehicleId 车辆ID
     * @return 运单ID
     */
    Long acceptOrder(Long orderId, Long driverId, Long vehicleId);

    /**
     * 分页查询待接单订单
     * @param page 分页参数
     * @return 订单列表
     */
    Page<Order> pageAvailableOrders(Page<Order> page);

    /**
     * 司机确认装货
     * @param orderId 订单ID
     * @param driverId 司机ID
     * @return 是否成功
     */
    Boolean loadOrder(Long orderId, Long driverId);

    /**
     * 司机确认送达
     * @param orderId 订单ID
     * @param driverId 司机ID
     * @return 是否成功
     */
    Boolean arriveOrder(Long orderId, Long driverId);

    /**
     * 更新订单支付状态
     * @param orderId 订单ID
     * @param payStatus 支付状态
     * @return 是否成功
     */
    Boolean updatePayStatus(Long orderId, Integer payStatus);
}
