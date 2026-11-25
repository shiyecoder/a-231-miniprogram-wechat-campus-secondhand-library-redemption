const { request } = require('../../utils/util')

Page({
  data: {
    username: '', password: '', confirmPassword: '', nickname: '', phone: '',
    loading: false
  },
  onInput(e) { this.setData({ [e.currentTarget.dataset.field]: e.detail.value }) },
  async handleRegister() {
    const { username, password, confirmPassword, nickname, phone } = this.data
    if (!username || !password || !nickname) {
      wx.showToast({ title: '请填写必要信息', icon: 'none' }); return
    }
    if (password !== confirmPassword) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' }); return
    }
    this.setData({ loading: true })
    try {
      const res = await request({
        url: '/auth/register',
        method: 'POST',
        data: { username, password, nickname, phone }
      })
      if (res.code === 200) {
        wx.showToast({ title: '注册成功', icon: 'success' })
        setTimeout(() => wx.navigateBack(), 1000)
      } else {
        wx.showToast({ title: res.msg || '注册失败', icon: 'none' })
      }
    } finally { this.setData({ loading: false }) }
  },
  goLogin() { wx.navigateBack() }
})
