import request from './request'

export interface OrderPublishDTO {
  shipperId?: number
  startAddress: string
  endAddress: string
  goodsName: string
  goodsWeight: number
  freightPrice: number
  orderType: number
}

export interface Order {
  id: number
  orderNo: string
  shipperId: number
  driverId?: number
  vehicleId?: number
  startAddress: string
  endAddress: string
  goodsName: string
  goodsWeight: number
  freightPrice: number
  orderType: number
  status: number
  createTime: string
  updateTime: string
}

export const publishOrder = (data: OrderPublishDTO) => {
  return request({
    url: '/order/publish',
    method: 'post',
    data
  })
}

export interface OrderListParams {
  page: number
  size: number
  shipperId?: number
  driverId?: number
  status?: number
}

export const getOrderList = (params: OrderListParams) => {
  return request({
    url: '/order/list',
    method: 'get',
    params
  })
}

export const acceptOrder = (data: { orderId: number, driverId: number, vehicleId: number }) => {
  return request({
    url: '/order/accept',
    method: 'post',
    data
  })
}

export interface OrderOperationDTO {
  orderId: number
  driverId?: number
  shipperId?: number
  vehicleId?: number
  remark?: string
}

export const loadOrder = (data: OrderOperationDTO) => {
  return request({
    url: '/order/load',
    method: 'post',
    data
  })
}

export const arriveOrder = (data: OrderOperationDTO) => {
  return request({
    url: '/order/arrive',
    method: 'post',
    data
  })
}

export const payOrder = (data: OrderOperationDTO) => {
  return request({
    url: '/order/pay',
    method: 'post',
    data
  })
}
