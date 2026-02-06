package com.tms.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tms.order.entity.Waybill;
import com.tms.order.mapper.WaybillMapper;
import com.tms.order.service.IWaybillService;
import org.springframework.stereotype.Service;

@Service
public class WaybillServiceImpl extends ServiceImpl<WaybillMapper, Waybill> implements IWaybillService {
}
