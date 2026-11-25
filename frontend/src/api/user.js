import request from '../utils/request'

export function getUserList(params) {
  return request({ url: '/user/list', method: 'get', params })
}

export function updateUser(data) {
  return request({ url: '/user/update', method: 'put', data })
}

export function uploadAvatar(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({ url: '/user/avatar', method: 'post', data: formData, headers: { 'Content-Type': 'multipart/form-data' } })
}

export function updateAvatar(data) {
  return request({ url: '/user/update', method: 'put', data })
}

export function adjustPoints(data) {
  return request({ url: '/user/adjustPoints', method: 'post', data })
}
