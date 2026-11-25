const { request, checkLogin, formatTime } = require('../../utils/util')
const app = getApp()

Page({
  data: { book: null, trails: [], loading: true, uploadsUrl: '', isOwner: false },
  onLoad(options) { this.setData({ uploadsUrl: getApp().globalData.uploadsUrl }); this.loadDetail(options.id) },
  async loadDetail(id) {
    const res = await request({ url: `/book/${id}` })
    if (res.code === 200 && res.data) {
      const userInfo = app.globalData.userInfo
      const isOwner = userInfo && res.data.publisherId === userInfo.id
      this.setData({ book: res.data, isOwner })
    }
    // 加载漂流轨迹
    const trailRes = await request({ url: `/book/trail/${id}` })
    if (trailRes.code === 200) {
      this.setData({ trails: trailRes.data || [] })
    }
    this.setData({ loading: false })
  },
  async handleExchange() {
    if (!checkLogin()) return
    const userInfo = app.globalData.userInfo
    if (!userInfo || userInfo.authStatus !== 2) {
      wx.showModal({
        title: '需要校园认证',
        content: '未认证用户只能浏览图书，完成校园认证后才能兑换。是否前往认证？',
        confirmText: '去认证',
        success(res) {
          if (res.confirm) wx.navigateTo({ url: '/pages/profile/auth' })
        }
      })
      return
    }
    wx.showModal({
      title: '确认兑换',
      content: `确定使用 ${this.data.book.pointsValue} 积分兑换《${this.data.book.title}》？`,
      success: async (res) => {
        if (res.confirm) {
          const result = await request({
            url: '/order/create',
            method: 'POST',
            data: { bookId: this.data.book.id }
          })
          if (result.code === 200) {
            wx.showToast({ title: '兑换申请已提交', icon: 'success' })
            setTimeout(() => wx.switchTab({ url: '/pages/order/list' }), 1000)
          } else {
            wx.showToast({ title: result.msg || '兑换失败', icon: 'none' })
          }
        }
      }
    })
  },
  // 分享给好友 - 获取积分
  onShareAppMessage() {
    const book = this.data.book
    // 静默请求分享积分，不阻断分享流程
    if (app.globalData.token) {
      request({ url: '/user/shareReward', method: 'POST' }).then(res => {
        if (res.code === 200) {
          wx.showToast({ title: res.data || '分享成功', icon: 'success' })
        }
      }).catch(() => {})
    }
    return {
      title: '推荐好书《' + (book ? book.title : '') + '》',
      path: '/pages/book/detail?id=' + (book ? book.id : '')
    }
  },
  goEdit() {
    wx.navigateTo({ url: '/pages/book/edit?id=' + this.data.book.id })
  },
  handleDelete() {
    wx.showModal({
      title: '确认删除',
      content: '确定要删除（下架）这本书吗？',
      success: async (res) => {
        if (res.confirm) {
          const result = await request({ url: '/book/takeDown/' + this.data.book.id, method: 'PUT' })
          if (result.code === 200) {
            wx.showToast({ title: '已删除', icon: 'success' })
            setTimeout(() => wx.navigateBack(), 1000)
          } else {
            wx.showToast({ title: result.msg || '操作失败', icon: 'none' })
          }
        }
      }
    })
  },
  formatTime
})
