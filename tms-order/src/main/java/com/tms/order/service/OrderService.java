package com.tms.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tms.order.dto.OrderAcceptDTO;
import com.tms.order.dto.OrderPublishDTO;
import com.tms.order.entity.Order;

public interface OrderService extends IService<Order> {
    void publishOrder(OrderPublishDTO dto);
    void acceptOrder(OrderAcceptDTO dto);
    
    /**
     * 司机确认装货
     * @param orderId 订单ID
     * @param driverId 司机ID
     */
    void loadOrder(Long orderId, Long driverId);

    /**
     * 司机确认送达
     * @param orderId 订单ID
     * @param driverId 司机ID
     */
    void arriveOrder(Long orderId, Long driverId);

    /**
     * 货主确认并支付
     * @param orderId 订单ID
     * @param shipperId 货主ID
     */
    void payOrder(Long orderId, Long shipperId);
}
