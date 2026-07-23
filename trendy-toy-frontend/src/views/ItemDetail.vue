<template>
  <div class="detail-container">
    <header class="main-header">
      <div class="header-content">
        <div class="brand-zone" @click="router.push('/')">
          <span class="logo-text">TrendyToy</span>
          <span class="slogan">漫游内心幻想 · 收集每一份热爱</span>
        </div>
        <div class="user-actions">
          <el-button text class="nav-btn" @click="router.push('/')">探索宇宙</el-button>
          <el-button text class="nav-btn" @click="router.push('/recommend')">灵感共鸣</el-button>
          <el-divider direction="vertical" class="divider-glass" />
          <el-button v-if="currentUserRole === 'ADMIN'" type="danger" round class="admin-btn" @click="openNewTab('/admin')">
            <el-icon><DataLine /></el-icon> 指挥中心
          </el-button>
          <el-button circle class="icon-btn" @click="openCartDrawer"><el-icon><ShoppingCart /></el-icon></el-button>
          <el-button circle class="icon-btn" @click="router.push('/profile')"><el-icon><Star /></el-icon></el-button>
          <el-dropdown trigger="click" v-if="currentUserId">
            <div class="user-avatar-wrap"><img src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" class="trendy-avatar"></div>
            <template #dropdown>
              <el-dropdown-menu class="custom-dropdown">
                <div class="dropdown-header"><strong>{{ currentUsername }}</strong><span class="role-badge">{{ currentUserRole === 'ADMIN' ? '造梦师(Admin)' : '漫游者(User)' }}</span></div>
                <el-dropdown-item @click="router.push('/profile')">我的数字资产</el-dropdown-item>
                <el-dropdown-item @click="logout" divided style="color: #ff4d4f;">脱离当前位面 (退出)</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button v-else round class="login-btn" @click="router.push('/login')">登入幻境</el-button>
        </div>
      </div>
    </header>

    <div class="main-content" v-if="toy">
      <div class="product-intro trendy-panel">
        <div class="image-preview">
          <el-image :src="toy.imageUrl" fit="cover" class="main-img" referrerpolicy="no-referrer" />
        </div>
        
        <div class="item-info">
          <h1 class="title">{{ toy.name }}</h1>
          <p class="ip-tag">源自维度：<el-tag effect="dark" round color="#7b2cbf" style="border:none;">{{ toy.ipSeries }}</el-tag></p>
          
          <div class="price-panel">
            <div class="price-row">
              <span class="label">时空折算价</span>
              <span class="current-price"><span class="currency">￥</span>{{ toy.currentPrice }}</span>
            </div>
            <div class="price-row" v-if="toy.issuePrice > toy.currentPrice">
              <span class="label">官方发售价</span>
              <span class="old-price">￥{{ toy.issuePrice }}</span>
            </div>
            <div class="sales-info">
              <span>✈️ 亚马逊海外位面直邮</span> | <span>🛡️ 灵感保真验证</span>
            </div>
          </div>

          <div class="action-panel">
            <el-button class="buy-btn cart-add-btn" @click="addToCart">存入储备库</el-button>
            <el-button class="buy-btn buy-now-btn" @click="handleBuyNow">立即唤醒购买</el-button>
            
            <el-button :class="['fav-btn', isFavorited ? 'active-fav' : '']" plain @click="toggleFavorite">
              <el-icon style="margin-right: 5px;"><StarFilled v-if="isFavorited" /><Star v-else /></el-icon>
              {{ isFavorited ? '已共鸣' : '建立共鸣(收藏)' }}
            </el-button>
          </div>
        </div>
      </div>

      <div class="product-details trendy-panel">
        <el-tabs v-model="activeTab" class="custom-tabs">
          <el-tab-pane label="档案解密 (详情)" name="details">
            <div class="desc-content">{{ toy.description || '该物品的档案暂未完全解密。' }}</div>
          </el-tab-pane>
          <el-tab-pane :label="`漫游者日志 (${commentList.length})`" name="reviews">
            <div v-if="commentList.length > 0" class="review-list">
              <div v-for="comment in commentList" :key="comment.id" class="review-item">
                <div class="review-header">
                  <el-avatar :size="36" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
                  <span class="reviewer-name">节点漫游者: {{ comment.userId }}</span>
                  <el-rate v-model="comment.rating" disabled show-score text-color="#f72585" />
                  <span class="review-time">{{ new Date(comment.commentTime).toLocaleDateString() }}</span>
                </div>
                <div class="review-content">{{ comment.reviewText }}</div>
                <el-divider border-style="dashed" />
              </div>
            </div>
            <el-empty v-else description="暂无其他漫游者留下日志..." />
          </el-tab-pane>
        </el-tabs>
      </div>

      <div class="recommend-section trendy-panel">
        <h3 class="section-title">
          <el-icon color="#f72585" style="margin-right: 8px;"><MagicStick /></el-icon> 
          时空相似链路 (猜你喜欢)
        </h3>
        <el-row :gutter="24" v-if="recommendList.length > 0">
          <el-col :span="4" v-for="rec in recommendList" :key="rec.id">
            <div class="trendy-card mini-card" @click="goToDetail(rec.id)">
              <el-image :src="rec.imageUrl" class="rec-img" fit="cover" lazy referrerpolicy="no-referrer" />
              <div class="rec-info">
                <p class="rec-title" :title="rec.name">{{ rec.name }}</p>
                <p class="rec-price">￥{{ rec.currentPrice }}</p>
              </div>
            </div>
          </el-col>
        </el-row>
        <el-empty v-else description="算法引擎还在深度演算中..." />
      </div>
    </div>

    <footer class="mall-footer">
      <div class="footer-content">
        <div class="footer-section"><h4>TrendyToy 跨境潮玩</h4><p>打破现实边界，用数据为你精准捕捉心动潮玩。年轻人的第一家潮玩阵地。</p></div>
        <div class="footer-section"><h4>服务保障</h4><p>🛡️ 100% 正品保证</p><p>✈️ 极速海外直邮</p><p>🔄 7天无理由退换</p></div>
        <div class="footer-section"><h4>联系与合作</h4><p>商务邮箱：bd@trendytoy.com</p><p>客服热线：400-888-8888</p></div>
      </div>
      <div class="footer-bottom"><p>Copyright © 2026 TrendyToy All Rights Reserved. | 潮玩电子商务有限公司</p></div>
    </footer>

    <el-backtop :right="50" :bottom="100" class="trendy-backtop" />

    <el-drawer v-model="cartVisible" title="🛒 灵感储备库" size="420px" :with-header="true">
      <div v-if="cartList.length > 0" class="cart-items-wrapper">
        <div v-for="item in cartList" :key="item.cartId" class="cart-item">
          el-image :src="item.imageUrl" fit="cover" class="cart-img" referrerpolicy="no-referrer"
          <div class="cart-item-info">
            <div class="cart-item-name" :title="item.name">{{ item.name }}</div>
            <div class="cart-item-price">￥{{ item.price }} <span class="qty">x {{ item.quantity }}</span></div>
          </div>
          <el-button type="danger" circle size="small" icon="Delete" plain @click="removeCartItem(item.cartId)" />
        </div>
      </div>
      <el-empty v-else description="储备库空空如也，快去挑点宝贝吧~" />
      <template #footer>
        <div class="cart-footer">
          <div class="total-box"><span>合计：</span><span class="total-price">￥{{ cartTotal.toFixed(2) }}</span></div>
          <el-button class="checkout-btn" @click="handleCheckout">唤醒交易 ({{ cartList.length }}件)</el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  checkFavorite, 
  toggleFavorite as apiToggleFavorite, 
  getCartList, 
  addToCart as apiAddToCart, 
  deleteCartItem, 
  checkoutCart, 
  getToyDetail, 
  getSimilarRecommend, 
  getToyComments, 
  recordUserBehavior 
} from '@/api'
import { ShoppingCart, Star, StarFilled, MagicStick, Delete, DataLine } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()

const userStr = localStorage.getItem('currentUser')
const currentUser = userStr ? JSON.parse(userStr) : null
const currentUserId = ref(currentUser ? currentUser.id : null)
const currentUsername = ref(currentUser ? currentUser.username : '')
const currentUserRole = ref(currentUser ? currentUser.role : 'USER')

const isFavorited = ref(false)
const cartVisible = ref(false)
const cartList = ref([])
const toy = ref(null)
const activeTab = ref('details')
const recommendList = ref([]) 
const commentList = ref([])   

const cartTotal = computed(() => cartList.value.reduce((sum, item) => sum + (item.price * item.quantity), 0))

/**
 * 校验当前用户对商品的收藏状态
 */
const checkFavoriteStatus = async () => {
  if (!currentUserId.value || !toy.value) return
  try {
    const res = await checkFavorite({ userId: currentUserId.value, itemId: toy.value.id })
    isFavorited.value = res
  } catch (e) {
    console.error(e)
  }
}


/**
 * 切换收藏状态，并异步记录用户兴趣收藏行为埋点 (behaviorType: 2)
 */
const toggleFavorite = async () => {
  if (!currentUserId.value) { 
    ElMessage.warning('请先登录后再收藏')
    router.push('/login')
    return 
  }
  try {
    const res = await apiToggleFavorite({ userId: currentUserId.value, itemId: toy.value.id })
    ElMessage.success(res)
    isFavorited.value = !isFavorited.value
    
    // 异步静默埋点
    recordUserBehavior({ userId: currentUserId.value, itemId: toy.value.id, behaviorType: 2 }).catch(() => {})
  } catch (error) { 
    console.error(error)
  }
}

/**
 * 打开购物车侧边栏
 */
const openCartDrawer = async () => {
  if (!currentUserId.value) { 
    ElMessage.warning('请登录以查看购物车')
    router.push('/login')
    return 
  }
  cartVisible.value = true
  fetchCartList()
}

/**
 * 拉取购物车项明细
 */
const fetchCartList = async () => { 
  try { 
    const res = await getCartList(currentUserId.value)
    cartList.value = res || [] 
  } catch (error) {
    console.error(error)
  } 
}

/**
 * 添加商品至购物车中
 */
const addToCart = async () => {
  if (!currentUserId.value) { 
    ElMessage.warning('请登录以添加商品')
    router.push('/login')
    return 
  }
  try {
    const res = await apiAddToCart({ userId: currentUserId.value, itemId: toy.value.id, quantity: 1 })
    ElMessage.success(res || '已添加至购物车')
    if (cartVisible.value) fetchCartList()
  } catch (error) {
    console.error(error)
  }
}

/**
 * 从购物车中移除单项商品关联
 */
const removeCartItem = async (cartId) => { 
  try { 
    await deleteCartItem(cartId)
    fetchCartList() 
  } catch (error) {
    console.error(error)
  } 
}

/**
 * 购物车合并结算
 */
const handleCheckout = () => {
  if (cartList.value.length === 0) return
  ElMessageBox.confirm(`订单总金额 ￥${cartTotal.value.toFixed(2)}，确认支付？`, '安全支付', { type: 'warning' }).then(async () => {
    try {
      const res = await checkoutCart(currentUserId.value)
      if (typeof res === 'string' && res.includes('失败')) {
        ElMessage.error(res)
      } else { 
        ElMessage.success('支付成功')
        cartVisible.value = false
        setTimeout(() => { 
          router.push('/profile') 
        }, 1000) 
      }
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

/**
 * 立即购买：快捷添加至购物车并唤醒结算逻辑
 */
const handleBuyNow = async () => {
  if (!currentUserId.value) { 
    ElMessage.warning('请登录后购买')
    router.push('/login')
    return 
  }
  try {
    await apiAddToCart({ userId: currentUserId.value, itemId: toy.value.id, quantity: 1 })
    await fetchCartList()
    handleCheckout()
  } catch (error) {
    console.error(error)
  }
}

/**
 * 初始化整页数据，合并异步流程
 * @param {number} id 商品主键ID
 */
const loadPageData = async (id) => {
  try {
    const resDetail = await getToyDetail(id)
    toy.value = resDetail
    
    const resRec = await getSimilarRecommend(id)
    recommendList.value = resRec
    
    const resComments = await getToyComments(id)
    commentList.value = resComments || []
    
    checkFavoriteStatus()
  } catch (error) {
    console.error(error)
  }
}

const openNewTab = (path) => window.open(router.resolve({ path: path }).href, '_blank')

/**
 * 触发推荐商品跳转，并静默上报浏览埋点
 */
const goToDetail = (id) => {
  if (currentUserId.value) {
    recordUserBehavior({ userId: currentUserId.value, itemId: id, behaviorType: 1 }).catch(() => {})
  }
  openNewTab(`/item/${id}`)
}

const logout = () => { 
  localStorage.removeItem('currentUser')
  window.location.reload() 
}

watch(() => route.params.id, (newId) => { 
  if (newId) { 
    window.scrollTo({ top: 0, behavior: 'smooth' })
    loadPageData(newId)
    activeTab.value = 'details' 
  }
})

onMounted(() => loadPageData(route.params.id))
</script>

<style scoped>
/* 保持原有优秀样式不变 */
.detail-container { 
  background-color: #f8f9fa; 
  background-image: 
    linear-gradient(rgba(247, 37, 133, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(247, 37, 133, 0.04) 1px, transparent 1px),
    radial-gradient(at 0% 0%, rgba(247, 37, 133, 0.12) 0px, transparent 50%),
    radial-gradient(at 100% 0%, rgba(123, 44, 191, 0.12) 0px, transparent 50%),
    radial-gradient(at 100% 100%, rgba(255, 158, 0, 0.12) 0px, transparent 50%);
  background-size: 40px 40px, 40px 40px, 100% 100%, 100% 100%, 100% 100%;
  background-attachment: fixed;
  min-height: 100vh; font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; display: flex; flex-direction: column; 
}
.main-header { 
  position: sticky; 
  top: 0; 
  z-index: 1000; 
  background: rgba(255, 255, 255, 0.25); 
  backdrop-filter: blur(20px); 
  -webkit-backdrop-filter: blur(20px); 
  border-bottom: 1px solid rgba(255,255,255,0.4); 
  box-shadow: 0 4px 30px rgba(0, 0, 0, 0.03); 
}
.header-content { max-width: 1440px; margin: 0 auto; display: flex; align-items: center; justify-content: space-between; padding: 12px 20px; }
.brand-zone { display: flex; align-items: baseline; cursor: pointer; }
.logo-text { font-size: 28px; font-weight: 900; background: linear-gradient(135deg, #7b2cbf, #f72585, #ff9e00); -webkit-background-clip: text; -webkit-text-fill-color: transparent; letter-spacing: -0.5px; }
.slogan { font-size: 13px; color: #9a9a9a; font-weight: 600; margin-left: 15px; letter-spacing: 2px; }
.user-actions { display: flex; align-items: center; gap: 10px; }
.nav-btn { font-size: 15px; font-weight: 600; color: #555; }
.nav-btn:hover { color: #7b2cbf; background: transparent; }
.divider-glass { border-color: rgba(0,0,0,0.1); height: 20px; margin: 0 10px; }
.icon-btn { border: none; background: #f0f2f5; color: #555; font-size: 16px; transition: 0.3s; }
.icon-btn:hover { background: #e0e3e7; color: #f72585; transform: translateY(-2px); }
.user-avatar-wrap { width: 42px; height: 42px; border-radius: 50%; padding: 3px; background: linear-gradient(135deg, #f72585, #7b2cbf); cursor: pointer; transition: transform 0.3s; }
.user-avatar-wrap:hover { transform: scale(1.05); }
.trendy-avatar { width: 100%; height: 100%; border-radius: 50%; border: 2px solid #fff; object-fit: cover; }
.custom-dropdown { border-radius: 16px; padding: 10px; box-shadow: 0 10px 40px rgba(0,0,0,0.1); }
.dropdown-header { padding: 10px 15px; border-bottom: 1px solid #eee; margin-bottom: 5px; display: flex; flex-direction: column; gap: 5px; }
.role-badge { font-size: 12px; color: #f72585; background: rgba(247,37,133,0.1); padding: 2px 8px; border-radius: 10px; width: fit-content; }
.login-btn { font-weight: bold; background: linear-gradient(135deg, #7b2cbf, #f72585); border: none; color: white;}

.main-content { max-width: 1200px; margin: 0 auto; width: 100%; box-sizing: border-box; flex: 1; }
.trendy-panel { background: #fff; border-radius: 24px; box-shadow: 0 8px 30px rgba(0,0,0,0.03); margin-bottom: 25px; }

.product-intro { display: flex; padding: 35px; gap: 40px;}
.image-preview { width: 420px; height: 420px; border-radius: 20px; overflow: hidden; flex-shrink: 0; box-shadow: 0 10px 30px rgba(0,0,0,0.08); background: #f8f9fa;}
.main-img { width: 100%; height: 100%; transition: transform 0.5s; cursor: crosshair;}
.main-img:hover { transform: scale(1.05); }
.item-info { flex-grow: 1; display: flex; flex-direction: column;}
.title { font-size: 26px; font-weight: 900; color: #1a1a1a; line-height: 1.4; margin-top: 0; letter-spacing: -0.5px;}
.ip-tag { color: #666; margin-bottom: 25px; font-size: 14px; font-weight: 600;}
.price-panel { background: linear-gradient(135deg, #fffafc, #fff0f5); padding: 25px; border-radius: 16px; margin-bottom: auto; border: 1px solid rgba(247, 37, 133, 0.1); }
.price-row { display: flex; align-items: baseline; margin-bottom: 12px; }
.label { color: #888; width: 85px; font-size: 14px; font-weight: 600;}
.current-price { color: #f72585; font-size: 38px; font-weight: 900; letter-spacing: -1px;}
.currency { font-size: 18px; margin-right: 4px;}
.old-price { color: #999; text-decoration: line-through; font-size: 16px; font-weight: 600;}
.sales-info { margin-top: 20px; font-size: 13px; color: #7b2cbf; font-weight: 600; display: flex; gap: 20px;}

.action-panel { display: flex; gap: 20px; margin-top: 35px;}
.buy-btn { width: 180px; font-size: 16px; font-weight: 800; height: 54px; border-radius: 27px; border: none; transition: 0.3s; }
.cart-add-btn { background: #f0f2f5; color: #333; }
.cart-add-btn:hover { background: #e4e6eb; transform: translateY(-2px); }
.buy-now-btn { background: linear-gradient(135deg, #7b2cbf, #f72585); color: #fff; box-shadow: 0 6px 20px rgba(247, 37, 133, 0.3); }
.buy-now-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(247, 37, 133, 0.4); }
.fav-btn { height: 54px; border-radius: 27px; font-weight: 800; font-size: 15px; width: 140px; margin-left: 10px; border: 2px solid #eee; transition: 0.3s; color: #666;}
.fav-btn:hover { border-color: #f72585; color: #f72585; background: transparent; }
.active-fav { color: #fff; background: #f72585; border-color: #f72585; }
.active-fav:hover { color: #fff; background: #d81b60; border-color: #d81b60; }

.product-details { padding: 30px 40px; min-height: 400px; }
.desc-content { padding: 30px; line-height: 1.8; color: #444; font-size: 15px; background: #fafafa; border-radius: 16px; border: 1px dashed #ddd;}
.review-list { padding: 10px 10px; }
.review-item { margin-bottom: 20px; }
.review-header { display: flex; align-items: center; gap: 15px; margin-bottom: 12px; }
.reviewer-name { font-weight: 800; color: #1a1a1a; font-size: 14px; }
.review-time { color: #999; font-size: 12px; margin-left: auto; font-weight: 600;}
.review-content { padding-left: 51px; color: #444; line-height: 1.7; font-size: 14px; font-weight: 500;}

.recommend-section { padding: 30px 40px; margin-top: 25px; }
.section-title { font-size: 20px; color: #1a1a1a; padding-bottom: 15px; display: flex; align-items: center; margin-bottom: 25px; font-weight: 900;}

.trendy-card { background: #fff; border-radius: 16px; overflow: hidden; cursor: pointer; transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275); position: relative; box-shadow: 0 4px 15px rgba(0,0,0,0.03); border: 1px solid #f0f0f0;}
.trendy-card:hover { transform: translateY(-8px); box-shadow: 0 20px 40px rgba(123, 44, 191, 0.12); border-color: transparent;}
.rec-img { width: 100%; height: 180px; }
.rec-info { padding: 15px; }
.rec-title { font-size: 14px; color: #1a1a1a; margin: 0 0 8px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-weight: 800;}
.rec-price { color: #f72585; font-weight: 900; font-size: 18px; margin: 0; }

:deep(.el-tabs__item) { font-size: 16px; height: 50px; line-height: 50px; font-weight: 600; color: #888;}
:deep(.el-tabs__item.is-active) { color: #f72585; font-weight: 900; }
:deep(.el-tabs__active-bar) { background-color: #f72585; height: 3px; border-radius: 3px;}

.mall-footer { background: #1a1d24; color: #a0a5b0; margin-top: auto; padding-top: 50px; }
.footer-content { max-width: 1200px; margin: 0 auto; display: flex; justify-content: space-between; padding: 0 20px 40px; border-bottom: 1px solid #2d313b; }
.footer-section h4 { color: #fff; font-size: 18px; margin-bottom: 20px; font-weight: 600; letter-spacing: 1px; }
.footer-section p { margin-bottom: 10px; font-size: 14px; line-height: 1.8; transition: color 0.3s; cursor: default; }
.footer-bottom { text-align: center; padding: 20px 0; font-size: 13px; color: #666; background: #12141a; }
.trendy-backtop { background: #fff; color: #f72585; box-shadow: 0 10px 30px rgba(0,0,0,0.1); border-radius: 50%; }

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
</style>