const { request, checkLogin, formatTime } = require('../../utils/util')
const app = getApp()

Page({
  data: {
    banners: [],
    announcements: [],
    recommendBooks: [],
    latestBooks: [],
    hotBooks: [],
    activities: [],
    joinedMap: {},
    loading: true,
    uploadsUrl: ''
  },
  onShow() {
    this.setData({ uploadsUrl: app.globalData.uploadsUrl })
    this.loadData()
  },
  async loadData() {
    const getList = (d) => Array.isArray(d) ? d : (d.list || [])
    try {
      // 轮播图（返回纯数组）
      const bannerRes = await request({ url: '/banner/list' })
      if (bannerRes.code === 200) this.setData({ banners: getList(bannerRes.data) })
      // 公告
      const annRes = await request({ url: '/announcement/list', data: { pageNum: 1, pageSize: 5, status: 1 } })
      if (annRes.code === 200) this.setData({ announcements: getList(annRes.data) })
      // 推荐图书（返回纯数组）
      const recRes = await request({ url: '/recommendBook/list' })
      if (recRes.code === 200) this.setData({ recommendBooks: getList(recRes.data) })
      // 最新图书（返回PageInfo）
      const bookRes = await request({ url: '/book/list', data: { pageNum: 1, pageSize: 6, status: 1 } })
      if (bookRes.code === 200) this.setData({ latestBooks: getList(bookRes.data) })
      // 热门图书（按兑换次数排序）
      const hotRes = await request({ url: '/book/list', data: { pageNum: 1, pageSize: 6, status: 1 } })
      if (hotRes.code === 200) {
        const sorted = getList(hotRes.data).sort((a, b) => (b.exchangeCount || 0) - (a.exchangeCount || 0))
        this.setData({ hotBooks: sorted.slice(0, 6) })
      }
      // 积分活动（返回纯数组）
      const actRes = await request({ url: '/pointsActivity/list' })
      if (actRes.code === 200) this.setData({ activities: getList(actRes.data) })
      // 加载活动参与状态
      if (app.globalData.token) {
        const joinRes = await request({ url: '/pointsActivity/joinStatus' })
        if (joinRes.code === 200) this.setData({ joinedMap: joinRes.data || {} })
      }
    } finally {
      this.setData({ loading: false })
    }
  },
  goBookDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/book/detail?id=${id}` })
  },
  goBookList() {
    wx.switchTab({ url: '/pages/book/list' })
  },
  goAnnDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/announcement/detail?id=' + id })
  },
  async joinActivity(e) {
    if (!checkLogin()) return
    const id = e.currentTarget.dataset.id
    const title = e.currentTarget.dataset.title
    wx.showModal({
      title: '参与活动',
      content: '确定报名参与「' + title + '」活动？完成活动后将获得积分奖励。',
      success: async (res) => {
        if (res.confirm) {
          const result = await request({ url: '/pointsActivity/join/' + id, method: 'POST' })
          if (result.code === 200) {
            wx.showToast({ title: result.data || '参与成功', icon: 'success' })
            this.setData({ ['joinedMap.' + id]: true })
          } else {
            wx.showToast({ title: result.msg || '参与失败', icon: 'none' })
          }
        }
      }
    })
  },
  formatTime
})
