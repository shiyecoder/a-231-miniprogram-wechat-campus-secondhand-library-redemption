import request from '../utils/request'

export function getCampusAuthList(params) {
  return request({ url: '/campusAuth/list', method: 'get', params })
}

export function submitAuth(data) {
  return request({ url: '/campusAuth/submit', method: 'post', data })
}

export function reviewAuth(data) {
  return request({ url: '/campusAuth/review', method: 'put', data })
}
