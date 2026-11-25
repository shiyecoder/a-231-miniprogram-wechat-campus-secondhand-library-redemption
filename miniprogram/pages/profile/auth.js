const { request, uploadFile, checkLogin } = require('../../utils/util')

Page({
  data: { form: { realName: '', studentId: '', school: '', college: '', cardImage: '' }, cardUrl: '', loading: false, authStatus: -1 },
  onLoad() {
    if (!checkLogin()) return
    this.loadAuth()
  },
  async loadAuth() {
    const res = await request({ url: '/campusAuth/my' })
    if (res.code === 200 && res.data) {
      const auth = res.data
      this.setData({
        form: { realName: auth.realName, studentId: auth.studentId, school: auth.school || '', college: auth.college, cardImage: auth.cardImage },
        cardUrl: auth.cardImage ? getApp().globalData.uploadsUrl + auth.cardImage : '',
        authStatus: auth.status
      })
    }
  },
  onInput(e) { this.setData({ [`form.${e.currentTarget.dataset.field}`]: e.detail.value }) },
  async chooseCard() {
    const self = this
    wx.chooseMedia({
      count: 1, mediaType: ['image'],
      success: async (res) => {
        const path = res.tempFiles[0].tempFilePath
        self.setData({ cardUrl: path })
        const uploadRes = await uploadFile(path, 'auth')
        if (uploadRes.code === 200) self.setData({ 'form.cardImage': uploadRes.data })
      }
    })
  },
  async handleSubmit() {
    const { realName, studentId, school, college } = this.data.form
    if (!realName || !studentId || !school || !college) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' }); return
    }
    this.setData({ loading: true })
    try {
      const res = await request({ url: '/campusAuth/submit', method: 'POST', data: this.data.form })
      if (res.code === 200) {
        wx.showToast({ title: '提交成功，等待审核', icon: 'success' })
        setTimeout(() => wx.navigateBack(), 1000)
      } else {
        wx.showToast({ title: res.msg || '提交失败', icon: 'none' })
      }
    } finally { this.setData({ loading: false }) }
  }
})
