import request from '../utils/request'

export function getBookList(params) {
  return request({ url: '/book/list', method: 'get', params })
}

export function publishBook(data) {
  return request({ url: '/book/publish', method: 'post', data })
}

export function reviewBook(data) {
  return request({ url: '/book/review', method: 'put', data })
}

export function takeDownBook(id) {
  return request({ url: `/book/takeDown/${id}`, method: 'put' })
}

export function putOnShelf(id) {
  return request({ url: `/book/putOnShelf/${id}`, method: 'put' })
}

export function updateBook(data) {
  return request({ url: '/book/update', method: 'put', data })
}
