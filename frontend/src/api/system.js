import request from '../utils/request'

export function getSystemLogList(params) {
  return request({ url: '/systemLog/list', method: 'get', params })
}

export function getHelpList(params) {
  return request({ url: '/help/list', method: 'get', params })
}

export function addHelp(data) {
  return request({ url: '/help/add', method: 'post', data })
}

export function updateHelp(data) {
  return request({ url: '/help/update', method: 'put', data })
}

export function deleteHelp(id) {
  return request({ url: `/help/delete/${id}`, method: 'delete' })
}
