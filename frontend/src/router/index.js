import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  {
    path: '/',
    component: () => import('../components/AppLayout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('../views/Home.vue'), meta: { title: '首页' } },
      { path: 'search', name: 'search', component: () => import('../views/Search.vue'), meta: { title: '逛闲置' } },
      { path: 'product/:id', name: 'product', component: () => import('../views/ProductDetail.vue'), meta: { title: '商品详情' } },
      { path: 'publish', name: 'publish', component: () => import('../views/Publish.vue'), meta: { title: '发布闲置', auth: true } },
      { path: 'product/:id/edit', name: 'editProduct', component: () => import('../views/Publish.vue'), meta: { title: '编辑商品', auth: true } },
      { path: 'user', name: 'user', component: () => import('../views/UserCenter.vue'), meta: { title: '个人中心', auth: true } },
      { path: 'admin', name: 'admin', component: () => import('../views/Admin.vue'), meta: { title: '平台管理', auth: true, admin: true } },
      { path: 'login', name: 'login', component: () => import('../views/Login.vue'), meta: { title: '登录' } },
      { path: 'register', name: 'register', component: () => import('../views/Register.vue'), meta: { title: '注册' } },
      { path: ':pathMatch(.*)*', name: 'notFound', component: () => import('../views/NotFound.vue'), meta: { title: '页面不存在' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to) => {
  const { state, isAdmin } = useUserStore()
  document.title = `${to.meta.title || '青橙二手'} · 青橙校园二手物品交易平台`
  if (to.meta.auth && !state.token) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.admin && !isAdmin.value) {
    return { name: 'home' }
  }
  return true
})

export default router
