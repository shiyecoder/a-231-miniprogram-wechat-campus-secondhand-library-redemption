const { request, checkLogin } = require('../../utils/util')
const app = getApp()

const SEARCH_MODES = [
  { key: 'title', label: '书名', placeholder: '搜索书名' },
  { key: 'author', label: '作者', placeholder: '搜索作者' },
  { key: 'isbn', label: 'ISBN', placeholder: '搜索ISBN' }
]

Page({
  data: {
    books: [], categories: [], categoryId: '', keyword: '',
    pageNum: 1, pageSize: 10, total: 0, loading: false, noMore: false,
    uploadsUrl: '', userCollege: '', userSchool: '',
    searchModeIndex: 0, searchModeLabel: '书名', searchPlaceholder: '搜索书名',
    onlySchool: false, onlyPickup: false
  },
  onShow() {
    const userInfo = app.globalData.userInfo
    this.setData({
      books: [], pageNum: 1, noMore: false, categoryId: '',
      uploadsUrl: app.globalData.uploadsUrl,
      userCollege: (userInfo && userInfo.college) || '',
      userSchool: (userInfo && userInfo.school) || ''
    })
    this.loadBooks()
    this.loadCategories()
  },
  async loadCategories() {
    const res = await request({ url: '/bookCategory/all' })
    if (res.code === 200) this.setData({ categories: res.data || [] })
  },
  async loadBooks() {
    if (this.data.loading || this.data.noMore) return
    this.setData({ loading: true })
    const mode = SEARCH_MODES[this.data.searchModeIndex]
    const params = {
      pageNum: this.data.pageNum,
      pageSize: this.data.pageSize,
      status: 1
    }
    const cid = this.data.categoryId
    if (cid !== '' && cid !== undefined && cid !== null) {
      params.categoryId = cid
    }
    if (this.data.keyword) {
      params[mode.key] = this.data.keyword
    }
    if (this.data.onlySchool && this.data.userSchool) {
      params.school = this.data.userSchool
    }
    const res = await request({ url: '/book/list', data: params })
    if (res.code === 200) {
      let list = res.data.list || []
      if (this.data.onlyPickup) {
        list = list.filter(b => b.canPickup === 1)
      }
      const merged = [...this.data.books, ...list]
      this.setData({ books: merged, total: res.data.total, noMore: merged.length >= res.data.total })
    }
    this.setData({ loading: false })
  },
  onReachBottom() {
    if (!this.data.noMore) {
      this.setData({ pageNum: this.data.pageNum + 1 })
      this.loadBooks()
    }
  },
  onInputChange(e) { this.setData({ keyword: e.detail.value }) },
  onSearch(e) {
    this.setData({ keyword: e.detail.value, books: [], pageNum: 1, noMore: false })
    this.loadBooks()
  },
  onSearchTap() {
    this.setData({ books: [], pageNum: 1, noMore: false })
    this.loadBooks()
  },
  switchSearchMode() {
    const next = (this.data.searchModeIndex + 1) % SEARCH_MODES.length
    const mode = SEARCH_MODES[next]
    this.setData({
      searchModeIndex: next,
      searchModeLabel: mode.label,
      searchPlaceholder: mode.placeholder,
      keyword: '', books: [], pageNum: 1, noMore: false
    })
    this.loadBooks()
  },
  onCategoryChange(e) {
    const id = e.currentTarget.dataset.id
    this.setData({ categoryId: id === this.data.categoryId ? '' : id, books: [], pageNum: 1, noMore: false })
    this.loadBooks()
  },
  toggleSchoolFilter() {
    if (!this.data.userSchool) {
      wx.showToast({ title: '请先完善校园认证', icon: 'none' })
      return
    }
    this.setData({ onlySchool: !this.data.onlySchool, books: [], pageNum: 1, noMore: false })
    this.loadBooks()
  },
  togglePickupFilter() {
    this.setData({ onlyPickup: !this.data.onlyPickup, books: [], pageNum: 1, noMore: false })
    this.loadBooks()
  },
  goDetail(e) { wx.navigateTo({ url: `/pages/book/detail?id=${e.currentTarget.dataset.id}` }) },
  goPublish() {
    if (!checkLogin()) return
    const userInfo = app.globalData.userInfo
    if (!userInfo || userInfo.authStatus !== 2) {
      wx.showModal({
        title: '需要校园认证',
        content: '完成校园认证后才能发布图书。是否前往认证？',
        confirmText: '去认证',
        success(res) { if (res.confirm) wx.navigateTo({ url: '/pages/profile/auth' }) }
      })
      return
    }
    wx.navigateTo({ url: '/pages/book/publish' })
  }
})
