<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-info">
            <div class="stat-label">用户总数</div>
            <div class="stat-value">{{ stats.totalUsers || 0 }}</div>
          </div>
          <el-icon :size="40" color="#1677ff"><User /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-info">
            <div class="stat-label">认证用户</div>
            <div class="stat-value">{{ stats.authUsers || 0 }}</div>
          </div>
          <el-icon :size="40" color="#52c41a"><CircleCheck /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-info">
            <div class="stat-label">图书总数</div>
            <div class="stat-value">{{ stats.totalBooks || 0 }}</div>
          </div>
          <el-icon :size="40" color="#faad14"><Reading /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-info">
            <div class="stat-label">兑换订单</div>
            <div class="stat-value">{{ stats.totalOrders || 0 }}</div>
          </div>
          <el-icon :size="40" color="#ff4d4f"><Tickets /></el-icon>
        </div>
      </el-col>
    </el-row>

    <!-- 图表第一行 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <h3>用户增长趋势</h3>
          <div ref="userTrendRef" class="chart"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <h3>图书分类分布</h3>
          <div ref="bookCategoryRef" class="chart"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表第二行 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <h3>订单状态分布</h3>
          <div ref="orderStatusRef" class="chart"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <h3>积分变动趋势</h3>
          <div ref="pointsTrendRef" class="chart"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表第三行 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <div class="chart-card">
          <h3>图书上架趋势</h3>
          <div ref="bookTrendRef" class="chart"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <h3>热门图书TOP10</h3>
          <div ref="hotBooksRef" class="chart"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <h3>认证统计</h3>
          <div ref="authStatsRef" class="chart"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getDashboardData } from '../api/dashboard'

const stats = ref({})
const userTrendRef = ref()
const bookCategoryRef = ref()
const orderStatusRef = ref()
const pointsTrendRef = ref()
const bookTrendRef = ref()
const hotBooksRef = ref()
const authStatsRef = ref()
const charts = []

const initChart = (el) => {
  const chart = echarts.init(el)
  charts.push(chart)
  return chart
}

const renderCharts = (data) => {
  // 用户增长趋势 - 折线图
  if (data.userTrend && userTrendRef.value) {
    initChart(userTrendRef.value).setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: data.userTrend.map(i => i.month) },
      yAxis: { type: 'value' },
      series: [{ data: data.userTrend.map(i => i.count), type: 'line', smooth: true, areaStyle: { color: 'rgba(22,119,255,0.1)' }, lineStyle: { color: '#1677ff' }, itemStyle: { color: '#1677ff' } }],
      grid: { left: 40, right: 20, top: 20, bottom: 30 }
    })
  }
  // 图书分类 - 饼图
  if (data.bookCategory && bookCategoryRef.value) {
    initChart(bookCategoryRef.value).setOption({
      tooltip: { trigger: 'item' },
      series: [{ type: 'pie', radius: ['40%', '70%'], data: data.bookCategory.map(i => ({ name: i.name, value: i.value })), label: { formatter: '{b}: {c}' } }]
    })
  }
  // 订单状态 - 饼图
  if (data.orderStatus && orderStatusRef.value) {
    const statusMap = { 0: '申请中', 1: '待自提', 2: '已完成', 3: '已取消', 4: '已拒绝' }
    initChart(orderStatusRef.value).setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{ type: 'pie', radius: '65%', data: data.orderStatus.map(i => ({ name: statusMap[i.status] || i.status, value: i.count })) }]
    })
  }
  // 积分趋势 - 折线图
  if (data.pointsTrend && pointsTrendRef.value) {
    initChart(pointsTrendRef.value).setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['收入', '支出'], bottom: 0 },
      xAxis: { type: 'category', data: data.pointsTrend.map(i => i.month) },
      yAxis: { type: 'value' },
      series: [
        { name: '收入', data: data.pointsTrend.map(i => i.income || 0), type: 'line', smooth: true, areaStyle: { color: 'rgba(82,196,26,0.1)' }, lineStyle: { color: '#52c41a' }, itemStyle: { color: '#52c41a' } },
        { name: '支出', data: data.pointsTrend.map(i => i.expense || 0), type: 'line', smooth: true, areaStyle: { color: 'rgba(255,77,79,0.1)' }, lineStyle: { color: '#ff4d4f' }, itemStyle: { color: '#ff4d4f' } }
      ],
      grid: { left: 50, right: 20, top: 20, bottom: 40 }
    })
  }
  // 图书上架趋势 - 柱状图
  if (data.bookTrend && bookTrendRef.value) {
    initChart(bookTrendRef.value).setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: data.bookTrend.map(i => i.month), axisLabel: { rotate: 30 } },
      yAxis: { type: 'value' },
      series: [{ data: data.bookTrend.map(i => i.count), type: 'bar', itemStyle: { color: '#1677ff', borderRadius: [4, 4, 0, 0] } }],
      grid: { left: 40, right: 10, top: 20, bottom: 40 }
    })
  }
  // 热门图书 - 水平柱状图
  if (data.hotBooks && hotBooksRef.value) {
    initChart(hotBooksRef.value).setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: data.hotBooks.map(i => i.name).reverse(), axisLabel: { width: 80, overflow: 'truncate' } },
      series: [{ data: data.hotBooks.map(i => i.value).reverse(), type: 'bar', itemStyle: { color: '#faad14', borderRadius: [0, 4, 4, 0] } }],
      grid: { left: 100, right: 20, top: 10, bottom: 20 }
    })
  }
  // 认证统计 - 环形图
  if (data.authStats && authStatsRef.value) {
    const colors = ['#faad14', '#52c41a', '#ff4d4f']
    const authData = [
      { name: '待审核', value: data.authStats.pending || 0 },
      { name: '已通过', value: data.authStats.passed || 0 },
      { name: '已拒绝', value: data.authStats.rejected || 0 }
    ]
    initChart(authStatsRef.value).setOption({
      tooltip: { trigger: 'item' },
      series: [{ type: 'pie', radius: ['45%', '70%'], data: authData.map((item, idx) => ({ ...item, itemStyle: { color: colors[idx] } })), label: { formatter: '{b}\n{c}' } }]
    })
  }
}

const handleResize = () => { charts.forEach(c => c.resize()) }

onMounted(async () => {
  const res = await getDashboardData()
  if (res.code === 200) {
    stats.value = res.data
    await nextTick()
    renderCharts(res.data)
    window.addEventListener('resize', handleResize)
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
})
</script>

<style scoped>
.stat-cards { margin-bottom: 16px; }
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.06);
}
.stat-label { color: #999; font-size: 14px; margin-bottom: 8px; }
.stat-value { font-size: 28px; font-weight: 600; color: #1a1a1a; }
.chart-row { margin-bottom: 16px; }
.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.06);
}
.chart-card h3 { font-size: 15px; color: #333; margin: 0 0 12px; font-weight: 500; }
.chart { height: 280px; }
</style>
