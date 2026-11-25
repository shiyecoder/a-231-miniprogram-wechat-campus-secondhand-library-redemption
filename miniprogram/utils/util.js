const app = getApp()

/**
 * 封装网络请求
 */
function request(options) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: app.globalData.baseUrl + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'Authorization': app.globalData.token || ''
      },
      success(res) {
        if (res.data.code === 401) {
          app.globalData.token = ''
          app.globalData.userInfo = null
          wx.removeStorageSync('token')
          wx.removeStorageSync('userInfo')
          wx.navigateTo({ url: '/pages/login/login' })
          reject(new Error('未授权'))
          return
        }
        resolve(res.data)
      },
      fail(err) {
        wx.showToast({ title: '网络错误', icon: 'none' })
        reject(err)
      }
    })
  })
}

/**
 * 上传文件
 */
function uploadFile(filePath, type) {
  return new Promise((resolve, reject) => {
    wx.uploadFile({
      url: app.globalData.baseUrl + '/file/upload',
      filePath,
      name: 'file',
      formData: { type: type || 'common' },
      header: { 'Authorization': app.globalData.token || '' },
      success(res) {
        const data = JSON.parse(res.data)
        resolve(data)
      },
      fail: reject
    })
  })
}

/**
 * 检查登录状态
 */
function checkLogin() {
  if (!app.globalData.token) {
    wx.navigateTo({ url: '/pages/login/login' })
    return false
  }
  return true
}

/**
 * 格式化时间
 */
function formatTime(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}`
}

module.exports = { request, uploadFile, checkLogin, formatTime }
