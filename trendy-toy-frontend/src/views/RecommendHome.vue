<template>
  <div class="recommend-container">
    <header class="main-header">
      <div class="logo" @click="router.push('/')">
        TrendyToy <span>跨境潮玩商城</span>
      </div>
      
      <div class="top-nav-menu">
        <el-button type="primary" round size="large">✨ 猜你喜欢</el-button>
        <el-button text round size="large" @click="router.push('/explore')">🗂️ 探索全部商品</el-button>
      </div>

      <div class="user-actions">
        <el-button v-if="currentUserRole === 'ADMIN'" type="danger" effect="dark" class="admin-btn" @click="openNewTab('/admin')">
          📊 控制台大屏
        </el-button>
        <el-button text class="action-item"><el-icon><ShoppingCart /></el-icon> 购物车</el-button>
        <el-button text class="action-item"><el-icon><Star /></el-icon> 收藏</el-button>
        <el-divider direction="vertical" />
        
        <el-dropdown trigger="click" v-if="currentUserId">
          <span class="user-dropdown">
            <el-avatar :size="32" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            <span class="username">{{ currentUsername }}</span>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="router.push('/profile')">个人中心 & 我的订单</el-dropdown-item>
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-button v-else type="primary" round size="default" @click="router.push('/login')">登录 / 注册</el-button>
      </div>
    </header>

    <main class="recommend-body">
      <div class="feed-header">
        <h2 class="feed-title">
          <span v-if="currentUserId">👋 欢迎回来，这是基于您近期浏览为您精选的潮玩</span>
          <span v-else>🔥 热门必买潮玩推荐 (登录后解锁专属推荐)</span>
        </h2>
        <el-button type="warning" plain round icon="Refresh" class="refresh-btn" @click="fetchRecommendations" :loading="loading">
          换一批试试
        </el-button>
      </div>

      <el-row :gutter="25" v-if="recommendList.length > 0">
        <el-col :span="6" v-for="toy in recommendList" :key="toy.id" style="margin-bottom: 30px;">
          <el-card shadow="hover" class="toy-card" @click="goToDetail(toy.id)">
            <div class="img-container">
              <el-image :src="toy.imageUrl" fit="cover" lazy class="toy-img" />
            </div>
            <div class="toy-info">
              <h4 class="toy-name" :title="toy.name">{{ toy.name }}</h4>
              <div class="card-footer">
                <span class="price">￥{{ toy.currentPrice }}</span>
                <el-tag size="small" type="danger" effect="plain">精选推荐</el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-empty v-else description="推荐引擎正在加载中，请稍候..." />
    </main>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ShoppingCart, Star, Refresh } from '@element-plus/icons-vue'

const router = useRouter()
const userStr = localStorage.getItem('currentUser')
const currentUser = userStr ? JSON.parse(userStr) : null
const currentUserId = ref(currentUser ? currentUser.id : null)
const currentUsername = ref(currentUser ? currentUser.username : '')
const currentUserRole = ref(currentUser ? currentUser.role : 'USER')

const recommendList = ref([])
const loading = ref(false)

// 🌟 核心：拉取千人千面推荐数据
const fetchRecommendations = async () => {
  loading.value = true
  try {
    // 1. 如果用户已登录，直接去请求我们刚刚写的 Java 实时智能推荐接口！
    if (currentUserId.value) {
      const res = await axios.get(`http://localhost:8080/api/recommend/user/${currentUserId.value}`)
      recommendList.value = res.data || []
    } 
    // 2. 如果没登录（游客），就用原有的随机列表兜底
    else {
      const res = await axios.get('http://localhost:8080/api/toy/list', {
        params: { page: 1, size: 12, sortBy: 'random' } 
      })
      recommendList.value = res.data.records || []
    }
  } catch (error) {
    console.error('拉取推荐失败', error)
  } finally {
    setTimeout(() => { loading.value = false }, 500)
  }
}

// 🌟 补上丢失的控制台跳转函数
const openNewTab = (path) => {
  const routeUrl = router.resolve({ path: path })
  window.open(routeUrl.href, '_blank')
}

// 🌟 核心行为记录：跳转详情并埋点！
const goToDetail = async (id) => {
  // 1. 如果用户已登录，向后端发送一次“行为埋点”
  if (currentUserId.value) {
    try {
      await axios.post('http://localhost:8080/api/behavior/record', {
        userId: currentUserId.value,
        itemId: id,
        behaviorType: 1 // 告诉后端，我点击了这个商品！
      })
    } catch (e) {
      console.log('埋点静默失败，不影响跳转')
    }
  }
  // 2. 新开标签页跳转
  const routeUrl = router.resolve({ path: `/item/${id}` })
  window.open(routeUrl.href, '_blank')
}

const logout = () => { localStorage.removeItem('currentUser'); window.location.reload() }

onMounted(() => {
  fetchRecommendations()
})
</script>

<style scoped>
.recommend-container { background-color: #f7f9fa; min-height: 100vh; font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; }
.main-header { display: flex; align-items: center; justify-content: space-between; padding: 15px 40px; background: #fff; box-shadow: 0 2px 12px rgba(0,0,0,0.04); position: sticky; top: 0; z-index: 1000; }
.logo { font-size: 22px; font-weight: 900; color: #ff5000; cursor: pointer; letter-spacing: 1px; }
.logo span { font-size: 13px; color: #666; font-weight: normal; margin-left: 5px; border-left: 1px solid #ccc; padding-left: 8px; }

.top-nav-menu { display: flex; gap: 20px; }

.user-actions { display: flex; align-items: center; gap: 10px; }
.action-item { font-size: 14px; color: #444; }
.admin-btn { font-weight: bold; animation: pulse 2s infinite; background: linear-gradient(135deg, #ff4d4f, #f5222d); border: none; }
@keyframes pulse { 0% { box-shadow: 0 0 0 0 rgba(245, 34, 45, 0.4); } 70% { box-shadow: 0 0 0 10px rgba(245, 34, 45, 0); } 100% { box-shadow: 0 0 0 0 rgba(245, 34, 45, 0); } }
.user-dropdown { display: flex; align-items: center; gap: 8px; cursor: pointer; outline: none; padding: 4px 8px; border-radius: 20px; transition: background 0.3s; }
.user-dropdown:hover { background: #f5f5f5; }
.username { font-weight: bold; color: #333; font-size: 14px; }

/* 推荐瀑布流样式 */
.recommend-body { max-width: 1400px; margin: 40px auto; padding: 0 20px; }
.feed-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; }
.feed-title { font-size: 24px; color: #333; margin: 0; display: flex; align-items: center; gap: 10px; }
.refresh-btn { font-size: 16px; font-weight: bold; }

.toy-card { border: none; border-radius: 12px; overflow: hidden; cursor: pointer; transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1); background: #fff; }
.toy-card:hover { transform: translateY(-8px); box-shadow: 0 15px 30px rgba(0,0,0,0.1) !important; }
.img-container { width: 100%; height: 260px; background: #fafafa; display: flex; align-items: center; justify-content: center; }
.toy-img { width: 100%; height: 100%; transition: transform 0.5s; }
.toy-card:hover .toy-img { transform: scale(1.05); }
.toy-info { padding: 18px; }
.toy-name { font-size: 15px; color: #333; font-weight: bold; line-height: 1.5; height: 45px; margin: 0 0 12px 0; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 2; overflow: hidden; }
.card-footer { display: flex; align-items: center; justify-content: space-between; }
.price { color: #ff5000; font-weight: 900; font-size: 22px; }
</style>