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
        <el-button text class="action-item" @click="openCartDrawer"><el-icon><ShoppingCart /></el-icon> 购物车</el-button>
        <el-button text class="action-item" @click="router.push('/profile')"><el-icon><Star /></el-icon> 收藏</el-button>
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

    <el-drawer v-model="cartVisible" title="🛒 我的购物车" size="420px" :with-header="true">
      <div v-if="cartList.length > 0" class="cart-items-wrapper">
        <div v-for="item in cartList" :key="item.cartId" class="cart-item">
          <el-image :src="item.imageUrl" fit="cover" class="cart-img" />
          <div class="cart-item-info">
            <div class="cart-item-name" :title="item.name">{{ item.name }}</div>
            <div class="cart-item-price">￥{{ item.price }} <span style="color:#999;font-size:12px;margin-left:8px;">x {{ item.quantity }}</span></div>
          </div>
          <el-button type="danger" circle size="small" icon="Delete" plain @click="removeCartItem(item.cartId)" />
        </div>
      </div>
      <el-empty v-else description="购物车空空如也，快去挑点宝贝吧~" />
      
      <template #footer>
        <div class="cart-footer">
          <div class="total-box">
            <span style="font-size: 14px; color: #666;">合计：</span>
            <span class="total-price">￥{{ cartTotal.toFixed(2) }}</span>
          </div>
          <el-button type="danger" size="large" @click="handleCheckout" class="checkout-btn">
            去结算 ({{ cartList.length }}件)
          </el-button>
        </div>
      </template>
    </el-drawer>

  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ShoppingCart, Star, Refresh, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStr = localStorage.getItem('currentUser')
const currentUser = userStr ? JSON.parse(userStr) : null
const currentUserId = ref(currentUser ? currentUser.id : null)
const currentUsername = ref(currentUser ? currentUser.username : '')
const currentUserRole = ref(currentUser ? currentUser.role : 'USER')

const recommendList = ref([])
const loading = ref(false)

// 🌟 购物车状态
const cartVisible = ref(false)
const cartList = ref([])

const cartTotal = computed(() => {
  return cartList.value.reduce((sum, item) => sum + (item.price * item.quantity), 0)
})

// 🌟 购物车逻辑
const openCartDrawer = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录查看购物车！')
    router.push('/login')
    return
  }
  cartVisible.value = true
  fetchCartList()
}

const fetchCartList = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/cart/list/${currentUserId.value}`)
    cartList.value = res.data || []
  } catch (error) {
    console.error('获取购物车失败', error)
  }
}

const removeCartItem = async (cartId) => {
  try {
    await axios.delete(`http://localhost:8080/api/cart/remove/${cartId}`)
    ElMessage.success('已移除')
    fetchCartList()
  } catch (error) {
    ElMessage.error('移除失败')
  }
}

const handleCheckout = () => {
  if (cartList.value.length === 0) return
  ElMessageBox.confirm(
    `您的订单总金额为 ￥${cartTotal.value.toFixed(2)}，确认支付吗？`,
    '微信安全支付',
    { confirmButtonText: '确认支付', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      const res = await axios.post(`http://localhost:8080/api/order/checkout/${currentUserId.value}`)
      if (typeof res.data === 'string' && res.data.includes('失败')) {
        ElMessage.error(res.data)
      } else {
        ElMessage.success('🎉 支付成功！真实交易订单已生成！')
        cartVisible.value = false
        setTimeout(() => {
          router.push('/profile')
        }, 1000)
      }
    } catch (error) {
      ElMessage.error('支付请求失败，请检查后端网络！')
    }
  }).catch(() => {})
}

// 推荐核心逻辑
const fetchRecommendations = async () => {
  loading.value = true
  try {
    if (currentUserId.value) {
      const res = await axios.get(`http://localhost:8080/api/recommend/user/${currentUserId.value}`)
      recommendList.value = res.data || []
    } 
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

const openNewTab = (path) => {
  const routeUrl = router.resolve({ path: path })
  window.open(routeUrl.href, '_blank')
}

const goToDetail = async (id) => {
  if (currentUserId.value) {
    try {
      await axios.post('http://localhost:8080/api/behavior/record', {
        userId: currentUserId.value,
        itemId: id,
        behaviorType: 1 
      })
    } catch (e) {
      console.log('埋点静默失败，不影响跳转')
    }
  }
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

/* 购物车抽屉样式 */
.cart-items-wrapper { padding-bottom: 80px; }
.cart-item { display: flex; align-items: center; gap: 15px; padding: 15px 0; border-bottom: 1px solid #f0f0f0; }
.cart-img { width: 70px; height: 70px; border-radius: 8px; border: 1px solid #eee; flex-shrink: 0; }
.cart-item-info { flex-grow: 1; overflow: hidden; }
.cart-item-name { font-size: 14px; color: #333; margin-bottom: 8px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.cart-item-price { font-size: 16px; font-weight: bold; color: #ff5000; }
.cart-footer { position: absolute; bottom: 0; left: 0; right: 0; background: #fff; padding: 15px 20px; box-shadow: 0 -2px 10px rgba(0,0,0,0.05); display: flex; justify-content: space-between; align-items: center; }
.total-box { display: flex; align-items: baseline; }
.total-price { font-size: 22px; font-weight: bold; color: #ff5000; margin-left: 5px; }
.checkout-btn { width: 140px; font-weight: bold; border-radius: 25px; }
</style>