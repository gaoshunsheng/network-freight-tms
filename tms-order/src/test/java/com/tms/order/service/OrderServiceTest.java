package com.tms.order.service;

import com.tms.order.dto.OrderAcceptDTO;
import com.tms.order.dto.OrderPublishDTO;
import com.tms.order.entity.Order;
import com.tms.order.mapper.OrderMapper;
import com.tms.order.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceTest {

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(orderService, "baseMapper", orderMapper);
    }

    @Test
    void testPublishOrder_Success() {
        // Arrange
        OrderPublishDTO dto = new OrderPublishDTO();
        dto.setStartAddress("Beijing");
        dto.setEndAddress("Shanghai");
        dto.setGoodsName("Steel");
        dto.setGoodsWeight(new BigDecimal("100.0"));
        dto.setFreightPrice(new BigDecimal("5000"));
        dto.setShipperId(1L);

        when(orderMapper.insert(any(Order.class))).thenReturn(1);

        // Act
        assertDoesNotThrow(() -> orderService.publishOrder(dto));

        // Assert
        verify(orderMapper, times(1)).insert(any(Order.class));
    }

    @Test
    void testAcceptOrder_Success() {
        // Arrange
        OrderAcceptDTO dto = new OrderAcceptDTO();
        dto.setOrderId(100L);
        dto.setDriverId(200L);
        dto.setVehicleId(300L);

        Order order = new Order();
        order.setId(100L);
        order.setStatus(0); // Pending

        when(orderMapper.selectById(100L)).thenReturn(order);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        // Act
        orderService.acceptOrder(dto);

        // Assert
        assertEquals(1, order.getStatus());
        assertEquals(200L, order.getDriverId());
        verify(orderMapper, times(1)).updateById(any(Order.class));
    }

    @Test
    void testAcceptOrder_Fail_WrongStatus() {
        // Arrange
        OrderAcceptDTO dto = new OrderAcceptDTO();
        dto.setOrderId(100L);

        Order order = new Order();
        order.setId(100L);
        order.setStatus(1); // Already accepted

        when(orderMapper.selectById(100L)).thenReturn(order);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.acceptOrder(dto));
        assertEquals("订单已被抢或不可接单", ex.getMessage());
        verify(orderMapper, never()).updateById(any(Order.class));
    }

    @Test
    void testLoadOrder_Success() {
        // Arrange
        Long orderId = 100L;
        Long driverId = 200L;

        Order order = new Order();
        order.setId(orderId);
        order.setDriverId(driverId);
        order.setStatus(1); // Accepted

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        // Act
        orderService.loadOrder(orderId, driverId);

        // Assert
        assertEquals(2, order.getStatus()); // Transporting
        verify(orderMapper, times(1)).updateById(any(Order.class));
    }

    @Test
    void testLoadOrder_Fail_WrongDriver() {
        // Arrange
        Long orderId = 100L;
        Long driverId = 200L;
        Long otherDriverId = 300L;

        Order order = new Order();
        order.setId(orderId);
        order.setDriverId(otherDriverId);
        order.setStatus(1);

        when(orderMapper.selectById(orderId)).thenReturn(order);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.loadOrder(orderId, driverId));
        assertEquals("无权操作此订单", ex.getMessage());
    }

    @Test
    void testArriveOrder_Success() {
        // Arrange
        Long orderId = 100L;
        Long driverId = 200L;

        Order order = new Order();
        order.setId(orderId);
        order.setDriverId(driverId);
        order.setStatus(2); // Transporting

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        // Act
        orderService.arriveOrder(orderId, driverId);

        // Assert
        assertEquals(3, order.getStatus()); // Arrived
        verify(orderMapper, times(1)).updateById(any(Order.class));
    }

    @Test
    void testPayOrder_Success() {
        // Arrange
        Long orderId = 100L;
        Long shipperId = 1L;

        Order order = new Order();
        order.setId(orderId);
        order.setShipperId(shipperId);
        order.setStatus(3); // Arrived

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        // Act
        orderService.payOrder(orderId, shipperId);

        // Assert
        assertEquals(4, order.getStatus()); // Completed
        assertEquals(1, order.getPayStatus()); // Paid
        verify(orderMapper, times(1)).updateById(any(Order.class));
    }
}
