package com.tms.order.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tms.common.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Import;
import com.tms.order.TestTmsOrderApplication;
import com.tms.order.dto.OrderPublishDTO;
import com.tms.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = OrderController.class, properties = {
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@ContextConfiguration(classes = TestTmsOrderApplication.class)
@Import(GlobalExceptionHandler.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testPublish_Success() throws Exception {
        OrderPublishDTO dto = new OrderPublishDTO();
        dto.setStartAddress("Beijing");
        dto.setEndAddress("Shanghai");
        dto.setGoodsName("Steel");
        dto.setGoodsWeight(new BigDecimal("100.0"));
        dto.setFreightPrice(new BigDecimal("5000"));
        dto.setShipperId(1L);

        doNothing().when(orderService).publishOrder(any(OrderPublishDTO.class));

        mockMvc.perform(post("/order/publish")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPublish_Fail() throws Exception {
        OrderPublishDTO dto = new OrderPublishDTO();
        // missing fields or invalid logic that service rejects
        
        doThrow(new RuntimeException("发布失败")).when(orderService).publishOrder(any(OrderPublishDTO.class));

        mockMvc.perform(post("/order/publish")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("发布失败"));
    }
}
