import request from '../utils/request'

export function getActivityList(params) {
  return request({ url: '/pointsActivity/list', method: 'get', params })
}

export function addActivity(data) {
  return request({ url: '/pointsActivity/add', method: 'post', data })
}

export function updateActivity(data) {
  return request({ url: '/pointsActivity/update', method: 'put', data })
}

export function deleteActivity(id) {
  return request({ url: `/pointsActivity/delete/${id}`, method: 'delete' })
}
