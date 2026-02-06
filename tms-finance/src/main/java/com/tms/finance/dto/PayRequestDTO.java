package com.tms.finance.dto;

import java.math.BigDecimal;

public class PayRequestDTO {
    private Long orderId;
    private BigDecimal amount;
    private String subject; // 订单标题

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
}
