import request from '../utils/request'

export function getRoleList(params) {
  return request({ url: '/role/list', method: 'get', params })
}

export function addRole(data) {
  return request({ url: '/role/add', method: 'post', data })
}

export function updateRole(data) {
  return request({ url: '/role/update', method: 'put', data })
}

export function deleteRole(id) {
  return request({ url: `/role/delete/${id}`, method: 'delete' })
}

export function assignRole(data) {
  return request({ url: '/role/assign', method: 'post', data })
}

export function getAllRoles() {
  return request({ url: '/role/all', method: 'get' })
}
