const { request } = require('../../utils/util')

Page({
  data: { ann: null, loading: true },
  onLoad(options) {
    this.loadDetail(options.id)
  },
  async loadDetail(id) {
    const res = await request({ url: '/announcement/' + id })
    if (res.code === 200 && res.data) {
      this.setData({ ann: res.data })
    }
    this.setData({ loading: false })
  }
})
