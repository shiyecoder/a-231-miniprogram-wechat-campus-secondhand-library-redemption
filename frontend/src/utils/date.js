/**
 * 全局时间格式化工具 - 统一处理系统中所有的时间格式
 */
import dayjs from 'dayjs'

/**
 * 格式化时间为完整日期时间
 * @param {string|Date} time - 时间字符串或Date对象
 * @param {string} format - 格式化模板，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns {string} 格式化后的时间字符串
 */
export function formatTime(time, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!time) return ''
  return dayjs(time).format(format)
}

/**
 * 格式化为日期
 */
export function formatDate(time) {
  return formatTime(time, 'YYYY-MM-DD')
}

/**
 * 格式化为年月
 */
export function formatMonth(time) {
  return formatTime(time, 'YYYY-MM')
}

/**
 * 获取相对时间（如"3分钟前"）
 */
export function formatRelative(time) {
  if (!time) return ''
  const now = dayjs()
  const target = dayjs(time)
  const diff = now.diff(target, 'minute')
  if (diff < 1) return '刚刚'
  if (diff < 60) return `${diff}分钟前`
  if (diff < 1440) return `${Math.floor(diff / 60)}小时前`
  if (diff < 43200) return `${Math.floor(diff / 1440)}天前`
  return formatTime(time)
}
