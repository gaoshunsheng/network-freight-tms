package com.tms.finance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tms.common.exception.GlobalExceptionHandler;
import com.tms.finance.TestTmsFinanceApplication;
import com.tms.finance.dto.PayRequestDTO;
import com.tms.finance.service.IPaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PaymentController.class, properties = {
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@ContextConfiguration(classes = TestTmsFinanceApplication.class)
@Import(GlobalExceptionHandler.class)
class FinanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IPaymentService paymentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testAlipay_Success() throws Exception {
        PayRequestDTO dto = new PayRequestDTO();
        dto.setOrderId(100L);
        dto.setAmount(new BigDecimal("100.00"));
        dto.setSubject("Test Order");

        when(paymentService.alipay(any(PayRequestDTO.class))).thenReturn("<form>...</form>");

        mockMvc.perform(post("/payment/alipay/pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("<form>...</form>"));
    }

    @Test
    void testNotify_Success() throws Exception {
        // Mock service response for notify
        when(paymentService.handleAlipayNotify(any())).thenReturn("success");

        mockMvc.perform(post("/payment/alipay/notify")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("trade_status", "TRADE_SUCCESS")
                .param("out_trade_no", "100")
                .param("total_amount", "100.00"))
                .andExpect(status().isOk())
                .andExpect(content().string("success"));
    }
}
