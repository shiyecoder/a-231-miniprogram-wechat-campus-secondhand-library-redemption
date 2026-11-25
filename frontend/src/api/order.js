import request from '../utils/request'

export function getOrderList(params) {
  return request({ url: '/order/list', method: 'get', params })
}

export function createOrder(data) {
  return request({ url: '/order/create', method: 'post', data })
}

export function approveOrder(id) {
  return request({ url: `/order/approve/${id}`, method: 'put' })
}

export function rejectOrder(id, reason) {
  return request({ url: `/order/reject/${id}`, method: 'put', data: { reason } })
}

export function completeOrder(id) {
  return request({ url: `/order/complete/${id}`, method: 'put' })
}

export function cancelOrder(id, reason) {
  return request({ url: `/order/cancel/${id}`, method: 'put', data: { reason: reason || '管理员取消' } })
}

export function getOrderDetail(id) {
  return request({ url: `/order/${id}`, method: 'get' })
}

export function getOrderLogs(orderId) {
  return request({ url: `/order/logs/${orderId}`, method: 'get' })
}

export function forceCancelOrder(id, reason) {
  return request({ url: `/order/forceCancel/${id}`, method: 'put', data: { reason } })
}

export function forceCompleteOrder(id) {
  return request({ url: `/order/forceComplete/${id}`, method: 'put' })
}
