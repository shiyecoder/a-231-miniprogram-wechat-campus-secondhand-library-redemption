const { request, checkLogin, formatTime } = require('../../utils/util')

Page({
  data: { notifications: [], pageNum: 1, pageSize: 20, total: 0, loading: false, noMore: false },
  onShow() {
    if (!checkLogin()) return
    this.setData({ notifications: [], pageNum: 1, noMore: false }); this.loadData()
  },
  async loadData() {
    if (this.data.loading || this.data.noMore) return
    this.setData({ loading: true })
    const res = await request({ url: '/notification/my', data: { pageNum: this.data.pageNum, pageSize: this.data.pageSize } })
    if (res.code === 200) {
      const list = [...this.data.notifications, ...(res.data.list || [])]
      this.setData({ notifications: list, total: res.data.total, noMore: list.length >= res.data.total })
    }
    this.setData({ loading: false })
  },
  onReachBottom() { if (!this.data.noMore) { this.setData({ pageNum: this.data.pageNum + 1 }); this.loadData() } },
  async markRead(e) {
    const id = e.currentTarget.dataset.id
    await request({ url: `/notification/read/${id}`, method: 'PUT' })
    this.setData({ notifications: [], pageNum: 1, noMore: false }); this.loadData()
  },
  async markAll() {
    await request({ url: '/notification/readAll', method: 'PUT' })
    wx.showToast({ title: '全部已读', icon: 'success' })
    this.setData({ notifications: [], pageNum: 1, noMore: false }); this.loadData()
  },
  formatTime
})
