package com.tms.order.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tms.order.dto.OrderAcceptDTO;
import com.tms.order.dto.OrderPublishDTO;
import com.tms.order.entity.Order;
import com.tms.order.mapper.OrderMapper;
import com.tms.order.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishOrder(OrderPublishDTO dto) {
        Order order = new Order();
        order.setOrderNo(IdUtil.getSnowflakeNextIdStr());
        order.setStartAddress(dto.getStartAddress());
        order.setEndAddress(dto.getEndAddress());
        order.setGoodsName(dto.getGoodsName());
        order.setGoodsWeight(dto.getGoodsWeight());
        order.setFreightPrice(dto.getFreightPrice());
        order.setOrderType(dto.getOrderType());
        order.setShipperId(dto.getShipperId());
        order.setStatus(0); // Pending
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        this.save(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void loadOrder(Long orderId, Long driverId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getDriverId().equals(driverId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() != 1) { // 1:已接单
            throw new RuntimeException("订单状态不正确，无法装货");
        }
        
        order.setStatus(2); // 2:运输中
        order.setUpdateTime(LocalDateTime.now());
        
        boolean success = this.updateById(order);
        if (!success) {
            throw new RuntimeException("确认装货失败，请重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void arriveOrder(Long orderId, Long driverId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getDriverId().equals(driverId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() != 2) { // 2:运输中
            throw new RuntimeException("订单状态不正确，无法确认送达");
        }
        
        order.setStatus(3); // 3:已完成 (暂定送达即完成，后续可加签收)
        order.setUpdateTime(LocalDateTime.now());
        
        boolean success = this.updateById(order);
        if (!success) {
            throw new RuntimeException("确认送达失败，请重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long orderId, Long shipperId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getShipperId().equals(shipperId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() != 3) { // 3: 已送达/待支付
            throw new RuntimeException("订单状态不正确，无法支付");
        }
        
        // Mock payment logic here
        // In real world, we would call Payment Service
        
        order.setStatus(4); // 4: Completed
        order.setPayStatus(1); // 1: Paid
        order.setUpdateTime(LocalDateTime.now());
        
        boolean success = this.updateById(order);
        if (!success) {
            throw new RuntimeException("支付失败，请重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptOrder(OrderAcceptDTO dto) {
        Order order = this.getById(dto.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单已被抢或不可接单");
        }
        
        order.setDriverId(dto.getDriverId());
        order.setVehicleId(dto.getVehicleId());
        order.setStatus(1); // Accepted
        order.setUpdateTime(LocalDateTime.now());
        
        boolean success = this.updateById(order);
        if (!success) {
            throw new RuntimeException("抢单失败，请重试");
        }
    }
}
