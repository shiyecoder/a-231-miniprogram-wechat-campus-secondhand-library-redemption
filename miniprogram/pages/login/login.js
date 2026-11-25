const { request } = require('../../utils/util')
const app = getApp()

Page({
  data: {
    username: '',
    password: '',
    loading: false
  },
  onUsernameInput(e) { this.setData({ username: e.detail.value }) },
  onPasswordInput(e) { this.setData({ password: e.detail.value }) },
  async handleLogin() {
    if (!this.data.username || !this.data.password) {
      wx.showToast({ title: '请输入用户名和密码', icon: 'none' }); return
    }
    this.setData({ loading: true })
    try {
      const res = await request({
        url: '/auth/login',
        method: 'POST',
        data: { username: this.data.username, password: this.data.password }
      })
      if (res.code === 200) {
        app.globalData.token = res.data.token
        app.globalData.userInfo = res.data.user
        wx.setStorageSync('token', res.data.token)
        wx.setStorageSync('userInfo', res.data.user)
        wx.showToast({ title: '登录成功', icon: 'success' })
        setTimeout(() => { wx.switchTab({ url: '/pages/index/index' }) }, 1000)
      } else {
        wx.showToast({ title: res.msg || '登录失败', icon: 'none' })
      }
    } catch (e) {
      console.error(e)
    } finally {
      this.setData({ loading: false })
    }
  },
  goRegister() {
    wx.navigateTo({ url: '/pages/register/register' })
  },
  goResetPwd() {
    wx.navigateTo({ url: '/pages/resetpwd/resetpwd' })
  }
})
