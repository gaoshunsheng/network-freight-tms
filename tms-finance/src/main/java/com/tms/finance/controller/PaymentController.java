package com.tms.finance.controller;

import com.tms.common.core.Result;
import com.tms.finance.dto.PayRequestDTO;
import com.tms.finance.service.IPaymentService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private IPaymentService paymentService;

    @PostMapping("/alipay/pay")
    public Result<String> alipay(@RequestBody PayRequestDTO dto) {
        // 返回 HTML 表单，前端可以直接渲染跳转
        return Result.ok(paymentService.alipay(dto));
    }

    @PostMapping("/alipay/notify")
    public String notify(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }
        
        log.info("收到支付宝回调: {}", params);
        return paymentService.handleAlipayNotify(params);
    }
}
