const { request, uploadFile, checkLogin } = require('../../utils/util')

Page({
  data: {
    form: { title: '', author: '', isbn: '', publisher: '', categoryId: '', pointsValue: '', conditionDesc: '九成新', description: '', images: '', canPickup: 1, originalBookId: '' },
    categories: [], coverUrl: '', loading: false, categoryIndex: -1,
    receivedBooks: [], receivedBookNames: [], trailPickerIndex: -1
  },
  onLoad() {
    if (!checkLogin()) return
    this.loadCategories()
    this.loadReceivedBooks()
  },
  async loadCategories() {
    const res = await request({ url: '/bookCategory/all' })
    if (res.code === 200) this.setData({ categories: res.data || [] })
  },
  async loadReceivedBooks() {
    const res = await request({ url: '/book/trail/received' })
    if (res.code === 200 && res.data && res.data.length) {
      const books = res.data
      const names = books.map(b => b.bookTitle || '未知图书')
      this.setData({ receivedBooks: books, receivedBookNames: names })
    }
  },
  onTrailBookChange(e) {
    const idx = parseInt(e.detail.value)
    const book = this.data.receivedBooks[idx]
    this.setData({ trailPickerIndex: idx, 'form.originalBookId': book ? book.bookId : '' })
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
  async handlePublish() {
    const { form } = this.data
    if (!form.title || !form.author || !form.categoryId || !form.pointsValue) {
      wx.showToast({ title: '请填写必要信息', icon: 'none' }); return
    }
    this.setData({ loading: true })
    try {
      const res = await request({ url: '/book/publish', method: 'POST', data: form })
      if (res.code === 200) {
        wx.showToast({ title: '发布成功，等待审核', icon: 'success' })
        setTimeout(() => wx.navigateBack(), 1000)
      } else {
        wx.showToast({ title: res.msg || '发布失败', icon: 'none' })
      }
    } finally { this.setData({ loading: false }) }
  }
})
