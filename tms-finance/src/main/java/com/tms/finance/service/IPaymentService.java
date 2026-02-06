package com.tms.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tms.finance.dto.PayRequestDTO;
import com.tms.finance.entity.PaymentRecord;
import java.util.Map;

public interface IPaymentService extends IService<PaymentRecord> {
    /**
     * 发起支付宝支付
     * @param dto 支付参数
     * @return 支付宝表单HTML或支付链接
     */
    String alipay(PayRequestDTO dto);

    /**
     * 处理支付宝回调
     * @param params 回调参数
     * @return 结果
     */
    String handleAlipayNotify(Map<String, String> params);
}
