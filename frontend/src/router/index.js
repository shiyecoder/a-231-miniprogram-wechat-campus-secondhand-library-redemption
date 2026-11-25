import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '../utils/auth'

const Layout = () => import('../layout/index.vue')

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/login.vue'), meta: { title: '登录' } },
  { path: '/register', name: 'Register', component: () => import('../views/register.vue'), meta: { title: '注册' } },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/dashboard.vue'), meta: { title: '仪表盘' } },
      { path: 'user/list', name: 'UserList', component: () => import('../views/user/list.vue'), meta: { title: '用户管理' } },
      { path: 'user/campus-auth', name: 'CampusAuth', component: () => import('../views/campus-auth/list.vue'), meta: { title: '校园认证' } },
      { path: 'book/list', name: 'BookList', component: () => import('../views/book/list.vue'), meta: { title: '图书管理' } },
      { path: 'book/audit', name: 'BookAudit', component: () => import('../views/book/audit.vue'), meta: { title: '图书审核' } },
      { path: 'book/category', name: 'BookCategory', component: () => import('../views/book/category.vue'), meta: { title: '图书分类' } },
      { path: 'book/recommend', name: 'RecommendBook', component: () => import('../views/book/recommend.vue'), meta: { title: '推荐图书' } },
      { path: 'order/list', name: 'OrderList', component: () => import('../views/order/list.vue'), meta: { title: '兑换订单' } },
      { path: 'points/records', name: 'PointsRecord', component: () => import('../views/points/record.vue'), meta: { title: '积分明细' } },
      { path: 'points/activity', name: 'PointsActivity', component: () => import('../views/points/activity.vue'), meta: { title: '积分活动' } },
      { path: 'operation/announcement', name: 'Announcement', component: () => import('../views/operation/announcement.vue'), meta: { title: '公告管理' } },
      { path: 'operation/banner', name: 'Banner', component: () => import('../views/operation/banner.vue'), meta: { title: '轮播图管理' } },
      { path: 'operation/help', name: 'Help', component: () => import('../views/operation/help.vue'), meta: { title: '帮助中心' } },
      { path: 'system/log', name: 'SystemLog', component: () => import('../views/system/log.vue'), meta: { title: '系统日志' } },
      { path: 'system/menu', name: 'MenuManage', component: () => import('../views/system/menu.vue'), meta: { title: '菜单管理' } },
      { path: 'system/role', name: 'RoleManage', component: () => import('../views/system/role.vue'), meta: { title: '角色管理' } },
      { path: 'notification/list', name: 'Notification', component: () => import('../views/notification.vue'), meta: { title: '消息通知' } },
      { path: 'profile', name: 'Profile', component: () => import('../views/profile.vue'), meta: { title: '个人信息' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
const whiteList = ['/login', '/register']
router.beforeEach((to, from, next) => {
  document.title = (to.meta.title || '校园二手图书漂流兑换平台') + ' - 管理后台'
  const token = getToken()
  if (token) {
    if (to.path === '/login' || to.path === '/register') {
      next('/')
    } else {
      next()
    }
  } else {
    if (whiteList.includes(to.path)) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router
