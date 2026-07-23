<template>
  <div class="admin-layout">
    <header class="admin-header">
      <div class="logo">TrendyToy 全局数据指挥中心</div>
      <div class="header-actions">
        <el-tag type="danger" effect="dark" style="margin-right: 15px;">当前身份: 超级管理员</el-tag>
        <el-button type="info" plain @click="router.push('/')">← 返回前台商城</el-button>
      </div>
    </header>

    <div class="admin-body">
      <aside class="admin-sidebar">
        <el-menu :default-active="activeMenu" class="sidebar-menu" @select="handleMenuSelect">
          <el-menu-item index="dashboard">
            <el-icon><DataLine /></el-icon>
            <span>数据监控大屏</span>
          </el-menu-item>
          <el-menu-item index="products">
            <el-icon><Goods /></el-icon>
            <span>商品上架管理</span>
          </el-menu-item>
          <el-menu-item index="orders">
            <el-icon><Van /></el-icon>
            <span>订单发货中心</span>
          </el-menu-item>
          <el-menu-item index="personas">
            <el-icon><UserFilled /></el-icon>
            <span>用户画像洞察</span>
          </el-menu-item>
        </el-menu>
      </aside>

      <main class="admin-main">
        
        <!-- 数据监控大屏模块 -->
        <div v-show="activeMenu === 'dashboard'" class="dashboard-content">
          <el-row :gutter="25" class="data-cards">
            <el-col :span="6">
              <el-card shadow="hover" class="data-card">
                <div class="card-icon"><el-icon color="#409EFF"><UserFilled /></el-icon></div>
                <div class="card-info">
                  <div class="card-title">全站注册用户 (人)</div>
                  <div class="card-value user-color">{{ stats.userCount.toLocaleString() }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="data-card">
                <div class="card-icon"><el-icon color="#67C23A"><GoodsFilled /></el-icon></div>
                <div class="card-info">
                  <div class="card-title">商品 SKU 总库 (件)</div>
                  <div class="card-value item-color">{{ stats.itemCount.toLocaleString() }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="data-card">
                <div class="card-icon"><el-icon color="#E6A23C"><Comment /></el-icon></div>
                <div class="card-info">
                  <div class="card-title">真实买家评价 (条)</div>
                  <div class="card-value comment-color">{{ stats.commentCount.toLocaleString() }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="data-card">
                <div class="card-icon"><el-icon color="#F56C6C"><List /></el-icon></div>
                <div class="card-info">
                  <div class="card-title">累计交易订单 (笔)</div>
                  <div class="card-value order-color">{{ stats.orderCount.toLocaleString() }}</div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <div class="charts-container">
            <el-row :gutter="25">
              <el-col :span="10">
                <el-card shadow="never" class="chart-box">
                  <h3>📊 各大 IP 系列库存占比</h3>
                  <div ref="pieChartRef" style="height: 380px; width: 100%;"></div>
                </el-card>
              </el-col>
              <el-col :span="14">
                <el-card shadow="never" class="chart-box">
                  <h3>📈 近七日全站真实成交趋势</h3>
                  <div ref="lineChartRef" style="height: 380px; width: 100%;"></div>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </div>

        <!-- 商品库管理模块 -->
        <div v-if="activeMenu === 'products'" class="management-panel">
          <div class="panel-header">
            <h2>商品库管理</h2>
            <el-button type="primary" size="large" icon="Plus" @click="openAddDialog">发布新潮玩</el-button>
          </div>
          <el-card shadow="never" class="table-card">
            <el-table :data="adminProducts" border stripe style="width: 100%">
              <el-table-column prop="id" label="商品ID" width="100" />
              <el-table-column label="主图" width="120">
                <template #default="scope">
                  <el-image :src="scope.row.imageUrl" style="width: 50px; height: 50px" fit="cover" referrerpolicy="no-referrer" />
                </template>
              </el-table-column>
              <el-table-column prop="name" label="商品名称" min-width="200" />
              <el-table-column prop="currentPrice" label="当前价格" width="120" />
              <el-table-column prop="ipSeries" label="IP系列" width="150" />
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="scope">
                  <el-button size="small" type="primary" plain @click="openEditDialog(scope.row)">编辑</el-button>
                  <el-button size="small" type="danger" plain @click="handleDeleteProduct(scope.row.id)">下架</el-button>
                </template>
              </el-table-column>
            </el-table>
            <div style="margin-top: 20px; display: flex; justify-content: flex-end;">
              <el-pagination background layout="prev, pager, next" :total="productTotal" :page-size="24" @current-change="handlePageChange" />
            </div>
          </el-card>

          <el-dialog :title="dialogType === 'add' ? '发布新潮玩' : '编辑商品信息'" v-model="productDialogVisible" width="500px">
            <el-form :model="currentProduct" label-width="100px">
              <el-form-item label="商品名称">
                <el-input v-model="currentProduct.name" />
              </el-form-item>
              <el-form-item label="IP系列">
                <el-input v-model="currentProduct.ipSeries" />
              </el-form-item>
              <el-form-item label="当前价格">
                <el-input-number v-model="currentProduct.currentPrice" :precision="2" :step="1" />
              </el-form-item>
              <el-form-item label="图片链接">
                <el-input v-model="currentProduct.imageUrl" />
              </el-form-item>
            </el-form>
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="productDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="saveProduct">确定保存</el-button>
              </span>
            </template>
          </el-dialog>
        </div>

        <!-- 订单发货中心模块 -->
        <div v-if="activeMenu === 'orders'" class="management-panel">
          <div class="panel-header">
            <h2>订单与发货调度</h2>
          </div>
          <el-card shadow="never" class="table-card">
            <el-table :data="adminOrders" border stripe style="width: 100%">
              <el-table-column prop="orderNo" label="订单号" width="220" />
              <el-table-column prop="createTime" label="下单时间" width="180" />
              <el-table-column prop="totalAmount" label="订单金额" width="120" />
              <el-table-column prop="status" label="发货状态" width="120">
                <template #default="scope">
                  <el-tag v-if="scope.row.status === 1" type="danger" effect="dark">待发货</el-tag>
                  <el-tag v-else-if="scope.row.status === 2" type="success" effect="dark">已发货</el-tag>
                  <el-tag v-else-if="scope.row.status === 3" type="info" effect="dark">已完成</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" min-width="180" fixed="right">
                <template #default="scope">
                  <el-button size="small" type="primary" plain @click="openOrderDetail(scope.row)">详情</el-button>
                  <el-button v-if="scope.row.status === 1" size="small" type="success" icon="Van" @click="handleShip(scope.row.id)">发货</el-button>
                  <el-button v-else size="small" type="info" disabled>已发货</el-button>
                </template>
              </el-table-column>
              <template #empty><el-empty description="暂无订单数据..." /></template>
            </el-table>
          </el-card>
        </div>

        <!-- 用户画像与 RFM 看板模块 -->
        <div v-if="activeMenu === 'personas'" class="management-panel persona-panel">
          <div class="panel-header">
            <h2>🎯 用户画像与 RFM 价值模型</h2>
            <el-select-v2
              v-model="selectedUserId"
              :options="userOptions"
              placeholder="请选择或搜索买家"
              filterable
              @change="fetchUserPersona"
              style="width: 300px;"
            />
          </div>

          <div v-if="personaData" class="persona-content">
            <el-row :gutter="20" style="margin-bottom: 25px;">
              <el-col :span="8">
                <el-card shadow="never" class="rfm-card">
                  <div class="rfm-title">Recency (最近活跃)</div>
                  <div class="rfm-value">{{ personaData.R }}</div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="never" class="rfm-card">
                  <div class="rfm-title">Frequency (累计单量)</div>
                  <div class="rfm-value" style="color: #67C23A;">{{ personaData.F }}</div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="never" class="rfm-card">
                  <div class="rfm-title">Monetary (贡献金额)</div>
                  <div class="rfm-value" style="color: #ff5000;">{{ personaData.M }}</div>
                </el-card>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-card shadow="never" class="chart-box">
                  <div class="box-head">
                    <h3 class="box-title">🕷️ 用户价值能力雷达</h3>
                    <el-tag effect="dark" type="danger" class="header-status-tag" round>{{ personaData.valueLevel }}</el-tag>
                  </div>
                  <div ref="radarChartRef" style="height: 350px; width: 100%;"></div>
                </el-card>
              </el-col>

              <el-col :span="12">
                <el-card shadow="never" class="chart-box">
                  <h3>🏷️ 提取的高频兴趣标签</h3>
                  <div class="tags-cloud">
                    <el-tag 
                      v-for="(tag, index) in personaData.tags" 
                      :key="index" 
                      :type="['', 'success', 'warning', 'danger', 'info'][index % 5]"
                      effect="light"
                      class="dynamic-tag"
                    >
                      {{ tag }}
                    </el-tag>
                  </div>
                  <div class="persona-desc">
                    <strong>AI 分析洞察：</strong><br/>
                    基于该用户的真实历史埋点与消费金额，该用户属于典型的 <span>{{ personaData.valueLevel }}</span>。建议推荐引擎提高 <span>{{ personaData.tags.find(t => t.includes('粉')) || '热门商品' }}</span> 相关的推送权重，以进一步提高客单价转化。
                  </div>
                </el-card>
              </el-col>
            </el-row>

            <el-row :gutter="20" style="margin-top: 25px;">
              <el-col :span="24">
                <el-card shadow="never" class="chart-box">
                  <div class="box-head" style="margin-bottom: 20px;">
                    <h3 class="box-title">🎁 算法定向推送商品预览 (猜该买家喜欢)</h3>
                    <el-tag type="warning" effect="plain" class="header-status-tag" round>混合协同过滤推荐</el-tag>
                  </div>
                  
                  <el-row :gutter="20" v-if="userRecommendations.length > 0">
                    <el-col :span="4" v-for="toy in userRecommendations.slice(0, 6)" :key="toy.id">
                      <el-card shadow="hover" class="rec-card" @click="goToDetail(toy.id)" :body-style="{ padding: '10px' }">
                        <div class="rec-img-wrapper">
                          <el-image :src="toy.imageUrl" fit="contain" class="rec-img" referrerpolicy="no-referrer" />
                        </div>
                        <div class="rec-info">
                          <div class="rec-title" :title="toy.name">{{ toy.name }}</div>
                          <div class="rec-price">￥{{ toy.currentPrice }}</div>
                        </div>
                      </el-card>
                    </el-col>
                  </el-row>
                  
                  <el-empty v-else description="算法还在学习该用户的偏好中..." />
                </el-card>
              </el-col>
            </el-row>
          </div>
          
          <el-empty v-else description="请在右上角下拉框中选择一个买家进行画像分析" />
        </div>

        <el-dialog v-model="orderDetailVisible" title="📦 订单包含的商品" width="450px">
          <div v-if="currentOrderItems.length > 0">
            <div v-for="item in currentOrderItems" :key="item.id" class="order-item-detail clickable-item" @click="goToDetail(item.itemId)">
              <el-image :src="item.itemImage" fit="cover" class="order-item-img" referrerpolicy="no-referrer" />
              <div class="order-item-info">
                <div class="order-item-name">{{ item.itemName }}</div>
                <div class="order-item-price">￥{{ item.itemPrice }} <span class="order-item-qty">x {{ item.quantity }}</span></div>
              </div>
            </div>
          </div>
        </el-dialog>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import {
  getToyList,
  addToy,
  updateToy,
  deleteToy,
  getAdminOrderList,
  shipOrder,
  getAdminUserList,
  getUserPersona,
  getRealTimeRecommendations,
  getAdminStats
} from '@/api'
import * as echarts from 'echarts'
import { UserFilled, GoodsFilled, Comment, List, DataLine, Goods, Van, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const activeMenu = ref('dashboard')

const adminProducts = ref([])
const productTotal = ref(0)
const currentPage = ref(1)
const productDialogVisible = ref(false)
const dialogType = ref('add')
const currentProduct = ref({ name: '', ipSeries: '', currentPrice: 0, imageUrl: '' })

// 图表实例全局钩子，用于防内存泄漏和图表销毁
let pieChartInstance = null
let lineChartInstance = null
let radarChartInstance = null

/**
 * 清除并销毁所有现存的图表实例
 */
const disposeAllCharts = () => {
  if (pieChartInstance) {
    pieChartInstance.dispose()
    pieChartInstance = null
  }
  if (lineChartInstance) {
    lineChartInstance.dispose()
    lineChartInstance = null
  }
  if (radarChartInstance) {
    radarChartInstance.dispose()
    radarChartInstance = null
  }
}

/**
 * 分页拉取平台商品列表
 */
const loadProducts = async () => {
  try {
    const res = await getToyList({ page: currentPage.value, size: 24 })
    adminProducts.value = res.records
    productTotal.value = res.total
  } catch (error) {
    console.error(error)
  }
}

const handlePageChange = (page) => { 
  currentPage.value = page
  loadProducts() 
}

const openAddDialog = () => { 
  dialogType.value = 'add'
  currentProduct.value = { name: '', ipSeries: '', currentPrice: 0, imageUrl: '' }
  productDialogVisible.value = true 
}

const openEditDialog = (row) => { 
  dialogType.value = 'edit'
  currentProduct.value = { ...row }
  productDialogVisible.value = true 
}

/**
 * 保存或更新商品数据
 */
const saveProduct = async () => {
  try {
    if (dialogType.value === 'add') {
      await addToy(currentProduct.value)
      ElMessage.success('发布成功')
    } else {
      await updateToy(currentProduct.value)
      ElMessage.success('修改成功')
    }
    productDialogVisible.value = false
    loadProducts()
  } catch (error) {
    console.error(error)
  }
}

/**
 * 下架指定商品
 */
const handleDeleteProduct = (id) => {
  ElMessageBox.confirm('确定下架该商品吗？', '警告', { type: 'warning' }).then(async () => {
    await deleteToy(id)
    ElMessage.success('已成功下架')
    loadProducts()
  }).catch(() => {})
}

const adminOrders = ref([])
const orderDetailVisible = ref(false)
const currentOrderItems = ref([])

const openOrderDetail = (row) => { 
  currentOrderItems.value = row.items || []
  orderDetailVisible.value = true 
}

const goToDetail = (itemId) => { 
  window.open(router.resolve({ path: `/item/${itemId}` }).href, '_blank') 
}

/**
 * 拉取系统全量交易订单明细
 */
const loadAdminOrders = async () => {
  try {
    const res = await getAdminOrderList()
    adminOrders.value = res
  } catch (error) {
    console.error(error)
  }
}

/**
 * 订单一键发货
 */
const handleShip = async (orderId) => {
  try {
    await shipOrder(orderId)
    ElMessage.success('发货成功')
    loadAdminOrders()
  } catch (error) {
    console.error(error)
  }
}

const userList = ref([])
const selectedUserId = ref(null)
const personaData = ref(null)
const radarChartRef = ref(null)
const userRecommendations = ref([])

const userOptions = computed(() => {
  return userList.value.map(user => ({
    value: user.id,
    label: `${user.username} (ID: ${user.id})`
  }))
})

/**
 * 载入用户基础列表数据
 */
const loadUsersForPersona = async () => {
  try {
    const res = await getAdminUserList()
    userList.value = res
  } catch (error) { 
    console.error(error) 
  }
}

/**
 * 获取并渲染选定买家画像模型及定向推送数据
 */
const fetchUserPersona = async () => {
  if (!selectedUserId.value) return
  try {
    const res = await getUserPersona(selectedUserId.value)
    personaData.value = res

    const recRes = await getRealTimeRecommendations(selectedUserId.value)
    userRecommendations.value = recRes || []

    nextTick(() => { 
      setTimeout(() => {
        initRadarChart() 
      }, 100)
    })
  } catch (error) {
    console.error(error)
  }
}

/**
 * 初始化用户综合价值雷达图 (增加防冲突安全销毁)
 */
const initRadarChart = () => {
  if (!radarChartRef.value || !personaData.value) return
  
  // 核心修复 1：安全清理，防 DOM 销毁后实例依然盘踞
  if (radarChartInstance) {
    radarChartInstance.dispose()
    radarChartInstance = null
  }

  // 保证容器 DOM 完全渲染再挂载
  const chartDom = radarChartRef.value
  if (!chartDom) return

  radarChartInstance = echarts.init(chartDom)
  const option = {
    tooltip: {},
    radar: {
      indicator: [
        { name: '活跃度 (R)', max: 100 },
        { name: '消费频次 (F)', max: 100 },
        { name: '氪金能力 (M)', max: 100 }
      ],
      axisName: { color: '#333', backgroundColor: '#f0f2f5', borderRadius: 3, padding: [3, 5] },
      splitArea: { areaStyle: { color: ['#f4f6f9', '#fff'] } }
    },
    series: [{
      name: '用户能力模型',
      type: 'radar',
      data: [{
        value: personaData.value.radarData,
        name: '综合实力评分',
        itemStyle: { color: '#F56C6C' },
        areaStyle: { color: 'rgba(245, 108, 108, 0.4)' }
      }]
    }]
  }
  radarChartInstance.setOption(option)
}

/**
 * 导航菜单切换调度 (修复切换白屏核心：每次切换销毁残留，延迟重新实例化)
 */
const handleMenuSelect = (index) => {
  activeMenu.value = index
  
  // 切换菜单时，必须彻底销毁旧实例，防止内存污染
  disposeAllCharts()

  if (index === 'orders') loadAdminOrders()
  else if (index === 'products') loadProducts()
  else if (index === 'personas') {
    loadUsersForPersona()
    // 如果之前选了人，切回来时异步重新绘制雷达图
    if (selectedUserId.value && personaData.value) {
      nextTick(() => {
        setTimeout(() => {
          initRadarChart()
        }, 150)
      })
    }
  }
  else if (index === 'dashboard') {
    nextTick(() => { 
      setTimeout(() => { 
        initPieChart()
        initLineChart() 
      }, 150) 
    })
  }
}

const pieChartRef = ref(null)
const lineChartRef = ref(null)
const stats = ref({ userCount: 0, itemCount: 0, commentCount: 0, orderCount: 0, pieData: [], lineCategory: [], lineData: [] })

/**
 * 初始化各大 IP 分类库存占比饼图
 */
const initPieChart = () => {
  if (!pieChartRef.value || stats.value.pieData.length === 0) return
  
  if (pieChartInstance) pieChartInstance.dispose()
  
  pieChartInstance = echarts.init(pieChartRef.value)
  pieChartInstance.setOption({
    tooltip: { trigger: 'item', formatter: '{a} <br/>{b} : {c}件 ({d}%)' },
    legend: { type: 'scroll', orient: 'vertical', right: '5%', top: 'center' },
    series: [{
      name: '库存分布', type: 'pie', radius: ['45%', '75%'], center: ['35%', '50%'],
      avoidLabelOverlap: false, itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false, position: 'center' },
      emphasis: { label: { show: true, fontSize: '20', fontWeight: 'bold' } },
      labelLine: { show: false }, data: stats.value.pieData
    }]
  })
}

/**
 * 初始化全站七日订单量趋势折线图
 */
const initLineChart = () => {
  if (!lineChartRef.value || stats.value.lineCategory.length === 0) return
  
  if (lineChartInstance) lineChartInstance.dispose()

  lineChartInstance = echarts.init(lineChartRef.value)
  lineChartInstance.setOption({
    tooltip: { trigger: 'axis' }, xAxis: { type: 'category', data: stats.value.lineCategory },
    yAxis: { type: 'value', name: '订单数 (笔)' }, grid: { left: '5%', right: '5%', bottom: '10%', containLabel: true },
    series: [{
      data: stats.value.lineData, type: 'line', smooth: true,
      lineStyle: { width: 4, color: '#F56C6C' }, itemStyle: { color: '#F56C6C' },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(245, 108, 108, 0.5)' }, { offset: 1, color: 'rgba(245, 108, 108, 0.0)' }]) }
    }]
  })
}

/**
 * 加载核心运营大屏统计数据
 */
const loadDashboardData = async () => {
  try {
    const res = await getAdminStats()
    stats.value = res
    nextTick(() => { initPieChart(); initLineChart() })
  } catch (error) { 
    console.error(error) 
  }
}

onMounted(() => {
  const userStr = localStorage.getItem('currentUser')
  if (!userStr || JSON.parse(userStr).role !== 'ADMIN') {
    ElMessage.error('非法越权访问，请登录管理员账号')
    router.push('/')
    return
  }
  loadDashboardData()
})

// 核心修复：组件卸载前强制销毁所有 ECharts，严防内存泄露崩溃
onBeforeUnmount(() => {
  disposeAllCharts()
})
</script>

<style scoped>
.admin-layout { background-color: #f4f6f9; min-height: 100vh; display: flex; flex-direction: column; }
.admin-header { display: flex; justify-content: space-between; align-items: center; background: #2c3e50; padding: 15px 30px; color: white; box-shadow: 0 2px 10px rgba(0,0,0,0.1); z-index: 10; }
.logo { font-size: 20px; font-weight: bold; letter-spacing: 1px; display: flex; align-items: center; gap: 10px; }
.header-actions { display: flex; align-items: center; }
.admin-body { display: flex; flex-grow: 1; overflow: hidden; }
.admin-sidebar { width: 220px; background: #fff; box-shadow: 2px 0 8px rgba(0,0,0,0.05); }
.sidebar-menu { height: 100%; border-right: none; }
:deep(.el-menu-item) { font-size: 15px; margin-top: 5px; }
:deep(.el-menu-item.is-active) { background-color: #f0f7ff; color: #409EFF; border-right: 3px solid #409EFF; font-weight: bold; }
.admin-main { flex-grow: 1; padding: 25px 30px; overflow-y: auto; }
.dashboard-content { width: 100%; }
.data-cards { margin-bottom: 25px; }
.data-card { display: flex; align-items: center; border-radius: 12px; border: none; box-shadow: 0 4px 12px rgba(0,0,0,0.03); transition: transform 0.3s; }
.data-card:hover { transform: translateY(-5px); }
:deep(.el-card__body) { display: flex; align-items: center; width: 100%; padding: 25px; }
.card-icon { font-size: 42px; margin-right: 15px; background: #f4f6f9; padding: 15px; border-radius: 12px; display: flex; align-items: center; justify-content: center; }
.card-info { flex-grow: 1; }
.card-title { font-size: 14px; color: #909399; margin-bottom: 8px; font-weight: bold; white-space: nowrap; }
.card-value { font-size: 32px; font-weight: 900; font-family: monospace; line-height: 1; }
.user-color { color: #409EFF; }
.item-color { color: #67C23A; }
.comment-color { color: #E6A23C; }
.order-color { color: #F56C6C; }
.chart-box { border-radius: 12px; border: none; box-shadow: 0 4px 12px rgba(0,0,0,0.03); padding-bottom: 10px; }
.chart-box h3 { margin-top: 0; color: #303133; font-size: 16px; border-left: 4px solid #409EFF; padding-left: 12px; margin-bottom: 20px; white-space: nowrap; }
.management-panel { width: 100%; animation: fadeIn 0.4s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
.panel-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.panel-header h2 { margin: 0; color: #333; font-size: 22px; border-left: 5px solid #409EFF; padding-left: 15px; }
.table-card { border-radius: 12px; border: none; box-shadow: 0 4px 12px rgba(0,0,0,0.03); padding: 5px; }
.order-item-detail { display: flex; align-items: center; margin-bottom: 12px; }
.order-item-img { width: 60px; height: 60px; border-radius: 6px; margin-right: 15px; border: 1px solid #f0f0f0; }
.order-item-info { flex-grow: 1; }
.order-item-name { font-size: 14px; font-weight: bold; color: #333; margin-bottom: 5px; }
.order-item-price { font-size: 14px; color: #ff5000; font-weight: bold; }
.order-item-qty { color: #999; font-size: 12px; font-weight: normal; margin-left: 8px; }
.clickable-item { cursor: pointer; transition: background 0.3s; padding: 8px; border-radius: 8px; margin-left: -8px; }
.clickable-item:hover { background-color: #f7f9fa; }

.persona-panel { width: 100%; }
.rfm-card { text-align: center; border-radius: 12px; padding: 15px 0; background: #fff; box-shadow: 0 4px 12px rgba(0,0,0,0.02); }
.rfm-title { font-size: 16px; color: #666; margin-bottom: 10px; font-weight: bold; }
.rfm-value { font-size: 32px; font-weight: 900; color: #409EFF; font-family: monospace; }

/* 核心修复 2：优化头部弹性伸缩盒，防止标签挤折行 */
.box-head { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  margin-bottom: 15px; 
  width: 100%;
  padding-right: 25px;   /* 👈 核心修复：强行往左挤 25 像素，留出绝对安全的右边距，防止标签贴边裁剪 */
  box-sizing: border-box; /* 👈 核心修复：确保 padding 不会撑大容器 */
}
.box-title {
  margin: 0;
  flex-shrink: 0; /* 禁止标题挤压 */
}
.header-status-tag {
  margin-left: auto; /* 强推到右侧 */
  flex-shrink: 0; /* 禁止标签压缩变形 */
}

.tags-cloud { display: flex; flex-wrap: wrap; gap: 15px; padding: 20px; background: #f9fbff; border-radius: 12px; min-height: 180px; align-items: center; justify-content: center; }
.dynamic-tag { font-size: 16px; padding: 12px 20px; border-radius: 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.persona-desc { margin-top: 25px; padding: 20px; background: #fffaf0; border-left: 4px solid #E6A23C; border-radius: 4px; font-size: 14px; color: #666; line-height: 1.8; }
.persona-desc span { font-weight: bold; color: #ff5000; }

.rec-card { border: none; cursor: pointer; transition: transform 0.2s; background: #fafafa; border-radius: 8px; }
.rec-card:hover { transform: translateY(-5px); box-shadow: 0 6px 16px rgba(0,0,0,0.1) !important; }

/* 核心修复 3：增加固定的外包裹区，控制高度防图片比例截断 */
.rec-img-wrapper {
  width: 100%;
  height: 140px;
  background-color: #f5f5f5;
  border-radius: 6px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}
.rec-img { 
  width: 100%; 
  height: 100%; 
}

.rec-info { padding-top: 10px; }
.rec-title { font-size: 13px; color: #333; margin: 0 0 5px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-weight: bold; }
.rec-price { color: #ff5000; font-weight: bold; font-size: 15px; margin: 0; }

.rfm-card :deep(.el-card__body),
.persona-panel .chart-box :deep(.el-card__body) { display: block !important; }
.rfm-card :deep(.el-card__body) { padding: 20px !important; }
</style>