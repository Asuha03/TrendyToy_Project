<template>
  <div class="home-container">
    
    <!-- 🌌 潮流呼吸感导航栏 -->
    <header class="main-header">
      <div class="header-content">
        <div class="brand-zone" @click="window.location.reload()">
          <span class="logo-text">TrendyToy</span>
          <span class="slogan">漫游内心幻想 · 收集每一份热爱</span>
        </div>

        <div class="search-box">
          <div class="custom-search">
            <input type="text" v-model="searchQuery" placeholder="搜索潜藏在深处的潮玩手办..." @keyup.enter="fetchToys">
            <button @click="fetchToys" class="search-btn"><el-icon><Search /></el-icon></button>
          </div>
        </div>

        <div class="user-actions">
          <el-button text class="nav-btn active-nav" @click="router.push('/')">探索宇宙</el-button>
          <el-button text class="nav-btn" @click="router.push('/recommend')">灵感共鸣</el-button>
          
          <el-divider direction="vertical" class="divider-glass" />

          <el-button v-if="currentUserRole === 'ADMIN'" type="danger" round class="admin-btn" @click="openNewTab('/admin')">
            <el-icon><DataLine /></el-icon> 指挥中心
          </el-button>

          <el-button circle class="icon-btn" @click="openCartDrawer"><el-icon><ShoppingCart /></el-icon></el-button>
          <el-button circle class="icon-btn" @click="router.push('/profile')"><el-icon><Star /></el-icon></el-button>
          
          <el-dropdown trigger="click" v-if="currentUserId">
            <div class="user-avatar-wrap">
              <img src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" class="trendy-avatar">
            </div>
            <template #dropdown>
              <el-dropdown-menu class="custom-dropdown">
                <div class="dropdown-header">
                  <strong>{{ currentUsername }}</strong>
                  <span class="role-badge">{{ currentUserRole === 'ADMIN' ? '造梦师(Admin)' : '漫游者(User)' }}</span>
                </div>
                <el-dropdown-item @click="goToProfile">我的数字资产</el-dropdown-item>
                <el-dropdown-item @click="logout" divided style="color: #ff4d4f;">脱离当前位面 (退出)</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          
          <el-button v-else round class="login-btn" @click="router.push('/login')">登入幻境</el-button>
        </div>
      </div>
    </header>

    <div class="mall-body">
      <!-- 🎨 抛弃老套 Menu，改为悬浮潮玩舱 -->
      <aside class="left-sidebar">
        <h3 class="sidebar-title">🪐 维度分类</h3>
        <ul class="trendy-cat-list">
          <li :class="['cat-item', activeCategory === '' ? 'active' : '']" @click="handleCategorySelect('')">
            <span class="cat-name">全景视界</span>
            <span class="cat-count">{{ globalTotal }}</span>
          </li>
          <li v-for="(cat, index) in categoryList" :key="index" 
              :class="['cat-item', activeCategory === cat.name ? 'active' : '']" 
              @click="handleCategorySelect(cat.name)">
            <span class="cat-name">{{ cat.name }}</span>
            <span class="cat-count">{{ cat.count }}</span>
          </li>
        </ul>
      </aside>

      <main class="item-display-area">
        <!-- 🖼️ 修复轮播图，使用稳定加载的国内高质量占位图 -->
        <!-- 🖼️ 修复版：图文沉浸式轮播图 (带内阴影与悬浮文案) -->
        <el-carousel v-if="!activeCategory && !searchQuery" height="420px" class="trendy-carousel" :interval="6000">
          <el-carousel-item v-for="(banner, idx) in carouselBanners" :key="idx">
            <div class="banner-wrapper">
              <img :src="banner.img" class="banner-img" />
              <div class="banner-overlay"></div>
              <div class="banner-content">
                <el-tag effect="dark" round color="#f72585" style="border:none; margin-bottom: 15px; font-weight: bold;">
                  {{ banner.tag }}
                </el-tag>
                <h2 class="banner-title">{{ banner.title }}</h2>
                <p class="banner-subtitle">{{ banner.subtitle }}</p>
                <el-button round class="banner-btn">潜入探索</el-button>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>

        <div class="filter-bar" v-if="toyList.length > 0">
          <div class="filter-tabs">
            <span :class="['filter-tab', sortBy === 'default' ? 'active' : '']" @click="sortBy = 'default'; handleSortChange()">综合排序</span>
            <span :class="['filter-tab', sortBy === 'priceAsc' ? 'active' : '']" @click="sortBy = 'priceAsc'; handleSortChange()">价格由低到高</span>
            <span :class="['filter-tab', sortBy === 'priceDesc' ? 'active' : '']" @click="sortBy = 'priceDesc'; handleSortChange()">价格由高到低</span>
          </div>
          <span class="result-count" v-if="searchQuery">捕获到 <span class="highlight">{{ total }}</span> 个 "{{ searchQuery }}" 相关的灵感</span>
        </div>

        <el-row :gutter="24" v-if="toyList.length > 0">
          <el-col :span="6" v-for="toy in toyList" :key="toy.id" style="margin-bottom: 30px;">
            <div class="trendy-card" @click="goToDetail(toy.id)">
              <div class="img-container">
                <el-image :src="toy.imageUrl" fit="cover" lazy class="toy-img">
                  <template #placeholder><div class="img-loading"></div></template>
                </el-image>
                <div class="ip-badge">{{ toy.ipSeries.replace(/[^\u4e00-\u9fa5]/g, '') }}</div>
              </div>
              <div class="toy-info">
                <h4 class="toy-name" :title="toy.name">{{ toy.name }}</h4>
                <div class="card-footer">
                  <span class="price"><span class="currency">￥</span>{{ toy.currentPrice }}</span>
                  <div class="buy-btn-icon"><el-icon><ShoppingCart /></el-icon></div>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
        
        <el-empty v-else description="这片区域犹如深空般静谧，未发现任何踪迹..." image-size="250" />

        <div class="pagination-box" v-if="total > 0">
          <el-pagination background layout="prev, pager, next" :current-page="page" :page-size="limit" :total="total" @current-change="handlePageChange" />
        </div>
      </main>
    </div>

    <!-- 🛍️ 购物车抽屉保持原样逻辑 -->
    <el-drawer v-model="cartVisible" title="🛒 灵感储备库" size="420px" :with-header="true">
      <div v-if="cartList.length > 0" class="cart-items-wrapper">
        <div v-for="item in cartList" :key="item.cartId" class="cart-item">
          <el-image :src="item.imageUrl" fit="cover" class="cart-img" />
          <div class="cart-item-info">
            <div class="cart-item-name" :title="item.name">{{ item.name }}</div>
            <div class="cart-item-price">￥{{ item.price }} <span class="qty">x {{ item.quantity }}</span></div>
          </div>
          <el-button type="danger" circle size="small" icon="Delete" plain @click="removeCartItem(item.cartId)" />
        </div>
      </div>
      <el-empty v-else description="储备库空空如也，快去收集吧~" />
      <template #footer>
        <div class="cart-footer">
          <div class="total-box"><span>合计：</span><span class="total-price">￥{{ cartTotal.toFixed(2) }}</span></div>
          <el-button class="checkout-btn" @click="handleCheckout">唤醒交易 ({{ cartList.length }}件)</el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 🚀 丝滑回到顶部 -->
    <el-backtop :right="50" :bottom="100" class="trendy-backtop" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { Search, ShoppingCart, Star, Delete, DataLine } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStr = localStorage.getItem('currentUser')
const currentUser = userStr ? JSON.parse(userStr) : null
const currentUserId = ref(currentUser ? currentUser.id : null)
const currentUsername = ref(currentUser ? currentUser.username : '')
const currentUserRole = ref(currentUser ? currentUser.role : 'USER')

const goToProfile = () => { router.push('/profile') }

const toyList = ref([])
const categoryList = ref([])
const globalTotal = ref(0)
const total = ref(0)
const page = ref(1)
const limit = ref(16)
const searchQuery = ref('')
const activeCategory = ref('')
const sortBy = ref('default')

const cartVisible = ref(false)
const cartList = ref([])

// 🌟 使用全球 CDN 代理突破防盗链，搭配充满内心幻想与浪漫主义的文案
const carouselBanners = ref([
  {
    title: 'NEON FANTASY',
    subtitle: '在虚拟与现实的边界，寻找内心的投影',
    tag: '🚀 抽象空间',
    img: 'https://wsrv.nl/?url=images.unsplash.com/photo-1618331835717-801e976710b2&w=1200&h=420&fit=cover'
  },
  {
    title: 'MELODIC REVERIE',
    subtitle: '让机械的心跳，与你的深层频段共鸣',
    tag: '🎧 波段共鸣',
    img: 'https://wsrv.nl/?url=images.unsplash.com/photo-1534423861386-85a16f5d13fd&w=1200&h=420&fit=cover'
  },
  {
    title: 'ROMANTIC ABSTRACTION',
    subtitle: '打破具象的牢笼，重塑潮玩美学边界',
    tag: '🌸 浪漫重构',
    img: 'https://wsrv.nl/?url=images.unsplash.com/photo-1560529870-1efaecfc41db&w=1200&h=420&fit=cover'
  }
])
// 🌟 核心提速引擎：全球 CDN 代理 + 实时动态压缩
const getFastImage = (url) => {
  if (!url) return ''
  // 已经是代理链接则直接返回
  if (url.includes('wsrv.nl')) return url
  // 去除协议头，拼接 wsrv 代理规则，并强制压缩宽度为 400px 提升加载速度
  const rawUrl = url.replace(/^https?:\/\//, '')
  return `https://wsrv.nl/?url=${rawUrl}&w=400&q=75&fit=cover`
}

const cartTotal = computed(() => cartList.value.reduce((sum, item) => sum + (item.price * item.quantity), 0))

const openCartDrawer = async () => {
  if (!currentUserId.value) {
    ElMessage.warning('需要先登录才能查看储备库哦！')
    router.push('/login')
    return
  }
  cartVisible.value = true; fetchCartList()
}
const fetchCartList = async () => { try { const res = await axios.get(`http://localhost:8080/api/cart/list/${currentUserId.value}`); cartList.value = res.data || [] } catch (e) {} }
const removeCartItem = async (cartId) => { try { await axios.delete(`http://localhost:8080/api/cart/remove/${cartId}`); fetchCartList() } catch (e) {} }
const handleCheckout = () => {
  if (cartList.value.length === 0) return
  ElMessageBox.confirm(`共计 ￥${cartTotal.value.toFixed(2)}，是否确认唤醒交易？`, '时空交易网络', { type: 'warning' }).then(async () => {
    try {
      const res = await axios.post(`http://localhost:8080/api/order/checkout/${currentUserId.value}`)
      if (typeof res.data === 'string' && res.data.includes('失败')) { ElMessage.error(res.data) } 
      else { ElMessage.success('交易成功缔结！'); cartVisible.value = false; setTimeout(() => { router.push('/profile') }, 1000) }
    } catch (error) {}
  }).catch(() => {})
}

const openNewTab = (path) => { window.open(router.resolve({ path: path }).href, '_blank') }
const goToDetail = async (id) => {
  if (currentUserId.value) { try { await axios.post('http://localhost:8080/api/behavior/record', { userId: currentUserId.value, itemId: id, behaviorType: 1 }) } catch (e) {} }
  window.open(router.resolve({ path: `/item/${id}` }).href, '_blank')
}

const handleSortChange = () => { page.value = 1; fetchToys() }
const fetchToys = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/toy/list', { params: { page: page.value, size: limit.value, keyword: searchQuery.value, ipSeries: activeCategory.value, sortBy: sortBy.value }})
    toyList.value = res.data.records || []; total.value = res.data.total || 0
  } catch (error) {}
}
const fetchCategories = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/toy/categories')
    categoryList.value = res.data || []; globalTotal.value = categoryList.value.reduce((sum, item) => sum + item.count, 0)
  } catch (error) {}
}
const handleCategorySelect = (index) => { activeCategory.value = index; page.value = 1; fetchToys() }
const handlePageChange = (newPage) => { page.value = newPage; fetchToys(); window.scrollTo({ top: 0, behavior: 'smooth' }) }
const logout = () => { localStorage.removeItem('currentUser'); window.location.reload() }

onMounted(() => { fetchCategories(); fetchToys() })
</script>

<style scoped>
/* 🌌 沉浸式幻境背景 - 新增网格纹理，打破单调 */
.home-container { 
  background-color: #f8f9fa; 
  background-image: 
    /* 🌟 纹理层：加入极细的潮玩风科技网格 */
    linear-gradient(rgba(247, 37, 133, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(247, 37, 133, 0.04) 1px, transparent 1px),
    /* 光晕层：稍微加深一点色彩浓度 */
    radial-gradient(at 0% 0%, rgba(247, 37, 133, 0.12) 0px, transparent 50%),
    radial-gradient(at 100% 0%, rgba(123, 44, 191, 0.12) 0px, transparent 50%),
    radial-gradient(at 100% 100%, rgba(255, 158, 0, 0.12) 0px, transparent 50%);
  /* 前两个是网格大小，后三个是光晕铺满 */
  background-size: 40px 40px, 40px 40px, 100% 100%, 100% 100%, 100% 100%;
  background-attachment: fixed;
  min-height: 100vh; font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; display: flex; flex-direction: column; 
}
/* 🖼️ 修复轮播图被压扁的问题：使用 absolute 强制撑开，并居中排版 */
.banner-wrapper { 
  position: absolute; /* 🌟 核心：脱离文档流，强制撑满父级 */
  inset: 0; 
  width: 100%; 
  height: 100%; 
  display: flex; 
  flex-direction: column; 
  justify-content: center; 
  align-items: flex-start; 
  padding: 0 80px; 
  overflow: hidden; 
}
.banner-wrapper::after { content: ''; position: absolute; right: -50px; top: -50px; width: 300px; height: 300px; background: rgba(255,255,255,0.15); border-radius: 50%; filter: blur(40px); }
.banner-content { position: relative; z-index: 2; color: #fff; }
.banner-title { font-size: 46px; font-weight: 900; margin: 0 0 15px 0; letter-spacing: 2px; text-shadow: 0 4px 15px rgba(0,0,0,0.3); font-style: italic; }
.banner-subtitle { font-size: 20px; font-weight: 600; margin: 0 0 30px 0; opacity: 0.9; letter-spacing: 2px; }
.banner-btn { background: rgba(255,255,255,0.2); color: #fff; border: 1px solid rgba(255,255,255,0.5); font-weight: 800; padding: 12px 35px; backdrop-filter: blur(5px); transition: 0.3s; }
.banner-btn:hover { background: #fff; color: #333; transform: scale(1.05); }

/* 🌟 极致的玻璃拟物态导航栏 - 完美无缝融入背景 */
.main-header { 
  position: sticky; 
  top: 0; 
  z-index: 1000; 
  background: rgba(255, 255, 255, 0.15); /* 透明度调低，让光晕透过来 */
  backdrop-filter: blur(25px); 
  -webkit-backdrop-filter: blur(25px); 
  border-bottom: none; /* 🌟 核心：去掉割裂的底边框 */
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.02); /* 用极度柔和的阴影代替实线边框 */
  transition: all 0.3s;
}
.header-content { max-width: 1440px; margin: 0 auto; display: flex; align-items: center; justify-content: space-between; padding: 12px 20px; }

/* 品牌与口号 */
.brand-zone { display: flex; align-items: baseline; cursor: pointer; }
.logo-text { font-size: 28px; font-weight: 900; background: linear-gradient(135deg, #7b2cbf, #f72585, #ff9e00); -webkit-background-clip: text; -webkit-text-fill-color: transparent; letter-spacing: -0.5px; }
.slogan { font-size: 13px; color: #9a9a9a; font-weight: 600; margin-left: 15px; letter-spacing: 2px; }

/* 沉浸式搜索框 */
.search-box { flex: 1; max-width: 450px; margin: 0 30px; }
.custom-search { display: flex; align-items: center; background: #ebedf0; border-radius: 30px; padding: 4px 6px; transition: all 0.3s ease; border: 2px solid transparent; }
.custom-search:focus-within { background: #fff; border-color: #f72585; box-shadow: 0 0 15px rgba(247, 37, 133, 0.15); }
.custom-search input { flex: 1; border: none; background: transparent; padding: 10px 15px; outline: none; font-size: 14px; color: #333; }
.search-btn { background: #f72585; border: none; color: #fff; width: 38px; height: 38px; border-radius: 50%; display: flex; align-items: center; justify-content: center; cursor: pointer; transition: 0.3s; }
.search-btn:hover { transform: scale(1.05); background: #7b2cbf; }

/* 用户操作区 */
.user-actions { display: flex; align-items: center; gap: 10px; }
.nav-btn { font-size: 15px; font-weight: 600; color: #555; }
.nav-btn.active-nav { color: #f72585; }
.nav-btn:hover { color: #7b2cbf; background: transparent; }
.divider-glass { border-color: rgba(0,0,0,0.1); height: 20px; margin: 0 10px; }
.icon-btn { border: none; background: #f0f2f5; color: #555; font-size: 16px; transition: 0.3s; }
.icon-btn:hover { background: #e0e3e7; color: #f72585; transform: translateY(-2px); }

/* 用户头像与菜单 */
.user-avatar-wrap { width: 42px; height: 42px; border-radius: 50%; padding: 3px; background: linear-gradient(135deg, #f72585, #7b2cbf); cursor: pointer; transition: transform 0.3s; }
.user-avatar-wrap:hover { transform: scale(1.05); }
.trendy-avatar { width: 100%; height: 100%; border-radius: 50%; border: 2px solid #fff; object-fit: cover; }
.custom-dropdown { border-radius: 16px; padding: 10px; box-shadow: 0 10px 40px rgba(0,0,0,0.1); }
.dropdown-header { padding: 10px 15px; border-bottom: 1px solid #eee; margin-bottom: 5px; display: flex; flex-direction: column; gap: 5px; }
.role-badge { font-size: 12px; color: #f72585; background: rgba(247,37,133,0.1); padding: 2px 8px; border-radius: 10px; width: fit-content; }

/* 🚀 主体布局 */
.mall-body { max-width: 1440px; margin: 30px auto; display: flex; gap: 30px; padding: 0 20px; flex: 1; width: 100%; box-sizing: border-box; }

/* 🪐 维度侧边栏 (替代原生老土菜单) */
.left-sidebar { width: 240px; flex-shrink: 0; }
.sidebar-title { font-size: 16px; font-weight: 800; color: #1a1a1a; margin: 0 0 20px 0; letter-spacing: 2px; }
.trendy-cat-list { list-style: none; padding: 0; margin: 0; display: flex; flex-direction: column; gap: 8px; }
.cat-item { display: flex; justify-content: space-between; align-items: center; padding: 14px 20px; border-radius: 16px; background: #fff; cursor: pointer; transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1); color: #666; font-weight: 600; font-size: 14px; box-shadow: 0 2px 10px rgba(0,0,0,0.01); }
.cat-item:hover { transform: translateX(8px); background: #fffafc; color: #f72585; box-shadow: 0 4px 15px rgba(247,37,133,0.08); }
.cat-item.active { background: linear-gradient(135deg, #7b2cbf, #f72585); color: #fff; box-shadow: 0 8px 20px rgba(123, 44, 191, 0.3); transform: translateX(8px); }
.cat-item.active .cat-count { background: rgba(255,255,255,0.2); color: #fff; }
.cat-count { font-size: 12px; background: #f0f2f5; padding: 2px 8px; border-radius: 10px; color: #999; transition: 0.3s; }

.item-display-area { flex-grow: 1; overflow: hidden; }

/* 🖼️ 沉浸式轮播 */
.trendy-carousel { border-radius: 24px; margin-bottom: 30px; overflow: hidden; box-shadow: 0 20px 40px rgba(0,0,0,0.08); }
.carousel-img-wrapper { width: 100%; height: 100%; position: relative; }
.carousel-img { width: 100%; height: 100%; object-fit: cover; }
.carousel-overlay { position: absolute; inset: 0; background: linear-gradient(to top, rgba(0,0,0,0.3) 0%, transparent 40%); pointer-events: none; }

/* 🎛️ 潮流过滤条 */
.filter-bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 25px; padding: 0 10px; }
.filter-tabs { display: flex; gap: 20px; }
.filter-tab { font-size: 15px; font-weight: 600; color: #888; cursor: pointer; position: relative; padding-bottom: 6px; transition: 0.3s; }
.filter-tab:hover { color: #333; }
.filter-tab.active { color: #f72585; }
.filter-tab.active::after { content: ''; position: absolute; bottom: 0; left: 50%; transform: translateX(-50%); width: 20px; height: 3px; background: #f72585; border-radius: 3px; }
.result-count { font-size: 13px; color: #999; background: #fff; padding: 6px 16px; border-radius: 20px; box-shadow: 0 2px 10px rgba(0,0,0,0.02); }
.highlight { color: #f72585; font-weight: 900; font-size: 16px; }

/* 📦 无边界悬浮卡片 */
.trendy-card { background: #fff; border-radius: 24px; overflow: hidden; cursor: pointer; transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275); position: relative; box-shadow: 0 4px 15px rgba(0,0,0,0.03); }
.trendy-card:hover { transform: translateY(-12px); box-shadow: 0 20px 40px rgba(123, 44, 191, 0.12); }
.img-container { width: 100%; height: 260px; position: relative; overflow: hidden; background: #f8f9fa; }
.toy-img { width: 100%; height: 100%; transition: transform 0.8s ease; }
.trendy-card:hover .toy-img { transform: scale(1.1); }
.ip-badge { position: absolute; top: 15px; left: 15px; background: rgba(255,255,255,0.9); backdrop-filter: blur(4px); color: #7b2cbf; font-size: 12px; font-weight: 800; padding: 6px 12px; border-radius: 12px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); z-index: 2; }
.toy-info { padding: 20px; }
.toy-name { font-size: 15px; color: #1a1a1a; font-weight: 800; line-height: 1.5; height: 45px; margin: 0 0 15px 0; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 2; overflow: hidden; }
.card-footer { display: flex; align-items: center; justify-content: space-between; }
.price { color: #f72585; font-weight: 900; font-size: 22px; letter-spacing: -0.5px; }
.currency { font-size: 14px; margin-right: 2px; }
.buy-btn-icon { width: 36px; height: 36px; border-radius: 50%; background: #f4f5f9; display: flex; align-items: center; justify-content: center; color: #555; transition: 0.3s; }
.trendy-card:hover .buy-btn-icon { background: #f72585; color: #fff; transform: rotate(-10deg); }

.img-loading { width: 100%; height: 100%; background: linear-gradient(90deg, #f0f2f5 25%, #e6e8eb 50%, #f0f2f5 75%); background-size: 200% 100%; animation: loading 1.5s infinite; }
@keyframes loading { 0% { background-position: 200% 0; } 100% { background-position: -200% 0; } }

/* 分页与组件补充 */
.pagination-box { display: flex; justify-content: center; margin: 60px 0; }
:deep(.el-pagination.is-background .el-pager li.is-active) { background-color: #f72585 !important; border-radius: 8px; }

.cart-items-wrapper { padding-bottom: 80px; }
.cart-item { display: flex; align-items: center; gap: 15px; padding: 15px 0; border-bottom: 1px solid #f0f0f0; }
.cart-img { width: 75px; height: 75px; border-radius: 12px; }
.cart-item-info { flex-grow: 1; }
.cart-item-name { font-size: 14px; font-weight: 800; color: #333; margin-bottom: 8px; }
.cart-item-price { font-size: 16px; font-weight: 900; color: #f72585; }
.qty { color: #999; font-size: 12px; font-weight: normal; margin-left: 8px; }
.cart-footer { position: absolute; bottom: 0; left: 0; right: 0; background: #fff; padding: 15px 25px; box-shadow: 0 -10px 30px rgba(0,0,0,0.05); display: flex; justify-content: space-between; align-items: center; }
.total-price { font-size: 26px; font-weight: 900; color: #f72585; }
.checkout-btn { background: linear-gradient(135deg, #7b2cbf, #f72585); color: #fff; border: none; padding: 12px 30px; border-radius: 30px; font-weight: 800; box-shadow: 0 4px 15px rgba(247, 37, 133, 0.3); transition: 0.3s; }
.checkout-btn:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(247, 37, 133, 0.5); }

.trendy-backtop { background: #fff; color: #f72585; box-shadow: 0 10px 30px rgba(0,0,0,0.1); border-radius: 50%; }
/* 🖼️ 图文沉浸式 Banner 样式 */
.trendy-carousel { border-radius: 24px; margin-bottom: 35px; box-shadow: 0 20px 40px rgba(0,0,0,0.08); overflow: hidden; }
.banner-wrapper { position: absolute; inset: 0; width: 100%; height: 100%; display: flex; flex-direction: column; justify-content: center; align-items: flex-start; padding: 0 80px; overflow: hidden; }
.banner-img { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; z-index: 0; transition: transform 6s ease-out; }
.banner-wrapper:hover .banner-img { transform: scale(1.05); } /* 缓慢放大的呼吸感 */
.banner-overlay { position: absolute; inset: 0; background: linear-gradient(to right, rgba(0,0,0,0.85) 0%, rgba(0,0,0,0.4) 45%, transparent 100%); z-index: 1; }
.banner-content { position: relative; z-index: 2; color: #fff; max-width: 600px; animation: slideUp 0.8s ease-out; }
.banner-title { font-size: 48px; font-weight: 900; margin: 0 0 15px 0; letter-spacing: 2px; font-style: italic; text-shadow: 0 4px 20px rgba(0,0,0,0.6); line-height: 1.1; }
.banner-subtitle { font-size: 17px; font-weight: 500; margin: 0 0 35px 0; opacity: 0.95; letter-spacing: 1.5px; }
.banner-btn { background: linear-gradient(135deg, #7b2cbf, #f72585); color: #fff; border: none; font-weight: 800; padding: 12px 35px; transition: 0.3s; font-size: 15px; }
.banner-btn:hover { box-shadow: 0 8px 25px rgba(247, 37, 133, 0.5); transform: translateY(-2px); }

@keyframes slideUp { from { opacity: 0; transform: translateY(30px); } to { opacity: 1; transform: translateY(0); } }
</style>