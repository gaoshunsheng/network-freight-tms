package com.tms.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "订单操作参数")
public class OrderOperationDTO {
    /**
     * 订单ID
     */
    @Schema(description = "订单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long orderId;

    /**
     * 司机ID
     */
    @Schema(description = "司机ID")
    private Long driverId;
    
    /**
     * 货主ID
     */
    @Schema(description = "货主ID")
    private Long shipperId;

    /**
     * 车辆ID (可选)
     */
    @Schema(description = "车辆ID")
    private Long vehicleId;
    
    /**
     * 备注/凭证URL (可选)
     */
    @Schema(description = "备注或凭证URL")
    private String remark;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }

    public Long getShipperId() {
        return shipperId;
    }

    public void setShipperId(Long shipperId) {
        this.shipperId = shipperId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
