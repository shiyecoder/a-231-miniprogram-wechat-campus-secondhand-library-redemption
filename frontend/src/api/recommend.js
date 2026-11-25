import request from '../utils/request'

export function getRecommendList(params) {
  return request({ url: '/recommendBook/list', method: 'get', params })
}

export function addRecommend(data) {
  return request({ url: '/recommendBook/add', method: 'post', data })
}

export function updateRecommend(data) {
  return request({ url: '/recommendBook/update', method: 'put', data })
}

export function deleteRecommend(id) {
  return request({ url: `/recommendBook/delete/${id}`, method: 'delete' })
}
