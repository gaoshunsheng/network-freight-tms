package com.tms.finance.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tms.finance.client.OrderFeignClient;
import com.tms.finance.config.AlipayConfig;
import com.tms.finance.dto.PayRequestDTO;
import com.tms.finance.entity.PaymentRecord;
import com.tms.finance.mapper.PaymentRecordMapper;
import com.tms.finance.service.IPaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord> implements IPaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    @Autowired
    private AlipayConfig alipayConfig;
    
    @Autowired
    private OrderFeignClient orderFeignClient;

    private AlipayClient alipayClient;

    @PostConstruct
    public void init() {
        alipayClient = new DefaultAlipayClient(
                alipayConfig.getGatewayUrl(),
                alipayConfig.getAppId(),
                alipayConfig.getMerchantPrivateKey(),
                alipayConfig.getFormat(),
                alipayConfig.getCharset(),
                alipayConfig.getAlipayPublicKey(),
                alipayConfig.getSignType()
        );
    }

    @Override
    public String alipay(PayRequestDTO dto) {
        // 1. 创建支付记录
        PaymentRecord record = new PaymentRecord();
        String payNo = "P" + IdUtil.getSnowflakeNextIdStr();
        record.setPayNo(payNo);
        record.setOrderId(dto.getOrderId());
        record.setOrderType(1); // 运费
        record.setAmount(dto.getAmount());
        record.setPayChannel(1); // 支付宝
        record.setStatus(0); // 待支付
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        this.save(record);

        // 2. 调用支付宝 SDK
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setNotifyUrl(alipayConfig.getNotifyUrl());
        request.setReturnUrl(alipayConfig.getReturnUrl());
        
        // 业务参数
        String bizContent = "{" +
                "\"out_trade_no\":\"" + payNo + "\"," +
                "\"total_amount\":\"" + dto.getAmount() + "\"," +
                "\"subject\":\"" + dto.getSubject() + "\"," +
                "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"" +
                "}";
        request.setBizContent(bizContent);

        try {
            return alipayClient.pageExecute(request).getBody();
        } catch (AlipayApiException e) {
            log.error("支付宝调用失败", e);
            throw new RuntimeException("支付发起失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String handleAlipayNotify(Map<String, String> params) {
        try {
            // 1. 验签
            boolean signVerified = AlipaySignature.rsaCheckV1(
                    params,
                    alipayConfig.getAlipayPublicKey(),
                    alipayConfig.getCharset(),
                    alipayConfig.getSignType()
            );

            if (!signVerified) {
                log.error("支付宝验签失败");
                return "failure";
            }

            // 2. 校验业务参数
            String tradeStatus = params.get("trade_status");
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                String outTradeNo = params.get("out_trade_no");
                String tradeNo = params.get("trade_no");
                
                PaymentRecord record = this.getOne(new LambdaQueryWrapper<PaymentRecord>()
                        .eq(PaymentRecord::getPayNo, outTradeNo));
                
                if (record != null && record.getStatus() == 0) {
                    record.setStatus(1); // 支付成功
                    record.setTradeNo(tradeNo);
                    record.setPayTime(LocalDateTime.now());
                    record.setUpdateTime(LocalDateTime.now());
                    this.updateById(record);
                    
                    // 3. 回调订单服务更新状态
                    try {
                        orderFeignClient.updatePayStatus(record.getOrderId(), 1);
                    } catch (Exception e) {
                        log.error("回调订单服务失败", e);
                        // 记录补偿日志或发送MQ重试
                    }
                }
            }
            
            return "success";
        } catch (AlipayApiException e) {
            log.error("支付宝回调处理异常", e);
            return "failure";
        }
    }
}
