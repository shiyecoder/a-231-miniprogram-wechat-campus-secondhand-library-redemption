const { request, checkLogin, formatTime } = require('../../utils/util')

Page({
  data: { orders: [], status: '', pageNum: 1, pageSize: 10, total: 0, loading: false, noMore: false, uploadsUrl: '' },
  onShow() {
    if (!checkLogin()) return
    this.setData({ orders: [], pageNum: 1, noMore: false, uploadsUrl: getApp().globalData.uploadsUrl }); this.loadOrders()
  },
  async loadOrders() {
    if (this.data.loading || this.data.noMore) return
    this.setData({ loading: true })
    const params = { pageNum: this.data.pageNum, pageSize: this.data.pageSize }
    if (this.data.status !== '') params.status = this.data.status
    const res = await request({ url: '/order/my', data: params })
    if (res.code === 200) {
      const list = [...this.data.orders, ...(res.data.list || [])]
      this.setData({ orders: list, total: res.data.total, noMore: list.length >= res.data.total })
    }
    this.setData({ loading: false })
  },
  onReachBottom() { if (!this.data.noMore) { this.setData({ pageNum: this.data.pageNum + 1 }); this.loadOrders() } },
  onStatusChange(e) {
    const status = e.currentTarget.dataset.status
    this.setData({ status: status === this.data.status ? '' : status, orders: [], pageNum: 1, noMore: false })
    this.loadOrders()
  },
  goDetail(e) { wx.navigateTo({ url: `/pages/order/detail?id=${e.currentTarget.dataset.id}` }) },
  statusText(s) { return { 0: '申请中', 1: '待自提', 2: '已完成', 3: '已取消', 4: '已拒绝' }[s] || '未知' },
  statusClass(s) { return { 0: 'tag-warning', 1: 'tag-primary', 2: 'tag-success', 3: 'tag-info', 4: 'tag-danger' }[s] || '' },
  formatTime
})
