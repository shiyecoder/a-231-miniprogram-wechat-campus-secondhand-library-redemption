import request from '../utils/request'

export function getNotificationList(params) {
  return request({ url: '/notification/list', method: 'get', params })
}

export function markRead(id) {
  return request({ url: `/notification/read/${id}`, method: 'put' })
}

export function markAllRead() {
  return request({ url: '/notification/readAll', method: 'put' })
}

export function getUnreadCount() {
  return request({ url: '/notification/unreadCount', method: 'get' })
}
