<template>
  <div class="admin-layout">
    <!-- 🌟 顶栏完全保持原样 -->
    <header class="admin-header">
      <div class="logo">🚀 TrendyToy 全局数据指挥中心</div>
      <div class="header-actions">
        <el-tag type="danger" effect="dark" style="margin-right: 15px;">当前身份: 超级管理员</el-tag>
        <el-button type="info" plain @click="router.push('/')">← 返回前台商城</el-button>
      </div>
    </header>

    <div class="admin-body">
      <!-- 🌟 新增：左侧功能菜单栏 -->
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
        </el-menu>
      </aside>

      <!-- 🌟 右侧动态工作区 -->
      <main class="admin-main">
        
        <!-- ================= 模块 1：原有的数据大屏 ================= -->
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

        <!-- ================= 模块 2：商品上架管理 (全新 UI 壳子) ================= -->
        <div v-if="activeMenu === 'products'" class="management-panel">
          <div class="panel-header">
            <h2>商品库管理</h2>
            <el-button type="primary" size="large" icon="Plus">发布新潮玩</el-button>
          </div>
          <el-card shadow="never" class="table-card">
            <el-table :data="[]" border stripe style="width: 100%">
              <el-table-column prop="id" label="商品ID" width="100" />
              <el-table-column prop="imageUrl" label="主图" width="120" />
              <el-table-column prop="name" label="商品名称" min-width="200" />
              <el-table-column prop="currentPrice" label="当前价格" width="120" />
              <el-table-column prop="ipSeries" label="IP系列" width="150" />
              <el-table-column label="操作" width="180" fixed="right">
                <template #default>
                  <el-button size="small" type="primary" plain>编辑</el-button>
                  <el-button size="small" type="danger" plain>下架</el-button>
                </template>
              </el-table-column>
              <template #empty>
                <el-empty description="等待接入后端真实商品数据..." />
              </template>
            </el-table>
          </el-card>
        </div>

        <!-- ================= 模块 3：订单发货中心 (全新 UI 壳子) ================= -->
        <div v-if="activeMenu === 'orders'" class="management-panel">
          <div class="panel-header">
            <h2>订单与发货调度</h2>
            <el-tag type="warning" effect="dark">当前有待发货订单！</el-tag>
          </div>
          <el-card shadow="never" class="table-card">
            <el-table :data="[]" border stripe style="width: 100%">
              <el-table-column prop="orderNo" label="订单号" width="220" />
              <el-table-column prop="createTime" label="下单时间" width="180" />
              <el-table-column prop="totalAmount" label="订单金额" width="120" />
              <el-table-column prop="status" label="发货状态" width="120" />
              <el-table-column label="操作" min-width="150" fixed="right">
                <template #default>
                  <el-button size="small" type="success" icon="Van">一键发货</el-button>
                </template>
              </el-table-column>
              <template #empty>
                <el-empty description="等待接入后端真实订单数据..." />
              </template>
            </el-table>
          </el-card>
        </div>

      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import * as echarts from 'echarts'
// 🌟 引入新菜单所需的图标
import { UserFilled, GoodsFilled, Comment, List, DataLine, Goods, Van, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 🌟 新增：左侧菜单激活状态
const activeMenu = ref('dashboard')

const handleMenuSelect = (index) => {
  activeMenu.value = index
}

// ============== 原有数据大屏逻辑 (完全无损保留) ==============
const pieChartRef = ref(null)
const lineChartRef = ref(null)

const stats = ref({
  userCount: 0,
  itemCount: 0,
  commentCount: 0,
  orderCount: 0,
  pieData: [],
  lineCategory: [],
  lineData: []
})

const initPieChart = () => {
  if (!pieChartRef.value || stats.value.pieData.length === 0) return
  const myChart = echarts.init(pieChartRef.value)
  const option = {
    tooltip: { trigger: 'item', formatter: '{a} <br/>{b} : {c}件 ({d}%)' },
    legend: { type: 'scroll', orient: 'vertical', right: '5%', top: 'center' },
    series: [
      {
        name: '库存分布',
        type: 'pie',
        radius: ['45%', '75%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: { label: { show: true, fontSize: '20', fontWeight: 'bold' } },
        labelLine: { show: false },
        data: stats.value.pieData
      }
    ]
  }
  myChart.setOption(option)
}

const initLineChart = () => {
  if (!lineChartRef.value || stats.value.lineCategory.length === 0) return
  const myChart = echarts.init(lineChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: stats.value.lineCategory },
    yAxis: { type: 'value', name: '订单数 (笔)' },
    grid: { left: '5%', right: '5%', bottom: '10%', containLabel: true },
    series: [
      {
        data: stats.value.lineData,
        type: 'line',
        smooth: true,
        lineStyle: { width: 4, color: '#F56C6C' },
        itemStyle: { color: '#F56C6C' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 108, 108, 0.5)' },
            { offset: 1, color: 'rgba(245, 108, 108, 0.0)' }
          ])
        }
      }
    ]
  }
  myChart.setOption(option)
}

const loadDashboardData = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/admin/stats')
    stats.value = res.data
    nextTick(() => {
      initPieChart()
      initLineChart()
    })
  } catch (error) {
    ElMessage.error('获取监控数据失败，请确保后端正常运行！')
  }
}

onMounted(() => {
  const userStr = localStorage.getItem('currentUser')
  if (!userStr || JSON.parse(userStr).role !== 'ADMIN') {
    ElMessage.error('非法闯入！只有超级管理员才能查看数据中枢！')
    router.push('/')
    return
  }
  loadDashboardData()
})
</script>

<style scoped>
.admin-layout { background-color: #f4f6f9; min-height: 100vh; display: flex; flex-direction: column; }
.admin-header { display: flex; justify-content: space-between; align-items: center; background: #2c3e50; padding: 15px 30px; color: white; box-shadow: 0 2px 10px rgba(0,0,0,0.1); z-index: 10; }
.logo { font-size: 20px; font-weight: bold; letter-spacing: 1px; display: flex; align-items: center; gap: 10px; }
.header-actions { display: flex; align-items: center; }

/* 🌟 新增：左右分栏布局 */
.admin-body { display: flex; flex-grow: 1; overflow: hidden; }
.admin-sidebar { width: 220px; background: #fff; box-shadow: 2px 0 8px rgba(0,0,0,0.05); }
.sidebar-menu { height: 100%; border-right: none; }
:deep(.el-menu-item) { font-size: 15px; margin-top: 5px; }
:deep(.el-menu-item.is-active) { background-color: #f0f7ff; color: #409EFF; border-right: 3px solid #409EFF; font-weight: bold; }

.admin-main { flex-grow: 1; padding: 25px 30px; overflow-y: auto; }

/* 原有大屏样式无缝迁移 */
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

.chart-box { border-radius: 12px; border: none; box-shadow: 0 4px 12px rgba(0,0,0,0.03); }
.chart-box h3 { margin-top: 0; color: #303133; font-size: 16px; border-left: 4px solid #409EFF; padding-left: 12px; margin-bottom: 20px; white-space: nowrap; }

/* 新增：后台管理面板通用样式 */
.management-panel { width: 100%; animation: fadeIn 0.4s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
.panel-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.panel-header h2 { margin: 0; color: #333; font-size: 22px; border-left: 5px solid #409EFF; padding-left: 15px; }
.table-card { border-radius: 12px; border: none; box-shadow: 0 4px 12px rgba(0,0,0,0.03); padding: 5px; }
</style>