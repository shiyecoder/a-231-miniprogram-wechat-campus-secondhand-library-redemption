const { request } = require('../../utils/util')

Page({
  data: { username: '', phone: '', newPassword: '', confirmPassword: '', loading: false },
  onInput(e) { this.setData({ [e.currentTarget.dataset.field]: e.detail.value }) },
  async handleReset() {
    const { username, phone, newPassword, confirmPassword } = this.data
    if (!username || !phone || !newPassword) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' }); return
    }
    if (newPassword !== confirmPassword) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' }); return
    }
    if (newPassword.length < 6) {
      wx.showToast({ title: '密码至少6位', icon: 'none' }); return
    }
    this.setData({ loading: true })
    try {
      const res = await request({
        url: '/auth/resetPassword',
        method: 'POST',
        data: { username, phone, newPassword }
      })
      if (res.code === 200) {
        wx.showToast({ title: '重置成功', icon: 'success' })
        setTimeout(() => wx.navigateBack(), 1000)
      } else {
        wx.showToast({ title: res.msg || '重置失败', icon: 'none' })
      }
    } finally { this.setData({ loading: false }) }
  }
})
