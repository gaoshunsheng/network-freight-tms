package com.tms.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tms.order.TestTmsOrderApplication;
import com.tms.order.dto.OrderAcceptDTO;
import com.tms.order.dto.OrderPublishDTO;
import com.tms.order.entity.Order;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = TestTmsOrderApplication.class)
@ActiveProfiles("test")
@ContextConfiguration(classes = TestTmsOrderApplication.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OrderLifecycleIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Test
    @org.junit.jupiter.api.Order(1)
    @Transactional // Rollback after test to keep clean state if needed, but for a flow we might want to keep it? 
    // Actually, if we do it in one method, we can see the flow. 
    // If we split into multiple methods, we rely on DB state persistence which is hard with @Transactional.
    // Let's do one big flow test method to ensure continuity without relying on test execution order side effects.
    void testFullOrderLifecycle() {
        // 1. Publish Order
        Long shipperId = 1001L;
        OrderPublishDTO publishDTO = new OrderPublishDTO();
        publishDTO.setStartAddress("Beijing");
        publishDTO.setEndAddress("Shanghai");
        publishDTO.setGoodsName("Electronics");
        publishDTO.setGoodsWeight(new BigDecimal("5.5"));
        publishDTO.setFreightPrice(new BigDecimal("2000.00"));
        publishDTO.setShipperId(shipperId);
        publishDTO.setOrderType(1);

        orderService.publishOrder(publishDTO);

        // Verify Published
        Order order = orderService.getOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getShipperId, shipperId)
                .orderByDesc(Order::getCreateTime)
                .last("LIMIT 1"));
        assertNotNull(order);
        assertEquals(0, order.getStatus(), "Status should be 0 (Pending)");
        Long orderId = order.getId();

        // 2. Driver Accepts Order
        Long driverId = 2001L;
        Long vehicleId = 3001L;
        OrderAcceptDTO acceptDTO = new OrderAcceptDTO();
        acceptDTO.setOrderId(orderId);
        acceptDTO.setDriverId(driverId);
        acceptDTO.setVehicleId(vehicleId);

        orderService.acceptOrder(acceptDTO);

        // Verify Accepted
        order = orderService.getById(orderId);
        assertEquals(1, order.getStatus(), "Status should be 1 (Accepted)");
        assertEquals(driverId, order.getDriverId());

        // 3. Driver Loads Cargo (Transporting)
        orderService.loadOrder(orderId, driverId);

        // Verify Transporting
        order = orderService.getById(orderId);
        assertEquals(2, order.getStatus(), "Status should be 2 (Transporting)");

        // 4. Driver Arrives (Delivered)
        orderService.arriveOrder(orderId, driverId);

        // Verify Arrived
        order = orderService.getById(orderId);
        assertEquals(3, order.getStatus(), "Status should be 3 (Arrived)");

        // 5. Shipper Pays
        orderService.payOrder(orderId, shipperId);

        // Verify Completed
        order = orderService.getById(orderId);
        assertEquals(4, order.getStatus(), "Status should be 4 (Completed)");
        assertEquals(1, order.getPayStatus(), "PayStatus should be 1 (Paid)");
    }
}
