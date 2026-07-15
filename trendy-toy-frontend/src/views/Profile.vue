<template>
  <div class="profile-container">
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
          <el-button text class="nav-btn active-nav">我的数字资产</el-button>
        </div>
      </div>
    </header>

    <div class="profile-body" v-if="currentUser">
      <aside class="user-card trendy-panel">
        <div class="avatar-bg"></div>
        <div class="avatar-box">
          <img src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" class="trendy-avatar-large">
        </div>
        <h2 class="username">{{ currentUser.username }}</h2>
        <p class="role-tag">
          <el-tag effect="dark" round color="#7b2cbf" style="border:none;">
            {{ currentUser.role === 'ADMIN' ? '造梦师 (Admin)' : '高级漫游者 (User)' }}
          </el-tag>
        </p>
        
        <div class="asset-grid">
          <div class="asset-item">
            <span class="asset-label">可用星币</span>
            <span class="asset-val">￥{{ balance }}</span>
          </div>
          <div class="asset-item">
            <span class="asset-label">灵感积分</span>
            <span class="asset-val" style="color:#f72585">{{ points }}</span>
          </div>
          <div class="asset-item full-width">
            <span class="asset-label">累计折跃消费</span>
            <span class="asset-val" style="color:#67C23A; font-size: 20px;">￥{{ totalSpent }}</span>
          </div>
        </div>
      </aside>

      <main class="order-section trendy-panel">
        <el-tabs v-model="activeTab" class="custom-tabs">
          <el-tab-pane name="orders">
            <template #label><span class="tab-label">📦 时空折跃记录 (订单)</span></template>
            
            <div v-if="orderList.length > 0" class="order-list-wrap">
              <div class="trendy-order-card" v-for="order in orderList" :key="order.id">
                <div class="order-header">
                  <span class="order-no">折跃协议号：{{ order.orderNo || order.id }}</span>
                  <span class="order-time">{{ new Date(order.createTime).toLocaleString() }}</span>
                  
                  <el-tag v-if="order.status === 1" color="#fff0f5" style="color:#f72585; border:none; font-weight:800;" round>待发射 (待发货)</el-tag>
                  <el-tag v-else-if="order.status === 2" color="#fdf6ec" style="color:#e6a23c; border:none; font-weight:800;" round>折跃中 (已发货)</el-tag>
                  <el-tag v-else-if="order.status === 3" color="#f0f9eb" style="color:#67c23a; border:none; font-weight:800;" round>已到达 (交易成功)</el-tag>
                </div>
                
                <div class="order-body">
                  <div class="order-items-list">
                    <div v-for="item in order.items" :key="item.id" class="order-item-detail clickable-item" @click="goToDetail(item.itemId)">
                      <el-image :src="item.itemImage" fit="cover" class="order-item-img" />
                      <div class="order-item-info">
                        <div class="order-item-name" :title="item.itemName">{{ item.itemName }}</div>
                        <div class="order-item-price">￥{{ item.itemPrice }} <span class="order-item-qty">x {{ item.quantity }}</span></div>
                      </div>
                    </div>
                  </div>
                  
                  <div class="order-actions-right">
                    <div class="order-amount">
                      <span>协议总价：</span>
                      <strong class="price">￥{{ order.totalAmount ? order.totalAmount.toFixed(2) : '0.00' }}</strong>
                    </div>
                    
                    <div style="margin-top: 20px;">
                      <el-button v-if="order.status === 1" type="info" plain size="default" disabled round>等待造梦师发货</el-button>
                      <el-button v-if="order.status === 2" type="success" size="default" round @click="confirmReceipt(order.id)">
                        <el-icon style="margin-right: 4px;"><Check /></el-icon> 确认货物到达
                      </el-button>
                      <el-button v-if="order.status === 3" color="#f72585" plain size="default" round @click="openReviewDialog(order)">
                        <el-icon style="margin-right: 4px;"><ChatDotSquare /></el-icon> 留存评价日志
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <el-empty v-else description="记录一片空白，快去探索未知吧~">
              <el-button class="action-btn" @click="router.push('/')">立即探索</el-button>
            </el-empty>
          </el-tab-pane>

          <el-tab-pane name="favorites">
            <template #label><span class="tab-label">⭐ 我的共鸣收藏</span></template>
            
            <el-row :gutter="24" v-if="favoriteList.length > 0">
              <el-col :span="8" v-for="fav in favoriteList" :key="fav.id" style="margin-bottom: 25px;">
                <div class="trendy-card mini-card" @click="goToDetail(fav.itemId)">
                  <el-image :src="fav.imageUrl" fit="cover" class="rec-img" />
                  <div class="rec-info">
                    <h4 class="rec-title" :title="fav.itemName">{{ fav.itemName }}</h4>
                    <div class="fav-footer">
                      <span class="rec-price">￥{{ fav.price }}</span>
                      <div class="fav-actions">
                        <el-button class="action-btn-small" size="small" @click.stop="addToCart(fav.itemId)">加购</el-button>
                        <el-button type="danger" text size="small" @click.stop="removeFavorite(fav.itemId)">解除</el-button>
                      </div>
                    </div>
                  </div>
                </div>
              </el-col>
            </el-row>
            <el-empty v-else description="还未与任何物品产生共鸣..." />
          </el-tab-pane>
        </el-tabs>
      </main>
    </div>

    <footer class="mall-footer">
      <div class="footer-bottom"><p>Copyright © 2026 TrendyToy All Rights Reserved. | 潮玩电子商务有限公司</p></div>
    </footer>

    <el-dialog v-model="reviewDialogVisible" title="📝 留存漫游者日志 (评价)" width="450px" destroy-on-close class="trendy-dialog">
      <div class="review-form">
        <div class="rate-box">
          <span style="margin-right: 15px; color: #666; font-weight: bold;">契合度评级</span>
          <el-rate v-model="reviewForm.rating" show-text :texts="['极度不适', '略有偏差', '波澜不惊', '产生共鸣', '灵魂契合！']" text-color="#f72585" />
        </div>
        <el-input v-model="reviewForm.reviewText" type="textarea" :rows="4" placeholder="向其他漫游者分享你对这件物品的真实感受..." maxlength="200" show-word-limit />
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="reviewDialogVisible = false" round>暂不记录</el-button>
          <el-button class="action-btn" @click="submitReview" round>刻录日志</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  getOrderList, 
  getFavoriteList, 
  toggleFavorite as apiToggleFavorite, 
  addToCart as apiAddToCart, 
  confirmReceipt as apiConfirmReceipt, 
  addComment 
} from '@/api'
import { ChatDotSquare, Check } from '@element-plus/icons-vue' 
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const currentUser = ref(null)
const orderList = ref([])

const activeTab = ref('orders')
const favoriteList = ref([])
const reviewDialogVisible = ref(false)
const reviewForm = ref({ rating: 5, reviewText: '', orderId: null, itemId: null })

const totalSpent = computed(() => orderList.value.reduce((sum, order) => sum + (order.totalAmount || 0), 0).toFixed(2))
const points = computed(() => Math.floor(orderList.value.reduce((sum, order) => sum + (order.totalAmount || 0), 0)))
const balance = computed(() => (100000 - orderList.value.reduce((sum, order) => sum + (order.totalAmount || 0), 0)).toFixed(2))

/**
 * 载入指定买家的历史交易订单列表
 * @param {number} userId 用户主键ID
 */
const loadOrders = async (userId) => { 
  try { 
    const res = await getOrderList(userId)
    orderList.value = res || [] 
  } catch (e) {
    console.error(e)
  } 
}

/**
 * 载入指定买家的收藏商品数据
 * @param {number} userId 用户主键ID
 */
const loadFavorites = async (userId) => { 
  try { 
    const res = await getFavoriteList(userId)
    favoriteList.value = res || [] 
  } catch (e) {
    console.error(e)
  } 
}

/**
 * 解除指定商品的收藏关联
 * @param {number} itemId 商品主键ID
 */
const removeFavorite = async (itemId) => {
  try {
    await apiToggleFavorite({ userId: currentUser.value.id, itemId })
    ElMessage.success('已解除共鸣')
    loadFavorites(currentUser.value.id)
  } catch (error) {
    console.error(error)
  }
}

/**
 * 商品一键加购
 * @param {number} itemId 商品主键ID
 */
const addToCart = async (itemId) => {
  try { 
    await apiAddToCart({ userId: currentUser.value.id, itemId, quantity: 1 })
    ElMessage.success('已成功加入购物车') 
  } catch (error) {
    console.error(error)
  }
}

const goToDetail = (itemId) => window.open(router.resolve({ path: `/item/${itemId}` }).href, '_blank')

/**
 * 买家确认货物安全到达
 * @param {number} orderId 订单主键ID
 */
const confirmReceipt = (orderId) => {
  ElMessageBox.confirm('确认货物已穿梭到达您的手中了吗？', '折跃验证', { confirmButtonText: '确认到达', cancelButtonText: '未收到', type: 'success' }).then(async () => {
    try { 
      await apiConfirmReceipt(orderId)
      ElMessage.success('收货成功')
      loadOrders(currentUser.value.id) 
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const openReviewDialog = (order) => { 
  reviewForm.value = { 
    rating: 5, 
    reviewText: '', 
    orderId: order.id, 
    itemId: order.items && order.items.length > 0 ? order.items[0].itemId : 1 
  }
  reviewDialogVisible.value = true 
}

/**
 * 提交商品评价日志
 */
const submitReview = async () => {
  if (!reviewForm.value.reviewText.trim()) { 
    ElMessage.warning('评价日志记录不能为空')
    return 
  }
  try {
    await addComment({ 
      userId: currentUser.value.id, 
      itemId: reviewForm.value.itemId, 
      rating: reviewForm.value.rating, 
      reviewText: reviewForm.value.reviewText 
    })
    ElMessage.success('日志刻录成功')
    reviewDialogVisible.value = false
  } catch (error) { 
    console.error(error)
  }
}

onMounted(() => {
  const userStr = localStorage.getItem('currentUser')
  if (!userStr) { 
    ElMessage.warning('请登录以查看数字资产')
    router.push('/login')
    return 
  }
  currentUser.value = JSON.parse(userStr)
  loadOrders(currentUser.value.id)
  loadFavorites(currentUser.value.id)
})
</script>

<style scoped>
.profile-container { 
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

.profile-body { max-width: 1200px; margin: 0 auto; display: flex; gap: 30px; align-items: flex-start; width: 100%; box-sizing: border-box; flex: 1;}
.trendy-panel { background: #fff; border-radius: 24px; box-shadow: 0 8px 30px rgba(0,0,0,0.03); }

.user-card { width: 320px; text-align: center; overflow: hidden; flex-shrink: 0; padding-bottom: 30px; }
.avatar-bg { height: 100px; background: linear-gradient(135deg, #7b2cbf, #f72585); margin-bottom: -50px;}
.avatar-box { display: inline-block; padding: 4px; background: #fff; border-radius: 50%; position: relative; z-index: 2;}
.trendy-avatar-large { width: 90px; height: 90px; border-radius: 50%; object-fit: cover; }
.username { font-size: 22px; color: #1a1a1a; margin: 15px 0 10px 0; font-weight: 900;}
.role-tag { margin-bottom: 25px; }
.asset-grid { display: flex; flex-wrap: wrap; padding: 0 20px; gap: 15px;}
.asset-item { background: #f8f9fa; border-radius: 16px; padding: 15px; flex: 1; min-width: 40%; display: flex; flex-direction: column; align-items: center;}
.full-width { min-width: 100%; }
.asset-label { font-size: 13px; color: #888; font-weight: 600; margin-bottom: 8px;}
.asset-val { font-size: 18px; font-weight: 900; color: #1a1a1a; }

.order-section { flex-grow: 1; padding: 30px 35px; min-height: 500px; overflow: hidden;}
.tab-label { font-size: 16px; font-weight: 800; }
:deep(.el-tabs__item) { font-size: 16px; height: 50px; line-height: 50px; font-weight: 600; color: #888;}
:deep(.el-tabs__item.is-active) { color: #f72585; font-weight: 900; }
:deep(.el-tabs__active-bar) { background-color: #f72585; height: 3px; border-radius: 3px;}

.trendy-order-card { background: #fff; border: 1px solid #eee; border-radius: 20px; margin-bottom: 25px; box-shadow: 0 4px 15px rgba(0,0,0,0.02); overflow: hidden; transition: 0.3s;}
.trendy-order-card:hover { border-color: rgba(247, 37, 133, 0.3); box-shadow: 0 8px 25px rgba(247, 37, 133, 0.08); }
.order-header { display: flex; align-items: center; padding: 16px 20px; background: #fafafa; border-bottom: 1px dashed #eee;}
.order-no { font-family: monospace; font-weight: 800; color: #1a1a1a; margin-right: 20px; font-size: 14px;}
.order-time { color: #999; font-size: 13px; font-weight: 600; margin-right: auto;}
.order-body { display: flex; justify-content: space-between; align-items: stretch; padding: 20px; }

.order-items-list { flex-grow: 1; display: flex; flex-direction: column; gap: 15px; }
.order-item-detail { display: flex; align-items: center; }
.order-item-img { width: 75px; height: 75px; border-radius: 12px; margin-right: 15px; border: 1px solid #f0f0f0; }
.order-item-info { display: flex; flex-direction: column; justify-content: center; }
.order-item-name { font-size: 15px; font-weight: 800; color: #333; margin-bottom: 8px; }
.order-item-price { font-size: 15px; color: #f72585; font-weight: 900; }
.order-item-qty { color: #999; font-size: 13px; margin-left: 5px; font-weight: 600; }

.order-actions-right { display: flex; flex-direction: column; align-items: flex-end; justify-content: center; min-width: 180px; border-left: 1px dashed #eee; padding-left: 25px; }
.order-amount { font-size: 14px; color: #666; font-weight: 600;}
.order-amount .price { font-size: 24px; color: #1a1a1a; font-weight: 900; }

.trendy-card { background: #fff; border-radius: 16px; overflow: hidden; cursor: pointer; transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275); position: relative; box-shadow: 0 4px 15px rgba(0,0,0,0.03); border: 1px solid #f0f0f0;}
.trendy-card:hover { transform: translateY(-8px); box-shadow: 0 20px 40px rgba(123, 44, 191, 0.12); border-color: transparent;}
.rec-img { width: 100%; height: 200px; }
.rec-info { padding: 15px; }
.rec-title { font-size: 15px; color: #1a1a1a; margin: 0 0 10px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-weight: 800;}
.fav-footer { display: flex; align-items: center; justify-content: space-between;}
.rec-price { color: #f72585; font-weight: 900; font-size: 18px; margin: 0; }
.fav-actions { display: flex; gap: 8px;}

.action-btn { background: linear-gradient(135deg, #7b2cbf, #f72585); color: #fff; border: none; font-weight: 800; }
.action-btn:hover { box-shadow: 0 4px 15px rgba(247, 37, 133, 0.3); opacity: 0.9;}
.action-btn-small { background: #fdf6ec; color: #e6a23c; border: none; font-weight: 800; border-radius: 8px;}
.action-btn-small:hover { background: #e6a23c; color: #fff; }
.clickable-item { cursor: pointer; transition: background 0.3s; padding: 10px; border-radius: 12px; margin-left: -10px; }
.clickable-item:hover { background-color: #fafafa; }

.mall-footer { background: #1a1d24; color: #a0a5b0; margin-top: auto; padding-top: 20px; }
.footer-bottom { text-align: center; padding: 20px 0; font-size: 13px; color: #666; background: #12141a; }
</style>