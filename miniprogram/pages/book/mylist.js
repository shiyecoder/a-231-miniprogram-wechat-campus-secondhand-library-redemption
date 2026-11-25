const { request, checkLogin, formatTime } = require('../../utils/util')
const app = getApp()

Page({
  data: { books: [], pageNum: 1, pageSize: 10, loading: false, noMore: false, uploadsUrl: '' },
  onShow() {
    if (!checkLogin()) return
    this.setData({ books: [], pageNum: 1, noMore: false, uploadsUrl: app.globalData.uploadsUrl })
    this.loadBooks()
  },
  async loadBooks() {
    if (this.data.loading || this.data.noMore) return
    this.setData({ loading: true })
    const userInfo = wx.getStorageSync('userInfo')
    const res = await request({
      url: '/book/list',
      data: { pageNum: this.data.pageNum, pageSize: this.data.pageSize, publisherId: userInfo.id }
    })
    if (res.code === 200) {
      const list = [...this.data.books, ...(res.data.list || [])]
      this.setData({ books: list, noMore: list.length >= res.data.total })
    }
    this.setData({ loading: false })
  },
  onReachBottom() {
    if (!this.data.noMore) { this.setData({ pageNum: this.data.pageNum + 1 }); this.loadBooks() }
  },
  goDetail(e) { wx.navigateTo({ url: `/pages/book/detail?id=${e.currentTarget.dataset.id}` }) },
  goPublish() { wx.navigateTo({ url: '/pages/book/publish' }) },
  statusText(s) { return { 0: '待审核', 1: '已上架', 2: '已下架', 3: '已兑换', 4: '审核拒绝' }[s] || '未知' },
  formatTime
})
