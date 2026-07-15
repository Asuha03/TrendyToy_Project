<template>
  <div class="recommend-container">
    <header class="main-header">
      <div class="header-content">
        <div class="brand-zone" @click="router.push('/')">
          <span class="logo-text">TrendyToy</span>
          <span class="slogan">漫游内心幻想 · 收集每一份热爱</span>
        </div>
        <div class="user-actions">
          <el-button text class="nav-btn" @click="router.push('/')">探索宇宙</el-button>
          <el-button text class="nav-btn active-nav" @click="router.push('/recommend')">灵感共鸣</el-button>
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

    <main class="recommend-body">
      <div class="feed-header">
        <h2 class="feed-title">
          <span v-if="currentUserId" class="gradient-text">👋 欢迎回来，这是基于你近期波长匹配的精选潮玩</span>
          <span v-else class="gradient-text">🔥 热门必买潮玩推荐 (登录后解锁专属波段)</span>
        </h2>
        <el-button class="refresh-btn" plain round icon="Refresh" @click="fetchRecommendations" :loading="loading">
          重置波长
        </el-button>
      </div>

      <el-row :gutter="24" v-if="loading">
        <el-col :span="6" v-for="i in 8" :key="i" style="margin-bottom: 30px;">
          <el-card shadow="never" class="trendy-card skeleton-card">
            <el-skeleton animated>
              <template #template>
                <el-skeleton-item variant="image" style="width: 100%; height: 260px; border-radius: 24px 24px 0 0;" />
                <div style="padding: 18px;">
                  <el-skeleton-item variant="h3" style="width: 80%" />
                  <div style="display: flex; justify-content: space-between; margin-top: 16px;">
                    <el-skeleton-item variant="text" style="width: 40%" />
                  </div>
                </div>
              </template>
            </el-skeleton>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="24" v-else-if="recommendList.length > 0">
        <el-col :span="6" v-for="toy in recommendList" :key="toy.id" style="margin-bottom: 30px;">
          <div class="trendy-card" @click="goToDetail(toy.id)">
            <div class="img-container">
              <el-image :src="getFastImage(toy.imageUrl)" fit="cover" lazy class="toy-img">
                <template #placeholder>
                  <div style="display:flex; flex-direction:column; justify-content:center; align-items:center; width:100%; height:100%; background:#f8f9fa; color:#ccc;">
                    <el-icon class="is-loading" style="font-size: 24px; color: #f72585; margin-bottom: 8px;"><Loading /></el-icon>
                    <span style="font-size: 12px;">折跃中...</span>
                  </div>
                </template>
                <template #error>
                  <div style="display:flex; flex-direction:column; justify-content:center; align-items:center; width:100%; height:100%; background:#f8f9fa; color:#dcdfe6;">
                    <el-icon style="font-size: 32px;"><PictureRounded /></el-icon>
                  </div>
                </template>
              </el-image>  
              <div class="ip-badge">精选推荐</div>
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
    </main>

    <footer class="mall-footer">
      <div class="footer-content">
        <div class="footer-section">
          <h4>TrendyToy 跨境潮玩</h4>
          <p>打破现实边界，用数据为你精准捕捉心动潮玩。年轻人的第一家潮玩阵地。</p>
        </div>
        <div class="footer-section">
          <h4>服务保障</h4>
          <p>🛡️ 100% 正品保证</p>
          <p>✈️ 极速海外直邮</p>
          <p>🔄 7天无理由退换</p>
        </div>
        <div class="footer-section">
          <h4>联系与合作</h4>
          <p>商务邮箱：bd@trendytoy.com</p>
          <p>客服热线：400-888-8888</p>
        </div>
      </div>
      <div class="footer-bottom">
        <p>Copyright © 2026 TrendyToy All Rights Reserved. | 潮玩电子商务有限公司</p>
      </div>
    </footer>

    <el-backtop :right="50" :bottom="100" class="trendy-backtop" />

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
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  getRealTimeRecommendations, 
  getToyList, 
  getCartList, 
  deleteCartItem, 
  checkoutCart, 
  recordUserBehavior 
} from '@/api'
import { ShoppingCart, Star, Refresh, Delete, DataLine } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStr = localStorage.getItem('currentUser')
const currentUser = userStr ? JSON.parse(userStr) : null
const currentUserId = ref(currentUser ? currentUser.id : null)
const currentUsername = ref(currentUser ? currentUser.username : '')
const currentUserRole = ref(currentUser ? currentUser.role : 'USER')
const recommendList = ref([])
const loading = ref(false)
const cartVisible = ref(false)
const cartList = ref([])

/**
 * 图像地址解析与自适应网络压缩策略
 * @param {string} url 原始图像资源链接
 * @returns {string} 处理完成的高可用图像物理链接
 */
const getFastImage = (url) => {
  if (!url) return 'https://cube.elemecdn.com/e/fd/0fc7d20532fdaf769a25683617711png.png'
  if (!url.includes('amazon.com')) return url
  
  try {
    let cleanUrl = url.replace(/\._[A-Za-z0-9_]+_\.(jpg|jpeg|png)$/i, '.$1')
    const lastDotIndex = cleanUrl.lastIndexOf('.')
    if (lastDotIndex === -1) return cleanUrl
    
    return cleanUrl.substring(0, lastDotIndex) + '._SL400_' + cleanUrl.substring(lastDotIndex)
  } catch (e) {
    return url
  }
}

const cartTotal = computed(() => cartList.value.reduce((sum, item) => sum + (item.price * item.quantity), 0))

/**
 * 开启购物车侧边栏视图
 */
const openCartDrawer = () => {
  if (!currentUserId.value) { 
    ElMessage.warning('请登录以查看购物车')
    router.push('/login')
    return 
  }
  cartVisible.value = true
  fetchCartList()
}

/**
 * 查询指定用户购物车列表信息明细
 */
const fetchCartList = async () => { 
  try { 
    const res = await getCartList(currentUserId.value)
    cartList.value = res || [] 
  } catch (e) {
    console.error(e)
  } 
}

/**
 * 清除购物车中指定标识的单条商品关联数据
 */
const removeCartItem = async (cartId) => { 
  try { 
    await deleteCartItem(cartId)
    fetchCartList() 
  } catch (e) {
    console.error(e)
  } 
}

/**
 * 订单一键结算及扣减逻辑调度
 */
const handleCheckout = () => {
  if (cartList.value.length === 0) return
  ElMessageBox.confirm(`共计 ￥${cartTotal.value.toFixed(2)}，是否确认交易？`, '时空交易网络', { type: 'warning' }).then(async () => {
    try {
      const res = await checkoutCart(currentUserId.value)
      if (typeof res === 'string' && res.includes('失败')) {
        ElMessage.error(res)
      } else { 
        ElMessage.success('交易成功')
        cartVisible.value = false
        router.push('/profile') 
      }
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

/**
 * 调度多级推荐引擎拉取精准推荐商品数据列表
 */
const fetchRecommendations = async () => {
  loading.value = true
  try {
    if (currentUserId.value) { 
      const res = await getRealTimeRecommendations(currentUserId.value)
      recommendList.value = res || [] 
    } else { 
      const res = await getToyList({ page: 1, size: 12, sortBy: 'random' })
      recommendList.value = res.records || [] 
    }
  } catch (error) {
    console.error(error)
  } finally { 
    setTimeout(() => { 
      loading.value = false 
    }, 500) 
  }
}

const openNewTab = (path) => window.open(router.resolve({ path: path }).href, '_blank')

/**
 * 浏览并跳转至商品详情页，同时生成用户交互浏览行为埋点数据
 */
const goToDetail = async (id) => {
  if (currentUserId.value) { 
    try { 
      await recordUserBehavior({ 
        userId: currentUserId.value, 
        itemId: id, 
        behaviorType: 1 
      }) 
    } catch (e) {
      console.error(e)
    } 
  }
  window.open(router.resolve({ path: `/item/${id}` }).href, '_blank')
}

/**
 * 清理本地凭据并登出账户系统
 */
const logout = () => { 
  localStorage.removeItem('currentUser')
  window.location.reload() 
}

onMounted(() => fetchRecommendations())
</script>

<style scoped>
.recommend-container { 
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
.nav-btn.active-nav { color: #f72585; }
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

.recommend-body { max-width: 1440px; margin: 40px auto; padding: 0 20px; flex: 1; width: 100%; box-sizing: border-box;}
.feed-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 40px; }
.gradient-text { font-size: 26px; font-weight: 900; background: linear-gradient(135deg, #1a1a1a, #7b2cbf); -webkit-background-clip: text; -webkit-text-fill-color: transparent; }
.refresh-btn { font-weight: bold; color: #f72585; border-color: #f72585; transition: all 0.3s;}
.refresh-btn:hover { background: #f72585; color: #fff; }

.trendy-card { background: #fff; border-radius: 24px; overflow: hidden; cursor: pointer; transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275); position: relative; box-shadow: 0 4px 15px rgba(0,0,0,0.03); }
.trendy-card:hover { transform: translateY(-12px); box-shadow: 0 20px 40px rgba(123, 44, 191, 0.12); }
.skeleton-card { border: none; padding: 0;}
.img-container { width: 100%; height: 260px; position: relative; overflow: hidden; background: #f8f9fa; }
.toy-img { width: 100%; height: 100%; transition: transform 0.8s ease; }
.trendy-card:hover .toy-img { transform: scale(1.1); }
.ip-badge { position: absolute; top: 15px; left: 15px; background: rgba(255,255,255,0.9); backdrop-filter: blur(4px); color: #f72585; font-size: 12px; font-weight: 800; padding: 6px 12px; border-radius: 12px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); z-index: 2; }
.toy-info { padding: 20px; }
.toy-name { font-size: 15px; color: #1a1a1a; font-weight: 800; line-height: 1.5; height: 45px; margin: 0 0 15px 0; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 2; overflow: hidden; }
.card-footer { display: flex; align-items: center; justify-content: space-between; }
.price { color: #f72585; font-weight: 900; font-size: 22px; letter-spacing: -0.5px; }
.currency { font-size: 14px; margin-right: 2px; }
.buy-btn-icon { width: 36px; height: 36px; border-radius: 50%; background: #f4f5f9; display: flex; align-items: center; justify-content: center; color: #555; transition: 0.3s; }
.trendy-card:hover .buy-btn-icon { background: #f72585; color: #fff; transform: rotate(-10deg); }

.mall-footer { background: #1a1d24; color: #a0a5b0; margin-top: auto; padding-top: 50px; }
.footer-content { max-width: 1200px; margin: 0 auto; display: flex; justify-content: space-between; padding: 0 20px 40px; border-bottom: 1px solid #2d313b; }
.footer-section h4 { color: #fff; font-size: 18px; margin-bottom: 20px; font-weight: 600; letter-spacing: 1px; }
.footer-section p { margin-bottom: 10px; font-size: 14px; line-height: 1.8; transition: color 0.3s; cursor: default; }
.footer-section p:hover { color: #fff; }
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