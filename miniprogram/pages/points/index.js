const { request, checkLogin, formatTime } = require('../../utils/util')

Page({
  data: { records: [], pageNum: 1, pageSize: 20, total: 0, loading: false, noMore: false },
  onShow() {
    if (!checkLogin()) return
    this.setData({ records: [], pageNum: 1, noMore: false }); this.loadRecords()
  },
  async loadRecords() {
    if (this.data.loading || this.data.noMore) return
    this.setData({ loading: true })
    const res = await request({ url: '/points/my', data: { pageNum: this.data.pageNum, pageSize: this.data.pageSize } })
    if (res.code === 200) {
      const list = [...this.data.records, ...(res.data.list || [])]
      this.setData({ records: list, total: res.data.total, noMore: list.length >= res.data.total })
    }
    this.setData({ loading: false })
  },
  onReachBottom() { if (!this.data.noMore) { this.setData({ pageNum: this.data.pageNum + 1 }); this.loadRecords() } },
  formatTime
})
