<template>
  <div class="home-container">
    
    <header class="main-header">
      <div class="logo" @click="window.location.reload()">
        TrendyToy <span>跨境潮玩商城</span>
      </div>

      <div class="top-nav-menu" style="display:flex; gap:20px; margin: 0 40px;">
     <el-button text round size="large" @click="router.push('/')">✨ 猜你喜欢</el-button>
     <el-button type="primary" round size="large">🗂️ 探索全部商品</el-button>
      </div>
      
      <div class="search-box">
        <el-input 
          v-model="searchQuery" 
          placeholder="搜索您心仪的潮玩手办、盲盒、乐高积木..." 
          size="large" 
          clearable
          @clear="fetchToys"
          @keyup.enter="fetchToys"
        >
          <template #append>
            <el-button @click="fetchToys">
               <el-icon><Search /></el-icon>
            </el-button>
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
        <el-button text class="action-item" @click="router.push('/profile')"><el-icon><Star /></el-icon> 收藏</el-button>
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

    <div class="mall-body">
      <aside class="left-sidebar">
        <h3 class="sidebar-title">潮玩分类</h3>
        <el-menu :default-active="activeCategory" class="category-menu" @select="handleCategorySelect">
          <el-menu-item index="">🌐 全部商品库 ({{ globalTotal }})</el-menu-item>
          <el-menu-item v-for="(cat, index) in categoryList" :key="index" :index="cat.name">
            {{ cat.name }} <span class="cat-count">({{ cat.count }})</span>
          </el-menu-item>
        </el-menu>
      </aside>

      <main class="item-display-area">
        <el-carousel v-if="!activeCategory && !searchQuery" height="320px" style="border-radius: 12px; margin-bottom: 25px; box-shadow: 0 4px 12px rgba(0,0,0,0.1);">
          <el-carousel-item v-for="(img, idx) in carouselImages" :key="idx">
            <el-image :src="img" fit="cover" style="width: 100%; height: 100%;" />
          </el-carousel-item>
        </el-carousel>

        <div class="filter-bar" v-if="toyList.length > 0">
          <el-radio-group v-model="sortBy" @change="handleSortChange" size="default">
            <el-radio-button value="default">🌟 综合推荐</el-radio-button>
            <el-radio-button value="priceAsc">📈 价格最低</el-radio-button>
            <el-radio-button value="priceDesc">📉 价格最高</el-radio-button>
          </el-radio-group>
          <span class="result-count" v-if="searchQuery">搜索 "{{ searchQuery }}"，共找到 {{ total }} 件好物</span>
        </div>

        <el-row :gutter="20" v-if="toyList.length > 0">
          <el-col :span="6" v-for="toy in toyList" :key="toy.id" style="margin-bottom: 20px;">
            <el-card shadow="hover" class="toy-card" @click="goToDetail(toy.id)">
              <div class="img-container">
                <el-image :src="toy.imageUrl" fit="cover" lazy class="toy-img" />
              </div>
              <div class="toy-info">
                <h4 class="toy-name" :title="toy.name">{{ toy.name }}</h4>
                <div class="card-footer">
                  <span class="price">￥{{ toy.currentPrice }}</span>
                  <el-tag size="small" type="info">{{ toy.ipSeries.replace(/[^\u4e00-\u9fa5]/g, '') }}</el-tag>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-empty v-else description="没有找到相关潮玩，换个关键词搜搜看吧~" />

        <div class="pagination-box" v-if="total > 0">
          <el-pagination background layout="prev, pager, next" :current-page="page" :page-size="limit" :total="total" @current-change="handlePageChange" />
        </div>
      </main>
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { Search, ShoppingCart, Star, StarFilled, MagicStick, Delete, ArrowLeft, Check, DocumentChecked } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const userStr = localStorage.getItem('currentUser')
const currentUser = userStr ? JSON.parse(userStr) : null
const currentUserId = ref(currentUser ? currentUser.id : null)
const currentUsername = ref(currentUser ? currentUser.username : '')
const currentUserRole = ref(currentUser ? currentUser.role : 'USER')

const goToProfile = () => {
  router.push('/profile')
}

const toyList = ref([])
const categoryList = ref([])
const globalTotal = ref(0)
const total = ref(0)
const page = ref(1)
const limit = ref(16)
const searchQuery = ref('')
const activeCategory = ref('')
const sortBy = ref('default')

// 🌟 购物车相关状态
const cartVisible = ref(false)
const cartList = ref([])

const carouselImages = ref([
  'https://images.unsplash.com/photo-1608889175123-8ee362201f81?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1599623560574-39d485900c95?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1558060370-d644479cb6f7?auto=format&fit=crop&w=1200&q=80'
])

// 🌟 计算购物车总价
const cartTotal = computed(() => {
  return cartList.value.reduce((sum, item) => sum + (item.price * item.quantity), 0)
})

// 🌟 唤起购物车抽屉，并从后端拉取数据
const openCartDrawer = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('请先登录查看购物车！')
    router.push('/login')
    return
  }
  cartVisible.value = true
  fetchCartList()
}

// 获取购物车列表
const fetchCartList = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/cart/list/${currentUserId.value}`)
    cartList.value = res.data || []
  } catch (error) {
    console.error('获取购物车失败', error)
  }
}

// 移出购物车
const removeCartItem = async (cartId) => {
  try {
    await axios.delete(`http://localhost:8080/api/cart/remove/${cartId}`)
    ElMessage.success('已移除')
    fetchCartList() // 重新刷数据
  } catch (error) {
    ElMessage.error('移除失败')
  }
}

// 🌟 修复点1：真实的结算流转
// 🌟 接入真实后端：去结算生成真实订单
const handleCheckout = () => {
  if (cartList.value.length === 0) return
  ElMessageBox.confirm(
    `您的订单总金额为 ￥${cartTotal.value.toFixed(2)}，确认支付吗？`,
    '微信安全支付',
    { confirmButtonText: '确认支付', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      // 🌟 核心：向 Java 后端发起真实的结算请求！
      const res = await axios.post(`http://localhost:8080/api/order/checkout/${currentUserId.value}`)
      
      if (typeof res.data === 'string' && res.data.includes('失败')) {
        ElMessage.error(res.data)
      } else {
        ElMessage.success('🎉 支付成功！真实交易订单已生成！')
        cartVisible.value = false // 关掉购物车抽屉
        
        // 丝滑跳转到个人资产中心看订单！
        setTimeout(() => {
         router.push('/profile')
        }, 1000)
      }
    } catch (error) {
      ElMessage.error('支付请求失败，请检查后端网络！')
    }
  }).catch(() => {})
}

// ---------------- 以下为原有的基础逻辑 ----------------

const openNewTab = (path) => {
  const routeUrl = router.resolve({ path: path })
  window.open(routeUrl.href, '_blank')
}

// 🌟 修复点2：消除重复并指向真实的个人中心
const goToDetail = async (id) => {
  if (currentUserId.value) {
    try {
      await axios.post('http://localhost:8080/api/behavior/record', {
        userId: currentUserId.value,
        itemId: id,
        behaviorType: 1 
      })
    } catch (e) {}
  }
  window.open(router.resolve({ path: `/item/${id}` }).href, '_blank')
}

const handleSortChange = () => {
  page.value = 1
  fetchToys()
}

const fetchToys = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/toy/list', {
      params: { page: page.value, size: limit.value, keyword: searchQuery.value, ipSeries: activeCategory.value, sortBy: sortBy.value }
    })
    toyList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) { console.error('加载商品失败', error) }
}

const fetchCategories = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/toy/categories')
    categoryList.value = res.data || []
    globalTotal.value = categoryList.value.reduce((sum, item) => sum + item.count, 0)
  } catch (error) { console.error('加载分类失败', error) }
}

const handleCategorySelect = (index) => { activeCategory.value = index; page.value = 1; fetchToys() }
const handlePageChange = (newPage) => { page.value = newPage; fetchToys(); window.scrollTo({ top: 0, behavior: 'smooth' }) }
const logout = () => { localStorage.removeItem('currentUser'); window.location.reload() }

onMounted(() => { fetchCategories(); fetchToys() })
</script>

<style scoped>
.home-container { background-color: #f7f9fa; min-height: 100vh; font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; }
.main-header { display: flex; align-items: center; justify-content: space-between; padding: 15px 40px; background: #fff; box-shadow: 0 2px 12px rgba(0,0,0,0.04); position: sticky; top: 0; z-index: 1000; }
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
.mall-body { max-width: 1380px; margin: 25px auto 0; display: flex; gap: 25px; padding: 0 20px; }
.left-sidebar { width: 240px; background: #fff; border-radius: 12px; padding: 20px 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.02); height: max-content; flex-shrink: 0; }
.sidebar-title { font-size: 16px; font-weight: bold; color: #333; margin: 0 0 15px 15px; padding-left: 8px; border-left: 3.5px solid #ff5000; }
.category-menu { border-right: none; }
:deep(.el-menu-item) { border-radius: 8px; height: 45px; line-height: 45px; margin-bottom: 4px; font-size: 14px; }
:deep(.el-menu-item.is-active) { background-color: #fff0e6 !important; color: #ff5000 !important; font-weight: bold; }
.cat-count { color: #aaa; font-size: 12px; margin-left: auto; }
.item-display-area { flex-grow: 1; }
.filter-bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; background: #fff; padding: 12px 20px; border-radius: 12px; box-shadow: 0 1px 4px rgba(0,0,0,0.03); }
.result-count { font-size: 13px; color: #999; }
.toy-card { border: none; border-radius: 12px; overflow: hidden; cursor: pointer; transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1); background: #fff; }
.toy-card:hover { transform: translateY(-6px); box-shadow: 0 12px 20px rgba(0,0,0,0.08) !important; }
.img-container { width: 100%; height: 210px; background: #fafafa; display: flex; align-items: center; justify-content: center; }
.toy-img { width: 100%; height: 100%; transition: transform 0.5s; }
.toy-card:hover .toy-img { transform: scale(1.04); }
.toy-info { padding: 14px; }
.toy-name { font-size: 13.5px; color: #333; font-weight: 600; line-height: 1.4; height: 38px; margin: 0 0 10px 0; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 2; overflow: hidden; }
.card-footer { display: flex; align-items: center; justify-content: space-between; }
.price { color: #ff5000; font-weight: bold; font-size: 18px; }
.pagination-box { display: flex; justify-content: center; margin: 40px 0; }
:deep(.el-pagination.is-background .el-pager li:not(.is-active):hover) { color: #ff5000; }
:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #ff5000 !important; }

/* 🌟 新增：购物车抽屉样式 */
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