import request from '../utils/request'

export function getMenuTree() {
  return request({ url: '/menu/tree', method: 'get' })
}

export function getUserMenuTree() {
  return request({ url: '/menu/userTree', method: 'get' })
}

export function getRoleMenuIds(roleId) {
  return request({ url: `/menu/roleMenuIds/${roleId}`, method: 'get' })
}

export function assignMenus(data) {
  return request({ url: '/menu/assign', method: 'post', data })
}

export function getAssignMenuTree() {
  return request({ url: '/menu/assignTree', method: 'get' })
}
