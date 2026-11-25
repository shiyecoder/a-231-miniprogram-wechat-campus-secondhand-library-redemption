const util = require('../../utils/util')

Page({
  data: {
    articles: [],
    loading: false
  },
  onLoad() {
    this.loadArticles()
  },
  loadArticles() {
    this.setData({ loading: true })
    util.request({ url: '/help/list' }).then(res => {
      if (res.code === 200) {
        this.setData({ articles: res.data || [] })
      }
    }).finally(() => {
      this.setData({ loading: false })
    })
  },
  toggleArticle(e) {
    const idx = e.currentTarget.dataset.idx
    const key = `articles[${idx}].open`
    this.setData({ [key]: !this.data.articles[idx].open })
  }
})
