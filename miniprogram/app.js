App({
  globalData: {
    baseUrl: 'http://localhost:8081/api',
    uploadsUrl: 'http://localhost:8081/uploads/',
    token: '',
    userInfo: null
  },
  onLaunch() {
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')
    if (token) {
      this.globalData.token = token
      this.globalData.userInfo = userInfo
    }
  }
})
