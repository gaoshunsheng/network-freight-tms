package com.tms.order.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderPublishDTO {
    private String startAddress;
    private String endAddress;
    private String goodsName;
    private BigDecimal goodsWeight;
    private BigDecimal freightPrice;
    private Integer orderType;
    private Long shipperId;

    public String getStartAddress() { return startAddress; }
    public void setStartAddress(String startAddress) { this.startAddress = startAddress; }
    public String getEndAddress() { return endAddress; }
    public void setEndAddress(String endAddress) { this.endAddress = endAddress; }
    public String getGoodsName() { return goodsName; }
    public void setGoodsName(String goodsName) { this.goodsName = goodsName; }
    public BigDecimal getGoodsWeight() { return goodsWeight; }
    public void setGoodsWeight(BigDecimal goodsWeight) { this.goodsWeight = goodsWeight; }
    public BigDecimal getFreightPrice() { return freightPrice; }
    public void setFreightPrice(BigDecimal freightPrice) { this.freightPrice = freightPrice; }
    public Integer getOrderType() { return orderType; }
    public void setOrderType(Integer orderType) { this.orderType = orderType; }
    public Long getShipperId() { return shipperId; }
    public void setShipperId(Long shipperId) { this.shipperId = shipperId; }
}
