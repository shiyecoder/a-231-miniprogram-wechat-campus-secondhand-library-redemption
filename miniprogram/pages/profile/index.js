const { request, checkLogin } = require('../../utils/util')
const app = getApp()

Page({
  data: { userInfo: null, isLoggedIn: false, uploadsUrl: '' },
  onShow() {
    const token = app.globalData.token
    this.setData({ uploadsUrl: app.globalData.uploadsUrl })
    if (token) {
      this.setData({ isLoggedIn: true })
      this.loadUser()
    } else {
      this.setData({ isLoggedIn: false, userInfo: null })
    }
  },
  async loadUser() {
    const res = await request({ url: '/auth/current' })
    if (res.code === 200) {
      this.setData({ userInfo: res.data })
      app.globalData.userInfo = res.data
      wx.setStorageSync('userInfo', res.data)
    }
  },
  goLogin() { wx.navigateTo({ url: '/pages/login/login' }) },
  goEdit() { wx.navigateTo({ url: '/pages/profile/edit' }) },
  goAuth() { wx.navigateTo({ url: '/pages/profile/auth' }) },
  goMyBooks() { wx.navigateTo({ url: '/pages/book/mylist' }) },
  goTrail() { wx.navigateTo({ url: '/pages/trail/mylist' }) },
  goPoints() { wx.navigateTo({ url: '/pages/points/index' }) },
  goNotification() { wx.navigateTo({ url: '/pages/notification/index' }) },
  goHelp() { wx.navigateTo({ url: '/pages/help/index' }) },
  handleLogout() {
    wx.showModal({
      title: '提示', content: '确定退出登录？',
      success: (res) => {
        if (res.confirm) {
          app.globalData.token = ''
          app.globalData.userInfo = null
          wx.removeStorageSync('token')
          wx.removeStorageSync('userInfo')
          wx.reLaunch({ url: '/pages/login/login' })
        }
      }
    })
  }
})
