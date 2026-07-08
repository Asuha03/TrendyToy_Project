import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // 🌟 1. 全新的个性化推荐首页
  { 
    path: '/', 
    name: 'RecommendHome', 
    component: () => import('../views/RecommendHome.vue') 
  },
  // 🌟 2. 你原来做好的、非常完美的全部商品页
  { 
    path: '/explore', 
    name: 'Explore', 
    component: () => import('../views/Home.vue') 
  },
  { 
    path: '/item/:id', 
    name: 'ItemDetail', 
    component: () => import('../views/ItemDetail.vue') 
  },
  { 
    path: '/login', 
    name: 'Login', 
    component: () => import('../views/Login.vue') 
  },
  { 
    path: '/profile', 
    name: 'Profile', 
    component: () => import('../views/Profile.vue') 
  },
  { 
    path: '/admin', 
    name: 'Admin', 
    component: () => import('../views/Admin.vue'),
    meta: { requiresAdmin: true } 
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// ==========================================
// 🌟 2. 核心防御：全局前置路由守卫 (The Bouncer)
// ==========================================
router.beforeEach((to, from, next) => {
  // 判断即将进入的页面，是否被打上了 requiresAdmin 标签
  if (to.meta.requiresAdmin) {
    // 去翻看当前登录人的底牌
    const userStr = localStorage.getItem('currentUser')
    
    if (userStr) {
      const user = JSON.parse(userStr)
      // 验证身份
      if (user.role === 'ADMIN') {
        next() // ✅ 鉴权通过：恭迎管理员，放行！
      } else {
        alert('⛔ 越权警告：您只是普通买家/卖家，无权访问系统控制台！')
        next('/') // ❌ 身份不对：一脚踢回商城首页！
      }
    } else {
      alert('⛔ 非法访问：请先登录管理员账号！')
      next('/') // ❌ 没登录：一脚踢回首页！
    }
  } else {
    // 没打标签的普通页面（如首页、详情页），所有人随便进
    next() 
  }
})

export default router