import request from '../utils/request'

export function getPointsRecordList(params) {
  return request({ url: '/points/list', method: 'get', params })
}
