const { request, checkLogin, formatTime } = require('../../utils/util')
const app = getApp()

Page({
  data: { order: null, logs: [], loading: true, currentUserId: null, uploadsUrl: '' },
  onLoad(options) {
    const userInfo = wx.getStorageSync('userInfo')
    if (userInfo) this.setData({ currentUserId: userInfo.id })
    this.setData({ uploadsUrl: app.globalData.uploadsUrl })
    this.loadDetail(options.id)
  },
  async loadDetail(id) {
    const res = await request({ url: `/order/${id}` })
    if (res.code === 200 && res.data) {
      this.setData({ order: res.data })
    }
    // 加载操作日志
    const logRes = await request({ url: `/order/logs/${id}` })
    if (logRes.code === 200) {
      this.setData({ logs: logRes.data || [] })
    }
    this.setData({ loading: false })
  },
  async handleApprove() {
    wx.showModal({
      title: '提示', content: '确定同意该兑换申请？',
      success: async (res) => {
        if (res.confirm) {
          const result = await request({ url: `/order/approve/${this.data.order.id}`, method: 'PUT' })
          if (result.code === 200) {
            wx.showToast({ title: '已同意', icon: 'success' })
            this.loadDetail(this.data.order.id)
          } else {
            wx.showToast({ title: result.msg || '操作失败', icon: 'none' })
          }
        }
      }
    })
  },
  async handleReject() {
    const self = this
    wx.showModal({
      title: '拒绝原因', editable: true, placeholderText: '请输入拒绝原因',
      success: async (res) => {
        if (res.confirm) {
          const result = await request({
            url: `/order/reject/${self.data.order.id}`,
            method: 'PUT',
            data: { reason: res.content || '发布者拒绝' }
          })
          if (result.code === 200) {
            wx.showToast({ title: '已拒绝', icon: 'success' })
            self.loadDetail(self.data.order.id)
          } else {
            wx.showToast({ title: result.msg || '操作失败', icon: 'none' })
          }
        }
      }
    })
  },
  async handleComplete() {
    wx.showModal({
      title: '提示', content: '确定已完成线下自提？',
      success: async (res) => {
        if (res.confirm) {
          const result = await request({ url: `/order/complete/${this.data.order.id}`, method: 'PUT' })
          if (result.code === 200) {
            wx.showToast({ title: '已完成', icon: 'success' })
            this.loadDetail(this.data.order.id)
          } else {
            wx.showToast({ title: result.msg || '操作失败', icon: 'none' })
          }
        }
      }
    })
  },
  async handleCancel() {
    wx.showModal({
      title: '提示', content: '确定取消此订单？积分将退还。',
      success: async (res) => {
        if (res.confirm) {
          const result = await request({
            url: `/order/cancel/${this.data.order.id}`,
            method: 'PUT',
            data: { reason: '用户主动取消' }
          })
          if (result.code === 200) {
            wx.showToast({ title: '已取消', icon: 'success' })
            this.loadDetail(this.data.order.id)
          } else {
            wx.showToast({ title: result.msg || '操作失败', icon: 'none' })
          }
        }
      }
    })
  },
  copyPhone(e) {
    wx.setClipboardData({ data: e.currentTarget.dataset.phone })
  },
  statusText(s) { return { 0: '申请中', 1: '待自提', 2: '已完成', 3: '已取消', 4: '已拒绝' }[s] || '未知' },
  formatTime
})
