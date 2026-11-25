const { request, checkLogin } = require('../../utils/util')
const app = getApp()

Page({
  data: { trailGroups: [], loading: true, uploadsUrl: '' },
  onShow() {
    if (!checkLogin()) return
    this.setData({ uploadsUrl: app.globalData.uploadsUrl })
    this.loadTrails()
  },
  async loadTrails() {
    this.setData({ loading: true })
    const res = await request({ url: '/book/trail/my' })
    if (res.code === 200) {
      const userId = app.globalData.userInfo && app.globalData.userInfo.id
      const list = res.data || []
      // 按 bookId 分组
      const map = {}
      list.forEach(item => {
        item.isSender = item.fromUserId === userId
        if (!map[item.bookId]) {
          map[item.bookId] = {
            bookId: item.bookId,
            bookTitle: item.bookTitle,
            bookImages: item.bookImages,
            records: []
          }
        }
        map[item.bookId].records.push(item)
      })
      this.setData({ trailGroups: Object.values(map) })
    }
    this.setData({ loading: false })
  },
  goBookDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/book/detail?id=' + id })
  }
})
