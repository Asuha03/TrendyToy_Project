<template>
  <div class="detail-container">
    <header class="main-header">
      <div class="logo" @click="router.push('/')">
        TrendyToy <span>跨境潮玩商城</span>
      </div>
      
      <div class="search-box">
        <el-input 
          v-model="searchQuery" 
          placeholder="搜点什么？按回车返回首页搜索..." 
          size="large" 
          clearable
          @keyup.enter="router.push('/')"
        >
          <template #append>
            <el-button @click="router.push('/')"><el-icon><Search /></el-icon></el-button>
          </template>
        </el-input>
      </div>

      <div class="user-actions">
        <el-button 
          v-if="currentUserRole === 'ADMIN'" 
          type="danger" 
          effect="dark"
          class="admin-btn"
          @click="openNewTab('/admin')" 
        >
          📊 控制台大屏
        </el-button>

        <el-button text class="action-item" @click="openCartDrawer">
          <el-icon><ShoppingCart /></el-icon> 购物车
        </el-button>
        <el-button text class="action-item"><el-icon><Star /></el-icon> 收藏</el-button>
        <el-divider direction="vertical" />
        
        <el-dropdown trigger="click" v-if="currentUserId">
          <span class="user-dropdown">
            <el-avatar :size="32" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            <span class="username">{{ currentUsername }}</span>
            <el-tag size="small" :type="currentUserRole === 'ADMIN' ? 'danger' : (currentUserRole === 'SELLER' ? 'warning' : 'info')">
              {{ currentUserRole === 'ADMIN' ? '管理员' : (currentUserRole === 'SELLER' ? '商家' : '买家') }}
            </el-tag>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="goToProfile">个人中心 & 我的订单</el-dropdown-item>
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        
        <el-button v-else type="primary" round size="default" @click="router.push('/login')">
          登录 / 注册
        </el-button>
      </div>
    </header>

    <div class="main-content" v-if="toy">
      <div class="product-intro">
        <div class="image-preview">
          <el-image :src="toy.imageUrl" fit="cover" class="main-img" />
        </div>
        
        <div class="item-info">
          <h1 class="title">{{ toy.name }}</h1>
          <p class="ip-tag">所属品牌/IP：<el-tag effect="dark" type="danger">{{ toy.ipSeries }}</el-tag></p>
          
          <div class="price-panel">
            <div class="price-row">
              <span class="label">二手特惠价</span>
              <span class="current-price">￥{{ toy.currentPrice }}</span>
            </div>
            <div class="price-row" v-if="toy.issuePrice > toy.currentPrice">
              <span class="label">官方发售价</span>
              <span class="old-price">￥{{ toy.issuePrice }}</span>
            </div>
            <div class="sales-info">
              <span>物流：亚马逊海外直邮</span> | <span>保障：假一赔十</span>
            </div>
          </div>

          <div class="action-panel">
            <el-button type="warning" size="large" class="buy-btn" @click="addToCart">加入购物车</el-button>
            <el-button type="danger" size="large" class="buy-btn" @click="handleBuyNow">立即购买</el-button>
            
            <el-button 
              :type="isFavorited ? 'warning' : 'default'" 
              size="large" 
              plain 
              @click="toggleFavorite"
              style="margin-left: 15px; width: 120px;"
            >
              <el-icon style="margin-right: 5px;">
                <StarFilled v-if="isFavorited" />
                <Star v-else />
              </el-icon>
              {{ isFavorited ? '已收藏' : '加入收藏' }}
            </el-button>
          </div>
        </div>
      </div>

      <div class="product-details">
        <el-tabs v-model="activeTab" class="custom-tabs">
          <el-tab-pane label="商品详情" name="details">
            <div class="desc-content">{{ toy.description || '该商品暂无详细描述。' }}</div>
          </el-tab-pane>
          <el-tab-pane :label="`买家评价 (${commentList.length})`" name="reviews">
            <div v-if="commentList.length > 0" class="review-list">
              <div v-for="comment in commentList" :key="comment.id" class="review-item">
                <div class="review-header">
                  <el-avatar :size="32" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
                  <span class="reviewer-name">亚马逊买家 ID: {{ comment.userId }}</span>
                  <el-rate v-model="comment.rating" disabled show-score text-color="#ff9900" />
                  <span class="review-time">{{ new Date(comment.commentTime).toLocaleDateString() }}</span>
                </div>
                <div class="review-content">{{ comment.reviewText }}</div>
                <el-divider border-style="dashed" />
              </div>
            </div>
            <el-empty v-else description="这件潮玩太神秘了，暂时还没有买家留下评价哦~" />
          </el-tab-pane>
        </el-tabs>
      </div>

      <div class="recommend-section">
        <h3 class="section-title">
          <el-icon color="#ff5000" style="margin-right: 5px;"><MagicStick /></el-icon> 
          猜你喜欢 (看了该商品的用户还看了)
        </h3>
        <el-row :gutter="20" v-if="recommendList.length > 0">
          <el-col :span="4" v-for="rec in recommendList" :key="rec.id">
            <el-card shadow="hover" class="rec-card" @click="goToDetail(rec.id)" :body-style="{ padding: '10px' }">
              <el-image :src="rec.imageUrl" class="rec-img" fit="cover" lazy />
              <div class="rec-info">
                <p class="rec-title" :title="rec.name">{{ rec.name }}</p>
                <p class="rec-price">￥{{ rec.currentPrice }}</p>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-else description="算法引擎还在学习中，暂无相似推荐哦~" />
      </div>

    </div>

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
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
// 🌟 核心修复点：将多行 import 合并为一行，绝不重复声明
import { Search, ShoppingCart, Star, StarFilled, MagicStick, Delete, ArrowLeft, Check, DocumentChecked } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 🌟 新增：收藏状态变量
const isFavorited = ref(false)

// 🌟 新增：检查当前商品是否被收藏
const checkFavoriteStatus = async () => {
  if (!currentUserId.value || !toy.value) return
  try {
    const res = await axios.get('http://localhost:8080/api/favorite/check', {
      params: { userId: currentUserId.value, itemId: toy.value.id }
    })
    isFavorited.value = res.data
  } catch (e) {
    console.error('获取收藏状态失败')
  }
}

// 🌟 新增：点击切换收藏
const toggleFavorite = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录后再收藏哦！')
    router.push('/login')
    return
  }
  try {
    const res = await axios.post(`http://localhost:8080/api/favorite/toggle?userId=${currentUserId.value}&itemId=${toy.value.id}`)
    ElMessage.success(res.data)
    isFavorited.value = !isFavorited.value // 切换前端按钮状态
    
    // 埋点：记录一次收藏行为 (behaviorType = 2)
    axios.post('http://localhost:8080/api/behavior/record', {
      userId: currentUserId.value,
      itemId: toy.value.id,
      behaviorType: 2 // 1是浏览，2是收藏
    }).catch(()=>{})
    
  } catch (error) {
    ElMessage.error('操作失败，请重试！')
  }
}

// 🌟 别忘了在原本拉取商品详情的最后，调用一下 check 函数！
const fetchToyDetail = async () => {
  // ... (你原来的请求代码)
  // 请求成功并在 toy.value 赋值后，加上这句：
  checkFavoriteStatus() 
}

const route = useRoute()
const router = useRouter()

// 🌟 全局 Header 状态
const searchQuery = ref('')
const userStr = localStorage.getItem('currentUser')
const currentUser = userStr ? JSON.parse(userStr) : null
const currentUserId = ref(currentUser ? currentUser.id : null)
const currentUsername = ref(currentUser ? currentUser.username : '')
const currentUserRole = ref(currentUser ? currentUser.role : 'USER')

// 🌟 购物车状态
const cartVisible = ref(false)
const cartList = ref([])

// 🌟 商品详情状态
const toy = ref(null)
const activeTab = ref('details')
const recommendList = ref([]) 
const commentList = ref([])   

// ================== 购物车逻辑 ==================
const cartTotal = computed(() => {
  return cartList.value.reduce((sum, item) => sum + (item.price * item.quantity), 0)
})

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
  } catch (error) { console.error('获取购物车失败', error) }
}

const addToCart = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('哎呀，请先登录才能加入购物车哦！')
    router.push('/login')
    return
  }
  try {
    const res = await axios.post('http://localhost:8080/api/cart/add', {
      userId: currentUserId.value,
      itemId: toy.value.id,
      quantity: 1
    })
    ElMessage.success(res.data || '✅ 成功加入购物车！')
    // 如果抽屉是开着的，顺便刷新一下
    if(cartVisible.value) fetchCartList()
  } catch (error) {
    ElMessage.error('网络请求失败，请检查后端服务！')
  }
}

const removeCartItem = async (cartId) => {
  try {
    await axios.delete(`http://localhost:8080/api/cart/remove/${cartId}`)
    ElMessage.success('已移除')
    fetchCartList() 
  } catch (error) { ElMessage.error('移除失败') }
}

// 🌟 修复点 1：将详情页的去结算，换成真正对接后端的支付接口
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

// 🌟 修复点 2：新增“立即购买”绝杀逻辑
const handleBuyNow = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录再购买哦！')
    router.push('/login')
    return
  }
  try {
    // 1. 系统默默把它加进购物车
    await axios.post('http://localhost:8080/api/cart/add', {
      userId: currentUserId.value,
      itemId: toy.value.id,
      quantity: 1
    })
    // 2. 瞬间刷新购物车数据
    await fetchCartList()
    // 3. 直接拉起结算收银台！
    handleCheckout()
  } catch (error) {
    ElMessage.error('系统繁忙，购买失败！')
  }
}

// ================== 详情与全局逻辑 ==================
const loadPageData = async (id) => {
  try {
    const resDetail = await axios.get(`http://localhost:8080/api/toy/detail?id=${id}`)
    toy.value = resDetail.data
    const resRec = await axios.get(`http://localhost:8080/api/toy/recommend/similar?itemId=${id}`)
    recommendList.value = resRec.data
    const resComments = await axios.get(`http://localhost:8080/api/toy/comments?itemId=${id}`)
    commentList.value = resComments.data || []
    
    // 🌟 在数据加载完毕后，检查是否已收藏
    checkFavoriteStatus()
  } catch (error) { console.error('数据加载失败', error) }
}

const openNewTab = (path) => {
  const routeUrl = router.resolve({ path: path })
  window.open(routeUrl.href, '_blank')
}

const goToDetail = (id) => openNewTab(`/item/${id}`)

const goToProfile = () => router.push('/profile')

const logout = () => { localStorage.removeItem('currentUser'); window.location.reload() }

watch(() => route.params.id, (newId) => {
  if (newId) {
    window.scrollTo({ top: 0, behavior: 'smooth' })
    loadPageData(newId)
    activeTab.value = 'details'
  }
})

onMounted(() => {
  loadPageData(route.params.id)
})
</script>

<style scoped>
.detail-container { background-color: #f4f4f4; min-height: 100vh; padding-bottom: 50px; }

/* 复用 Header 样式 */
.main-header { display: flex; align-items: center; justify-content: space-between; padding: 15px 40px; background: #fff; box-shadow: 0 2px 12px rgba(0,0,0,0.04); position: sticky; top: 0; z-index: 1000; margin-bottom: 20px;}
.logo { font-size: 22px; font-weight: 900; color: #ff5000; cursor: pointer; letter-spacing: 1px; }
.logo span { font-size: 13px; color: #666; font-weight: normal; margin-left: 5px; border-left: 1px solid #ccc; padding-left: 8px; }
.search-box { flex: 1; max-width: 550px; margin: 0 40px; }
:deep(.el-input-group__append) { background-color: #ff5000; color: #fff; border-color: #ff5000; border-radius: 0 20px 20px 0; }
:deep(.el-input__wrapper) { border-radius: 20px 0 0 20px; box-shadow: 0 0 0 1px #dcdfe6 inset !important; }
.user-actions { display: flex; align-items: center; gap: 10px; }
.action-item { font-size: 14px; color: #444; }
.admin-btn { font-weight: bold; animation: pulse 2s infinite; background: linear-gradient(135deg, #ff4d4f, #f5222d); border: none; }
@keyframes pulse { 0% { box-shadow: 0 0 0 0 rgba(245, 34, 45, 0.4); } 70% { box-shadow: 0 0 0 10px rgba(245, 34, 45, 0); } 100% { box-shadow: 0 0 0 0 rgba(245, 34, 45, 0); } }
.user-dropdown { display: flex; align-items: center; gap: 8px; cursor: pointer; outline: none; padding: 4px 8px; border-radius: 20px; transition: background 0.3s; }
.user-dropdown:hover { background: #f5f5f5; }
.username { font-weight: bold; color: #333; font-size: 14px; max-width: 90px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

/* 详情页主体样式 */
.main-content { max-width: 1200px; margin: 0 auto; }
.product-intro { display: flex; background: #fff; padding: 30px; border-radius: 12px; gap: 40px; margin-bottom: 20px; box-shadow: 0 1px 5px rgba(0,0,0,0.05);}
.image-preview { width: 400px; height: 400px; border: 1px solid #eee; border-radius: 8px; overflow: hidden; flex-shrink: 0;}
.main-img { width: 100%; height: 100%; }
.item-info { flex-grow: 1; display: flex; flex-direction: column;}
.title { font-size: 22px; font-weight: bold; color: #333; line-height: 1.4; margin-top: 0; }
.ip-tag { color: #666; margin-bottom: 20px; font-size: 14px;}
.price-panel { background: #fff5f0; padding: 20px; border-radius: 8px; margin-bottom: auto; }
.price-row { display: flex; align-items: baseline; margin-bottom: 10px; }
.label { color: #999; width: 80px; font-size: 14px; }
.current-price { color: #ff5000; font-size: 32px; font-weight: bold; }
.old-price { color: #999; text-decoration: line-through; }
.sales-info { margin-top: 15px; font-size: 13px; color: #666; }
.sales-info span { margin-right: 15px; }
.action-panel { display: flex; gap: 20px; margin-top: 30px;}
.buy-btn { width: 180px; font-size: 16px; font-weight: bold; height: 50px;}
.product-details { background: #fff; padding: 20px 30px 40px; border-radius: 12px; min-height: 400px; box-shadow: 0 1px 5px rgba(0,0,0,0.05);}
.desc-content { padding: 20px; line-height: 1.8; color: #444; font-size: 15px; background: #fafafa; border-radius: 8px; border: 1px solid #eee;}
.review-list { padding: 10px 20px; }
.review-item { margin-bottom: 15px; }
.review-header { display: flex; align-items: center; gap: 15px; margin-bottom: 10px; }
.reviewer-name { font-weight: bold; color: #333; font-size: 14px; }
.review-time { color: #999; font-size: 12px; margin-left: auto; }
.review-content { padding-left: 47px; color: #444; line-height: 1.6; font-size: 14px; }
.recommend-section { background: #fff; padding: 20px 30px 40px; border-radius: 12px; margin-top: 20px; box-shadow: 0 1px 5px rgba(0,0,0,0.05);}
.section-title { font-size: 18px; color: #333; border-bottom: 2px solid #ff5000; padding-bottom: 10px; display: flex; align-items: center; margin-bottom: 20px; width: max-content;}
.rec-card { border: none; cursor: pointer; transition: transform 0.2s; background: #fafafa;}
.rec-card:hover { transform: translateY(-5px); box-shadow: 0 6px 16px rgba(0,0,0,0.1) !important; }
.rec-img { width: 100%; height: 160px; border-radius: 4px; }
.rec-info { padding-top: 10px; }
.rec-title { font-size: 13px; color: #333; margin: 0 0 5px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.rec-price { color: #ff5000; font-weight: bold; font-size: 16px; margin: 0; }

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

:deep(.el-tabs__item) { font-size: 16px; height: 50px; line-height: 50px; }
:deep(.el-tabs__item.is-active) { color: #ff5000; font-weight: bold; }
:deep(.el-tabs__active-bar) { background-color: #ff5000; }
</style>