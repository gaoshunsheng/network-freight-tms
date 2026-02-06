package com.tms.order.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tms.common.core.Result;
import com.tms.order.dto.OrderAcceptDTO;
import com.tms.order.dto.OrderOperationDTO;
import com.tms.order.dto.OrderPublishDTO;
import com.tms.order.entity.Order;
import com.tms.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
@Tag(name = "Order Controller", description = "订单管理接口")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/publish")
    @Operation(summary = "发布货源", description = "货主发布新的货源订单")
    public Result<?> publish(@RequestBody OrderPublishDTO dto) {
        orderService.publishOrder(dto);
        return Result.ok();
    }

    @GetMapping("/list")
    @Operation(summary = "获取订单列表", description = "分页获取订单列表，支持按角色和状态过滤")
    public Result<Page<Order>> list(@RequestParam(name = "page", defaultValue = "1") Integer page,
                                    @RequestParam(name = "size", defaultValue = "10") Integer size,
                                    @RequestParam(name = "shipperId", required = false) Long shipperId,
                                    @RequestParam(name = "driverId", required = false) Long driverId,
                                    @RequestParam(name = "status", required = false) Integer status) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        if (shipperId != null) {
            queryWrapper.eq(Order::getShipperId, shipperId);
        }
        if (driverId != null) {
            queryWrapper.eq(Order::getDriverId, driverId);
        }
        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        }
        // Order by create time desc
        queryWrapper.orderByDesc(Order::getCreateTime);
        
        Page<Order> orderPage = orderService.page(new Page<>(page, size), queryWrapper);
        return Result.ok(orderPage);
    }

    @PostMapping("/accept")
    @Operation(summary = "司机接单", description = "司机抢单接口")
    public Result<?> accept(@RequestBody OrderAcceptDTO dto) {
        orderService.acceptOrder(dto);
        return Result.ok();
    }

    @PostMapping("/load")
    @Operation(summary = "确认装货", description = "司机确认装货，订单状态变为运输中")
    public Result<?> load(@RequestBody OrderOperationDTO dto) {
        orderService.loadOrder(dto.getOrderId(), dto.getDriverId());
        return Result.ok();
    }

    @PostMapping("/arrive")
    @Operation(summary = "确认送达", description = "司机确认送达，订单状态变为已送达/待支付")
    public Result<?> arrive(@RequestBody OrderOperationDTO dto) {
        orderService.arriveOrder(dto.getOrderId(), dto.getDriverId());
        return Result.ok();
    }

    @PostMapping("/pay")
    @Operation(summary = "支付运费", description = "货主支付运费，订单状态变为已完成")
    public Result<?> pay(@RequestBody OrderOperationDTO dto) {
        // We reuse OrderOperationDTO, interpreting driverId as shipperId for this call if needed, 
        // OR we should update DTO. For simplicity, let's assume DTO can hold shipperId or we just use driverId field as userId.
        // Better: Update OrderOperationDTO to have userId or generic id.
        // Let's check DTO first.
        // Actually, let's just add a dedicated DTO or use map if lazy, but sticking to strong types is better.
        // Let's assume we pass shipperId in driverId field for now or add shipperId to DTO.
        // To be clean, I will add shipperId to OrderOperationDTO.
        orderService.payOrder(dto.getOrderId(), dto.getShipperId());
        return Result.ok();
    }
}
