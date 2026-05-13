<template>
  <div class="dashboard-container">
    <div class="page-header">
      <h2>仪表盘</h2>
      <div class="header-info">
        <span>欢迎回来，管理员</span>
        <span class="current-time">{{ currentTime }}</span>
      </div>
    </div>
    
    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-col :span="6" v-for="item in statsItems" :key="item.id">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: item.color + '20', color: item.color }">
              <component :is="item.icon" />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ item.value }}</div>
              <div class="stat-label">{{ item.label }}</div>
              <div class="stat-change" :class="item.change > 0 ? 'up' : 'down'">
                <el-icon>
                  <CaretTop v-if="item.change > 0" />
                  <CaretBottom v-else />
                </el-icon>
                <span>{{ Math.abs(item.change) }}%</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </div>
    
    <!-- 图表区域 -->
    <div class="charts-container">
      <el-row :gutter="20">
        <!-- 今日停车趋势 -->
        <el-col :span="12">
          <el-card class="chart-card" :body-style="{ padding: '20px' }">
            <div class="chart-header">
              <h3>今日停车趋势</h3>
              <el-select v-model="timeRange" placeholder="选择时间范围" size="small">
                <el-option label="今日" value="today" />
                <el-option label="本周" value="week" />
                <el-option label="本月" value="month" />
              </el-select>
            </div>
            <div ref="parkingChartRef" class="chart-content"></div>
          </el-card>
        </el-col>
        
        <!-- 收入统计 -->
        <el-col :span="12">
          <el-card class="chart-card" :body-style="{ padding: '20px' }">
            <div class="chart-header">
              <h3>收入统计</h3>
              <el-select v-model="incomeTimeRange" placeholder="选择时间范围" size="small">
                <el-option label="今日" value="today" />
                <el-option label="本周" value="week" />
                <el-option label="本月" value="month" />
              </el-select>
            </div>
            <div ref="incomeChartRef" class="chart-content"></div>
          </el-card>
        </el-col>
        
        <!-- 车位使用情况 -->
        <el-col :span="12">
          <el-card class="chart-card" :body-style="{ padding: '20px' }">
            <div class="chart-header">
              <h3>车位使用情况</h3>
            </div>
            <div ref="spaceChartRef" class="chart-content"></div>
          </el-card>
        </el-col>
        
        <!-- IC卡支付数据波动统计 -->
        <el-col :span="12">
          <el-card class="chart-card" :body-style="{ padding: '20px' }">
            <div class="chart-header">
              <h3>IC卡支付数据波动统计</h3>
            </div>
            <div ref="paymentChartRef" class="chart-content"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 最近停车记录 -->
    <div class="recent-records">
      <el-card class="record-card" :body-style="{ padding: '20px' }">
        <div class="chart-header">
          <h3>最近停车记录</h3>
          <el-button type="primary" size="small" @click="handleViewAll">
            <el-icon><ArrowRight /></el-icon>
            查看全部
          </el-button>
        </div>
        <el-table :data="recentRecords" stripe border style="width: 100%">
          <el-table-column prop="licensePlate" label="车牌号" width="120" />
          <el-table-column prop="spaceNumber" label="车位号" width="100" />
          <el-table-column prop="enterTime" label="入场时间" width="180">
            <template #default="scope">
              {{ formatDate(scope.row.enterTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="exitTime" label="出场时间" width="180">
            <template #default="scope">
              {{ scope.row.exitTime ? formatDate(scope.row.exitTime) : '未出场' }}
            </template>
          </el-table-column>
          <el-table-column prop="totalFee" label="费用(元)" width="100">
            <template #default="scope">
              <span :class="scope.row.totalFee > 0 ? 'fee-text' : ''">{{ scope.row.totalFee }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import {
  User, Location, Present, Money,
  CaretTop, CaretBottom, ArrowRight
} from '@element-plus/icons-vue'

const router = useRouter()

// 当前时间
const currentTime = ref(dayjs().format('YYYY-MM-DD HH:mm:ss'))

// 统计卡片数据
const statsItems = ref([
  {
    id: 1,
    icon: User,
    value: 1234,
    label: '总用户数',
    change: 5.2,
    color: '#1677FF',
    iconName: 'User'
  },
  {
    id: 2,
    icon: Location,
    value: 200,
    label: '总车位数',
    change: -2.1,
    color: '#52c41a',
    iconName: 'Location'
  },
  {
    id: 3,
    icon: Present,
    value: 89,
    label: '今日停车数',
    change: 12.5,
    color: '#faad14',
    iconName: 'Present'
  },
  {
    id: 4,
    icon: Money,
    value: 1234.56,
    label: '今日收入',
    change: 8.3,
    color: '#f5222d',
    iconName: 'Money'
  }
])

// 时间范围
const timeRange = ref('today')
const incomeTimeRange = ref('today')

// 图表引用
const parkingChartRef = ref(null)
const incomeChartRef = ref(null)
const spaceChartRef = ref(null)
const paymentChartRef = ref(null)

// 图表实例
let parkingChart = null
let incomeChart = null
let spaceChart = null
let paymentChart = null

// 最近停车记录
const recentRecords = ref([
  {
    id: 1,
    licensePlate: '京A12345',
    spaceNumber: 'A-001',
    enterTime: new Date().toISOString(),
    exitTime: null,
    totalFee: 0,
    status: 'IN_PROGRESS'
  },
  {
    id: 2,
    licensePlate: '沪B67890',
    spaceNumber: 'B-002',
    enterTime: new Date(Date.now() - 3600000).toISOString(),
    exitTime: new Date().toISOString(),
    totalFee: 10,
    status: 'COMPLETED'
  },
  {
    id: 3,
    licensePlate: '粤C24680',
    spaceNumber: 'C-003',
    enterTime: new Date(Date.now() - 7200000).toISOString(),
    exitTime: new Date(Date.now() - 3600000).toISOString(),
    totalFee: 20,
    status: 'COMPLETED'
  }
])

// 初始化图表
onMounted(() => {
  // 更新当前时间
  setInterval(() => {
    currentTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss')
  }, 1000)
  
  // 初始化所有图表
  initParkingChart()
  initIncomeChart()
  initSpaceChart()
  initPaymentChart()
  
  // 监听窗口大小变化，重新渲染图表
  window.addEventListener('resize', handleResize)
})

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    'IN_PROGRESS': '停车中',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || '未知'
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    'IN_PROGRESS': 'warning',
    'COMPLETED': 'success',
    'CANCELLED': 'danger'
  }
  return typeMap[status] || 'default'
}

// 初始化今日停车趋势图表
const initParkingChart = () => {
  if (!parkingChartRef.value) return
  
  parkingChart = echarts.init(parkingChartRef.value)
  
  const option = {
    title: {
      show: false
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['00:00', '02:00', '04:00', '06:00', '08:00', '10:00', '12:00', '14:00', '16:00', '18:00', '20:00', '22:00']
    },
    yAxis: {
      type: 'value',
      name: '车辆数'
    },
    series: [
      {
        name: '今日停车数',
        type: 'line',
        stack: '总量',
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(22, 119, 255, 0.5)' },
            { offset: 1, color: 'rgba(22, 119, 255, 0.1)' }
          ])
        },
        emphasis: {
          focus: 'series'
        },
        data: [10, 5, 8, 20, 35, 45, 30, 25, 40, 55, 45, 30]
      }
    ]
  }
  
  parkingChart.setOption(option)
}

// 初始化收入统计图表
const initIncomeChart = () => {
  if (!incomeChartRef.value) return
  
  incomeChart = echarts.init(incomeChartRef.value)
  
  const option = {
    title: {
      show: false
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '24:00']
    },
    yAxis: {
      type: 'value',
      name: '收入(元)'
    },
    series: [
      {
        name: '收入',
        type: 'bar',
        data: [50, 120, 350, 420, 380, 250, 100],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#f5222d' },
            { offset: 1, color: '#faad14' }
          ])
        }
      }
    ]
  }
  
  incomeChart.setOption(option)
}

// 初始化车位使用情况图表
const initSpaceChart = () => {
  if (!spaceChartRef.value) return
  
  spaceChart = echarts.init(spaceChartRef.value)
  
  const option = {
    title: {
      show: false
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '车位使用情况',
        type: 'pie',
        radius: '60%',
        data: [
          { value: 120, name: '已占用', itemStyle: { color: '#f5222d' } },
          { value: 50, name: '已预约', itemStyle: { color: '#faad14' } },
          { value: 30, name: '可用', itemStyle: { color: '#52c41a' } },
          { value: 5, name: '维护中', itemStyle: { color: '#1677FF' } }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        label: {
          formatter: '{b}: {c} ({d}%)'
        }
      }
    ]
  }
  
  spaceChart.setOption(option)
}

// 初始化IC卡支付数据波动统计图表
const initPaymentChart = () => {
  if (!paymentChartRef.value) return
  
  paymentChart = echarts.init(paymentChartRef.value)
  
  const option = {
    title: {
      show: false
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['00:00', '02:00', '04:00', '06:00', '08:00', '10:00', '12:00', '14:00', '16:00', '18:00', '20:00', '22:00']
    },
    yAxis: {
      type: 'value',
      name: '支付次数'
    },
    series: [
      {
        name: 'IC卡支付',
        type: 'line',
        stack: '总量',
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(114, 46, 209, 0.5)' },
            { offset: 1, color: 'rgba(114, 46, 209, 0.1)' }
          ])
        },
        emphasis: {
          focus: 'series'
        },
        data: [5, 3, 2, 8, 15, 25, 18, 20, 30, 35, 28, 15],
        itemStyle: {
          color: '#722ED1'
        }
      }
    ]
  }
  
  paymentChart.setOption(option)
}

// 窗口大小变化，重新渲染图表
const handleResize = () => {
  parkingChart && parkingChart.resize()
  incomeChart && incomeChart.resize()
  spaceChart && spaceChart.resize()
  paymentChart && paymentChart.resize()
}

// 查看全部记录
const handleViewAll = () => {
  router.push('/parking-records')
}

// 监听时间范围变化，更新图表
watch(timeRange, (newVal) => {
  // 这里可以根据时间范围重新加载数据并更新图表
  console.log('时间范围变化:', newVal)
})

watch(incomeTimeRange, (newVal) => {
  // 这里可以根据时间范围重新加载数据并更新图表
  console.log('收入时间范围变化:', newVal)
})
</script>

<style scoped>
.dashboard-container {
  width: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #333;
  font-size: 20px;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 20px;
  color: #666;
}

.current-time {
  font-weight: 500;
  color: #333;
}

/* 统计卡片样式 */
.stats-cards {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.stat-card {
  height: 140px;
  transition: all 0.3s ease;
  cursor: pointer;
  flex: 1;
  min-width: 240px;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  height: 100%;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 20px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.stat-change {
  font-size: 12px;
  display: flex;
  align-items: center;
}

.stat-change.up {
  color: #52c41a;
}

.stat-change.down {
  color: #f5222d;
}

.stat-change .el-icon {
  font-size: 10px;
  margin-right: 2px;
}

/* 图表容器样式 */
.charts-container {
  margin-bottom: 20px;
}

.chart-card {
  margin-bottom: 20px;
  height: 300px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-header h3 {
  margin: 0;
  color: #333;
  font-size: 16px;
}

.chart-content {
  height: calc(100% - 60px);
  width: 100%;
}

/* 最近记录样式 */
.recent-records {
  margin-bottom: 20px;
}

.record-card {
  height: auto;
}

.record-card .chart-header {
  margin-bottom: 15px;
}

.fee-text {
  color: #f56c6c;
  font-weight: 500;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .stats-cards {
    flex-direction: column;
  }
  
  .stat-card {
    min-width: 100%;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-info {
    margin-top: 10px;
  }
}
</style>
