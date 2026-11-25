import { defineStore } from 'pinia'
import { getToken, setToken, removeToken, getUser, setUser } from '../utils/auth'
import { getCurrentUser, login } from '../api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    user: getUser() || {},
    menus: [],
    menuLoaded: false
  }),
  getters: {
    isLoggedIn: state => !!state.token,
    username: state => state.user.username || '',
    avatar: state => state.user.avatar || '',
    roleId: state => state.user.roleId || 0
  },
  actions: {
    async loginAction(loginForm) {
      const res = await login(loginForm)
      if (res.code === 200) {
        this.token = res.data.token
        this.user = res.data.user
        setToken(res.data.token)
        setUser(res.data.user)
      }
      return res
    },
    async loadUser() {
      const res = await getCurrentUser()
      if (res.code === 200) {
        this.user = res.data
        setUser(res.data)
      }
      return res
    },
    setMenus(menus) {
      this.menus = menus
      this.menuLoaded = true
    },
    updateAvatar(avatar) {
      this.user = { ...this.user, avatar }
      setUser(this.user)
    },
    logout() {
      this.token = ''
      this.user = {}
      this.menus = []
      this.menuLoaded = false
      removeToken()
    }
  }
})
