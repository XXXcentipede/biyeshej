<template>
  <div class="statistics-container">
    <el-card shadow="hover" class="mb-4">
      <template #header>
        <div class="card-header">
          <span>统计分析</span>
          <el-dropdown @command="handleTimeRangeChange">
            <el-button type="primary" size="small">
              {{ timeRangeText }} <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="today">今日</el-dropdown-item>
                <el-dropdown-item command="week">本周</el-dropdown-item>
                <el-dropdown-item command="month">本月</el-dropdown-item>
                <el-dropdown-item command="year">本年</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </template>
      
      <!-- 数据概览 -->
      <div class="overview-stats">
        <el-statistic title="总停车位" value="100" suffix="个" class="stat-item">
          <template #prefix>
            <el-icon color="#409eff"><location /></el-icon>
          </template>
        </el-statistic>
        <el-statistic title="已使用" value="68" suffix="个" class="stat-item" value-style="color: #67c23a;">
          <template #prefix>
            <el-icon color="#67c23a"><check /></el-icon>
          </template>
        </el-statistic>
        <el-statistic title="空闲" value="32" suffix="个" class="stat-item" value-style="color: #f56c6c;">
          <template #prefix>
            <el-icon color="#f56c6c"><close /></el-icon>
          </template>
        </el-statistic>
        <el-statistic title="今日收入" value="1280" suffix="元" class="stat-item" value-style="color: #e6a23c;">
          <template #prefix>
            <el-icon color="#e6a23c"><money /></el-icon>
          </template>
        </el-statistic>
      </div>
    </el-card>

    <!-- 图表区域 -->
    <div class="charts-grid">
      <!-- 车位使用趋势 -->
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <span>车位使用趋势</span>
        </template>
        <div ref="spaceTrendChart" class="chart"></div>
      </el-card>

      <!-- 收入统计 -->
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <span>收入统计</span>
        </template>
        <div ref="incomeChart" class="chart"></div>
      </el-card>

      <!-- 停车时长分布 -->
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <span>停车时长分布</span>
        </template>
        <div ref="durationChart" class="chart"></div>
      </el-card>

      <!-- IC卡支付数据波动统计 -->
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <span>IC卡支付数据波动统计</span>
        </template>
        <div ref="paymentChart" class="chart"></div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { ArrowDown, Location, Check, Close, Money } from '@element-plus/icons-vue'

// 时间范围
const timeRange = ref('today')
const timeRangeText = ref('今日')

// 图表引用
const spaceTrendChart = ref(null)
const incomeChart = ref(null)
const durationChart = ref(null)
const paymentChart = ref(null)

// 图表实例
let spaceTrendChartInstance = null
let incomeChartInstance = null
let durationChartInstance = null
let paymentChartInstance = null

// 时间范围切换
const handleTimeRangeChange = (command) => {
  timeRange.value = command
  switch (command) {
    case 'today':
      timeRangeText.value = '今日'
      break
    case 'week':
      timeRangeText.value = '本周'
      break
    case 'month':
      timeRangeText.value = '本月'
      break
    case 'year':
      timeRangeText.value = '本年'
      break
  }
  // 更新图表数据
  updateCharts()
}

// 初始化图表
const initCharts = () => {
  // 车位使用趋势图
  spaceTrendChartInstance = echarts.init(spaceTrendChart.value)
  // 收入统计图表
  incomeChartInstance = echarts.init(incomeChart.value)
  // 停车时长分布
  durationChartInstance = echarts.init(durationChart.value)
  // 支付方式占比
  paymentChartInstance = echarts.init(paymentChart.value)
  
  updateCharts()
}

// 更新图表数据
const updateCharts = () => {
  // 模拟数据
  const spaceTrendOption = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}: {c}个'
    },
    xAxis: {
      type: 'category',
      data: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00']
    },
    yAxis: {
      type: 'value',
      name: '使用车位（个）'
    },
    series: [{
      data: [30, 25, 80, 95, 70, 50],
      type: 'line',
      smooth: true,
      itemStyle: {
        color: '#409eff'
      }
    }]
  }

  const incomeOption = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}: {c}元'
    },
    xAxis: {
      type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: {
      type: 'value',
      name: '收入（元）'
    },
    series: [{
      data: [1200, 1800, 1500, 2000, 1600, 2500, 2800],
      type: 'bar',
      itemStyle: {
        color: '#e6a23c'
      }
    }]
  }

  const durationOption = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}次 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [{
      name: '停车时长',
      type: 'pie',
      radius: '70%',
      center: ['50%', '50%'],
      data: [
        { value: 35, name: '1小时以内' },
        { value: 25, name: '1-3小时' },
        { value: 20, name: '3-6小时' },
        { value: 15, name: '6-12小时' },
        { value: 5, name: '12小时以上' }
      ],
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }]
  }

  const paymentOption = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}: {c}次',
      axisPointer: {
        type: 'cross'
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
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: {
      type: 'value',
      name: '支付次数'
    },
    series: [{
      name: 'IC卡支付',
      type: 'line',
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(114, 46, 209, 0.5)' },
          { offset: 1, color: 'rgba(114, 46, 209, 0.1)' }
        ])
      },
      itemStyle: {
        color: '#722ED1'
      },
      data: [85, 72, 90, 105, 80, 130, 115]
    }]
  }

  // 更新图表
  spaceTrendChartInstance.setOption(spaceTrendOption)
  incomeChartInstance.setOption(incomeOption)
  durationChartInstance.setOption(durationOption)
  paymentChartInstance.setOption(paymentOption)
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  spaceTrendChartInstance?.resize()
  incomeChartInstance?.resize()
  durationChartInstance?.resize()
  paymentChartInstance?.resize()
}

// 生命周期钩子
onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  // 销毁图表实例
  spaceTrendChartInstance?.dispose()
  incomeChartInstance?.dispose()
  durationChartInstance?.dispose()
  paymentChartInstance?.dispose()
})
</script>

<style scoped>
.statistics-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.overview-stats {
  display: flex;
  gap: 20px;
  margin-top: 20px;
}

.stat-item {
  flex: 1;
  text-align: center;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.charts-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-top: 20px;
}

.chart-card {
  height: 350px;
}

.chart {
  width: 100%;
  height: calc(100% - 50px);
}

.mb-4 {
  margin-bottom: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .overview-stats {
    flex-direction: column;
  }
  
  .charts-grid {
    grid-template-columns: 1fr;
  }
}
</style>