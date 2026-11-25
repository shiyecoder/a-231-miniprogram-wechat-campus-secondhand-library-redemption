import request from '../utils/request'

export function getCategoryList(params) {
  return request({ url: '/bookCategory/list', method: 'get', params })
}

export function addCategory(data) {
  return request({ url: '/bookCategory/add', method: 'post', data })
}

export function updateCategory(data) {
  return request({ url: '/bookCategory/update', method: 'put', data })
}

export function deleteCategory(id) {
  return request({ url: `/bookCategory/delete/${id}`, method: 'delete' })
}

export function getAllCategories() {
  return request({ url: '/bookCategory/all', method: 'get' })
}
