package com.tms.finance.client;

import com.tms.common.core.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "tms-order")
public interface OrderFeignClient {

    /**
     * 更新订单支付状态
     * @param orderId 订单ID
     * @param status 支付状态 1:已支付
     * @return 结果
     */
    @PostMapping("/order/internal/updatePayStatus")
    Result<Boolean> updatePayStatus(@RequestParam("orderId") Long orderId, @RequestParam("status") Integer status);
}
