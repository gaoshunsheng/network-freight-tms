package com.tms.order.mapper;

import com.tms.order.TestTmsOrderApplication;
import com.tms.order.entity.Order;
import org.junit.jupiter.api.Test;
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
@Transactional
class OrderMapperTest {

    @Autowired
    private OrderMapper orderMapper;

    @Test
    void testInsertAndSelect() {
        Order order = new Order();
        order.setOrderNo("ORD20240101001");
        order.setStartAddress("Beijing");
        order.setEndAddress("Shanghai");
        order.setGoodsName("Steel");
        order.setGoodsWeight(new BigDecimal("100.0"));
        order.setFreightPrice(new BigDecimal("5000"));
        order.setStatus(0);
        order.setShipperId(1L);

        int rows = orderMapper.insert(order);
        assertEquals(1, rows);
        assertNotNull(order.getId());

        Order selectedOrder = orderMapper.selectById(order.getId());
        assertNotNull(selectedOrder);
        assertEquals("ORD20240101001", selectedOrder.getOrderNo());
    }
}
