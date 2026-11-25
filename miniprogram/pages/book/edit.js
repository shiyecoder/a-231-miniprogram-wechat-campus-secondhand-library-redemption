const { request, uploadFile, checkLogin } = require('../../utils/util')
const app = getApp()

Page({
  data: {
    form: {},
    categories: [],
    coverUrl: '',
    loading: false,
    categoryIndex: -1,
    bookId: null
  },
  onLoad(options) {
    if (!checkLogin()) return
    this.setData({ bookId: options.id })
    this.loadCategories().then(() => this.loadBook(options.id))
  },
  async loadCategories() {
    const res = await request({ url: '/bookCategory/all' })
    if (res.code === 200) this.setData({ categories: res.data || [] })
  },
  async loadBook(id) {
    const res = await request({ url: '/book/' + id })
    if (res.code === 200 && res.data) {
      const book = res.data
      const form = {
        id: book.id,
        title: book.title,
        author: book.author,
        isbn: book.isbn || '',
        publisher: book.publisher || '',
        categoryId: book.categoryId,
        pointsValue: book.pointsValue,
        conditionDesc: book.conditionDesc || '九成新',
        description: book.description || '',
        images: book.images || '',
        canPickup: book.canPickup != null ? book.canPickup : 1
      }
      // 设置分类索引
      let categoryIndex = -1
      if (book.categoryId) {
        categoryIndex = this.data.categories.findIndex(c => c.id === book.categoryId)
      }
      // 设置封面 URL
      let coverUrl = ''
      if (book.images) {
        coverUrl = app.globalData.uploadsUrl + '/' + book.images
      }
      this.setData({ form, categoryIndex, coverUrl })
    }
  },
  onInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [`form.${field}`]: e.detail.value })
  },
  onCategoryChange(e) {
    const idx = parseInt(e.detail.value)
    this.setData({ categoryIndex: idx, 'form.categoryId': this.data.categories[idx].id })
  },
  onConditionChange(e) {
    const levels = ['全新', '九成新', '八成新', '七成新', '六成新以下']
    this.setData({ 'form.conditionDesc': levels[e.detail.value] })
  },
  onPickupChange(e) {
    this.setData({ 'form.canPickup': e.detail.value ? 1 : 0 })
  },
  async chooseCover() {
    const self = this
    wx.chooseMedia({
      count: 1, mediaType: ['image'],
      success: async (res) => {
        const path = res.tempFiles[0].tempFilePath
        self.setData({ coverUrl: path })
        const uploadRes = await uploadFile(path, 'book')
        if (uploadRes.code === 200) {
          self.setData({ 'form.images': uploadRes.data })
        }
      }
    })
  },
  async handleSave() {
    const { form } = this.data
    if (!form.title || !form.author || !form.categoryId || !form.pointsValue) {
      wx.showToast({ title: '请填写必要信息', icon: 'none' }); return
    }
    this.setData({ loading: true })
    try {
      const res = await request({ url: '/book/update', method: 'PUT', data: form })
      if (res.code === 200) {
        wx.showToast({ title: '修改成功', icon: 'success' })
        // 返回详情页并刷新
        const pages = getCurrentPages()
        const prevPage = pages[pages.length - 2]
        if (prevPage && prevPage.loadDetail) {
          prevPage.loadDetail(form.id)
        }
        setTimeout(() => wx.navigateBack(), 1000)
      } else {
        wx.showToast({ title: res.msg || '修改失败', icon: 'none' })
      }
    } finally { this.setData({ loading: false }) }
  }
})
