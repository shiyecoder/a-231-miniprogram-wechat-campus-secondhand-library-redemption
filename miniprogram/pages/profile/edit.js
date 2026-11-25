const { request, uploadFile, checkLogin } = require('../../utils/util')
const app = getApp()

Page({
  data: { form: {}, avatarUrl: '' },
  onLoad() {
    if (!checkLogin()) return
    const user = app.globalData.userInfo || {}
    this.setData({
      form: { id: user.id, nickname: user.nickname || '', phone: user.phone || '' },
      avatarUrl: user.avatar ? app.globalData.uploadsUrl + user.avatar : ''
    })
  },
  onInput(e) { this.setData({ [`form.${e.currentTarget.dataset.field}`]: e.detail.value }) },
  async chooseAvatar() {
    const self = this
    wx.chooseMedia({
      count: 1, mediaType: ['image'],
      success: async (res) => {
        const path = res.tempFiles[0].tempFilePath
        self.setData({ avatarUrl: path })
        const uploadRes = await uploadFile(path, 'avatar')
        if (uploadRes.code === 200) {
          await request({ url: '/user/profile', method: 'PUT', data: { avatar: uploadRes.data } })
          app.globalData.userInfo.avatar = uploadRes.data
          wx.setStorageSync('userInfo', app.globalData.userInfo)
          wx.showToast({ title: '头像已更新', icon: 'success' })
        }
      }
    })
  },
  async handleSave() {
    const res = await request({ url: '/user/update', method: 'PUT', data: this.data.form })
    if (res.code === 200) {
      Object.assign(app.globalData.userInfo, this.data.form)
      wx.setStorageSync('userInfo', app.globalData.userInfo)
      wx.showToast({ title: '保存成功', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 1000)
    } else {
      wx.showToast({ title: res.msg || '保存失败', icon: 'none' })
    }
  }
})
