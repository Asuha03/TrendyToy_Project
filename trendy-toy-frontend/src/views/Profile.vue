<template>
  <div class="profile-container">
    <header class="main-header">
      <div class="logo" @click="router.push('/')">TrendyToy <span>个人资产中心</span></div>
      <el-button type="primary" plain @click="router.push('/')">← 返回商城首页</el-button>
    </header>

    <div class="profile-body" v-if="currentUser">
      <aside class="user-card">
        <div class="avatar-box">
          <el-avatar :size="100" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
        </div>
        <h2 class="username">{{ currentUser.username }}</h2>
        <p class="role-tag">
          <el-tag effect="dark" :type="currentUser.role === 'ADMIN' ? 'danger' : 'success'">
            {{ currentUser.role === 'ADMIN' ? '超级管理员' : (currentUser.role === 'SELLER' ? '入驻商家' : '尊贵买家') }}
          </el-tag>
        </p>
        <el-divider />
        
        <ul class="asset-list">
          <li><span>账户余额</span> <strong>￥{{ balance }}</strong></li>
          <li><span>潮玩积分</span> <strong>{{ points }} 分</strong></li>
          <li><span>累计消费</span> <strong style="color: #67C23A;">￥{{ totalSpent }}</strong></li>
        </ul>
      </aside>

      <main class="order-section">
        <el-tabs v-model="activeTab" class="profile-tabs">
          
          <el-tab-pane name="orders">
            <template #label><span class="tab-label">🛍️ 我的历史订单</span></template>
            
            <div v-if="orderList.length > 0">
              <el-card shadow="hover" class="order-card" v-for="order in orderList" :key="order.id">
                <template #header>
                  <div class="order-header">
                    <span class="order-no">订单号：{{ order.orderNo || order.id }}</span>
                    <span class="order-time">{{ new Date(order.createTime).toLocaleString() }}</span>
                    <el-tag type="success" size="small" effect="light" class="order-status">交易成功</el-tag>
                  </div>
                </template>
                <div class="order-body">
                  <div class="order-items-list">
                    <div v-for="item in order.items" :key="item.id" class="order-item-detail">
                      <el-image :src="item.itemImage" fit="cover" class="order-item-img" />
                      <div class="order-item-info">
                        <div class="order-item-name" :title="item.itemName">{{ item.itemName }}</div>
                        <div class="order-item-price">￥{{ item.itemPrice }} <span class="order-item-qty">x {{ item.quantity }}</span></div>
                      </div>
                    </div>
                  </div>
                  
                  <div class="order-actions-right">
                    <div class="order-amount">
                      <span>实付款：</span>
                      <strong class="price">￥{{ order.totalAmount ? order.totalAmount.toFixed(2) : '0.00' }}</strong>
                    </div>
                    <el-button type="warning" plain size="small" style="margin-top: 15px;" @click="openReviewDialog(order)">
                      <el-icon style="margin-right: 4px;"><ChatDotSquare /></el-icon> 评价商品
                    </el-button>
                  </div>
                </div>
              </el-card>
            </div>
            
            <el-empty v-else description="您还没有下过单，快去商城逛逛吧~">
              <el-button type="primary" @click="router.push('/')">去挑选潮玩</el-button>
            </el-empty>
          </el-tab-pane>

          <el-tab-pane name="favorites">
            <template #label><span class="tab-label">⭐ 我的收藏夹</span></template>
            
            <el-row :gutter="20" v-if="favoriteList.length > 0">
              <el-col :span="8" v-for="fav in favoriteList" :key="fav.id" style="margin-bottom: 20px;">
                <el-card shadow="hover" class="fav-card" @click="goToDetail(fav.itemId)">
                  <el-image :src="fav.imageUrl" fit="cover" class="fav-img" />
                  <div class="fav-info">
                    <h4 class="fav-title" :title="fav.itemName">{{ fav.itemName }}</h4>
                    <div class="fav-footer">
                      <span class="fav-price">￥{{ fav.price }}</span>
                      
                      <div class="fav-actions">
                        <el-button type="warning" size="small" plain @click.stop="addToCart(fav.itemId)">加入购物车</el-button>
                        <el-button type="danger" text size="small" @click.stop="removeFavorite(fav.itemId)">取消</el-button>
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
            
            <el-empty v-else description="您的收藏夹空空如也，遇到喜欢的不要犹豫哦~" />
          </el-tab-pane>
          
        </el-tabs>
      </main>
    </div>

    <el-dialog v-model="reviewDialogVisible" title="发表真实买家评价" width="450px" destroy-on-close>
      <div class="review-form">
        <div class="rate-box">
          <span style="margin-right: 15px; color: #666;">商品满意度</span>
          <el-rate v-model="reviewForm.rating" show-text :texts="['极差', '失望', '一般', '满意', '超爱！']" />
        </div>
        <el-input
          v-model="reviewForm.reviewText"
          type="textarea"
          :rows="4"
          placeholder="这款潮玩做工怎么样？细节到位吗？分享给其他买家吧！"
          maxlength="200"
          show-word-limit
        />
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="reviewDialogVisible = false">暂时不评</el-button>
          <el-button type="primary" @click="submitReview">提交评价</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ChatDotSquare } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const currentUser = ref(null)
const orderList = ref([])

const activeTab = ref('orders')
const favoriteList = ref([])
const reviewDialogVisible = ref(false)
const reviewForm = ref({ rating: 5, reviewText: '', orderId: null, itemId: null })

const totalSpent = computed(() => {
  const total = orderList.value.reduce((sum, order) => sum + (order.totalAmount || 0), 0)
  return total.toFixed(2)
})
const points = computed(() => {
  return Math.floor(orderList.value.reduce((sum, order) => sum + (order.totalAmount || 0), 0))
})
const balance = computed(() => {
  const remain = 100000 - orderList.value.reduce((sum, order) => sum + (order.totalAmount || 0), 0)
  return remain.toFixed(2)
})

const loadOrders = async (userId) => {
  try {
    const res = await axios.get(`http://localhost:8080/api/order/list/${userId}`)
    orderList.value = res.data || []
  } catch (error) { ElMessage.error('获取订单记录失败') }
}

const loadFavorites = async (userId) => {
  try {
    const res = await axios.get(`http://localhost:8080/api/favorite/list?userId=${userId}`)
    favoriteList.value = res.data || []
  } catch (error) { console.error('获取收藏列表失败') }
}

const removeFavorite = async (itemId) => {
  try {
    await axios.post(`http://localhost:8080/api/favorite/toggle?userId=${currentUser.value.id}&itemId=${itemId}`)
    ElMessage.success('已取消收藏')
    loadFavorites(currentUser.value.id)
  } catch (error) { ElMessage.error('操作失败') }
}

// 🌟 新增：收藏夹商品直接加入购物车功能
const addToCart = async (itemId) => {
  try {
    await axios.post('http://localhost:8080/api/cart/add', {
      userId: currentUser.value.id,
      itemId: itemId,
      quantity: 1
    })
    ElMessage.success('✅ 已成功加入购物车，可返回商城进行结算！')
  } catch (error) {
    ElMessage.error('加入购物车失败')
  }
}

const goToDetail = (itemId) => {
  window.open(router.resolve({ path: `/item/${itemId}` }).href, '_blank')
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

const submitReview = async () => {
  if (!reviewForm.value.reviewText.trim()) {
    ElMessage.warning('好歹写两个字嘛~')
    return
  }
  try {
    await axios.post('http://localhost:8080/api/comment/add', {
      userId: currentUser.value.id,
      itemId: reviewForm.value.itemId,
      rating: reviewForm.value.rating,
      reviewText: reviewForm.value.reviewText
    })
    ElMessage.success('评价成功！感谢您的分享！')
    reviewDialogVisible.value = false
  } catch (error) {
    ElMessage.error('评价提交失败，请检查后端接口！')
  }
}

onMounted(() => {
  const userStr = localStorage.getItem('currentUser')
  if (!userStr) {
    ElMessage.warning('请先登录！')
    router.push('/login')
    return
  }
  currentUser.value = JSON.parse(userStr)
  loadOrders(currentUser.value.id)
  loadFavorites(currentUser.value.id)
})
</script>

<style scoped>
.profile-container { background-color: #f0f2f5; min-height: 100vh; padding-bottom: 50px; }
.main-header { display: flex; align-items: center; justify-content: space-between; padding: 15px 40px; background: #fff; box-shadow: 0 2px 12px rgba(0,0,0,0.04); position: sticky; top: 0; z-index: 1000; }
.logo { font-size: 22px; font-weight: 900; color: #ff5000; cursor: pointer; letter-spacing: 1px; }
.logo span { font-size: 13px; color: #666; font-weight: normal; margin-left: 5px; border-left: 1px solid #ccc; padding-left: 8px; }
.profile-body { max-width: 1200px; margin: 30px auto; display: flex; gap: 20px; align-items: flex-start; }
.user-card { width: 300px; background: #fff; border-radius: 12px; padding: 30px 20px; text-align: center; box-shadow: 0 4px 12px rgba(0,0,0,0.05); flex-shrink: 0; }
.avatar-box { margin-bottom: 15px; }
.username { font-size: 20px; color: #333; margin: 0 0 10px 0; }
.role-tag { margin-bottom: 20px; }
.asset-list { list-style: none; padding: 0; margin: 0; text-align: left; }
.asset-list li { display: flex; justify-content: space-between; padding: 12px 0; border-bottom: 1px dashed #eee; font-size: 14px; color: #666; }
.asset-list li strong { color: #ff5000; font-size: 16px; }
.order-section { flex-grow: 1; background: #fff; padding: 25px 30px; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); min-height: 500px; }
.tab-label { font-size: 16px; font-weight: bold; }
:deep(.el-tabs__item.is-active) { color: #ff5000; }
:deep(.el-tabs__active-bar) { background-color: #ff5000; }

.order-card { margin-bottom: 20px; border-radius: 12px; border: 1px solid #ebeef5; }
.order-header { display: flex; align-items: center; font-size: 14px; color: #666; }
.order-no { font-family: monospace; font-weight: bold; color: #333; margin-right: 20px; }
.order-time { color: #999; }
.order-status { margin-left: auto; font-weight: bold; }
.order-body { display: flex; justify-content: space-between; align-items: stretch; padding: 15px 0; }

/* 🌟 新增：多商品图文展示样式 */
.order-items-list { flex-grow: 1; display: flex; flex-direction: column; gap: 12px; }
.order-item-detail { display: flex; align-items: center; }
.order-item-img { width: 65px; height: 65px; border-radius: 6px; margin-right: 15px; border: 1px solid #f0f0f0; }
.order-item-info { display: flex; flex-direction: column; justify-content: center; }
.order-item-name { font-size: 14px; font-weight: bold; color: #333; margin-bottom: 5px; }
.order-item-price { font-size: 14px; color: #ff5000; font-weight: bold; }
.order-item-qty { color: #999; font-size: 12px; margin-left: 5px; font-weight: normal; }

.order-actions-right { display: flex; flex-direction: column; align-items: flex-end; justify-content: center; min-width: 120px; border-left: 1px dashed #eee; padding-left: 20px; }
.order-amount { font-size: 14px; color: #666; }
.order-amount .price { font-size: 24px; color: #ff5000; font-weight: bold; }

.fav-card { border: none; cursor: pointer; transition: transform 0.2s; border-radius: 8px; }
.fav-card:hover { transform: translateY(-5px); box-shadow: 0 8px 20px rgba(0,0,0,0.08) !important; }
.fav-img { width: 100%; height: 200px; background: #f9f9f9; }
.fav-info { padding: 15px; }
.fav-title { margin: 0 0 10px 0; font-size: 14px; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.fav-footer { display: flex; justify-content: space-between; align-items: center; }
.fav-price { color: #ff5000; font-weight: bold; font-size: 18px; }
.fav-actions { display: flex; align-items: center; gap: 5px; }

.review-form { padding: 10px; }
.rate-box { display: flex; align-items: center; margin-bottom: 20px; }
</style>