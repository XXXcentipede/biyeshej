<template>
  <div class="parking-record-list-container">
    <div class="page-header">
      <h2>停车记录管理</h2>
      <div class="header-buttons">
        <el-button @click="handleRefresh">
          <el-icon><RefreshRight /></el-icon>
          刷新
        </el-button>
        <el-button type="primary" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出记录
        </el-button>
      </div>
    </div>
    
    <div class="card-container">
      <div class="search-filter">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input 
              v-model="searchForm.licensePlate" 
              placeholder="请输入车牌号" 
              class="search-input"
              :prefix-icon="Search"
              clearable
            />
          </el-col>
          <el-col :span="6">
            <el-select 
              v-model="searchForm.status" 
              placeholder="请选择状态"
              clearable
              class="filter-select"
            >
              <el-option label="停车中" value="IN_PROGRESS" />
              <el-option label="已完成" value="COMPLETED" />
              <el-option label="已取消" value="CANCELLED" />
            </el-select>
          </el-col>
          <el-col :span="12">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm:ss"
              :shortcuts="dateShortcuts"
              clearable
            />
          </el-col>
        </el-row>
        <div class="filter-buttons">
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><RefreshRight /></el-icon>
            重置
          </el-button>
        </div>
      </div>
      
      <el-table 
        :data="parkingRecordList" 
        stripe 
        border 
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="记录ID" width="100" />
        <el-table-column prop="licensePlate" label="车牌号" width="120" />
        <el-table-column prop="spaceNumber" label="车位号" width="120">
          <template #default="scope">
            <el-tag type="info">{{ scope.row.spaceNumber }}</el-tag>
          </template>
        </el-table-column>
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
        <el-table-column prop="duration" label="停车时长" width="120">
          <template #default="scope">
            {{ formatDuration(scope.row.duration) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalFee" label="总费用(元)" width="120">
          <template #default="scope">
            <span v-if="scope.row.totalFee > 0" class="fee-text">{{ scope.row.totalFee }}</span>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag 
              :type="getStatusType(scope.row.status)"
            >
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentStatus" label="支付状态" width="120">
          <template #default="scope">
            <el-tag 
              :type="getPaymentStatusType(scope.row.paymentStatus)"
            >
              {{ getPaymentStatusText(scope.row.paymentStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small" 
              @click="handleViewRecord(scope.row)"
              :icon="View"
              circle
              class="btn-view"
            />
            <el-button 
              v-if="scope.row.status === 'IN_PROGRESS'"
              type="success" 
              size="small" 
              @click="handleEndParking(scope.row)"
              :icon="Stopwatch"
              circle
              class="btn-end"
            />
            <el-button 
              v-if="scope.row.status === 'COMPLETED' && scope.row.paymentStatus === 'UNPAID'"
              type="warning" 
              size="small" 
              @click="handlePay(scope.row)"
              :icon="Money"
              circle
              class="btn-pay"
            />
            <el-button 
              type="danger" 
              size="small" 
              @click="handleDeleteRecord(scope.row)"
              :icon="Delete"
              circle
              class="btn-delete"
            />
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    
    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="'停车记录详情 - ' + (selectedRecord.licensePlate || '')"
      width="600px"
    >
      <div class="detail-content" v-if="selectedRecord.id">
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">车牌号</div>
              <div class="detail-value">{{ selectedRecord.licensePlate }}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">车位号</div>
              <div class="detail-value">{{ selectedRecord.spaceNumber }}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">入场时间</div>
              <div class="detail-value">{{ formatDate(selectedRecord.enterTime) }}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">出场时间</div>
              <div class="detail-value">{{ selectedRecord.exitTime ? formatDate(selectedRecord.exitTime) : '未出场' }}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">停车时长</div>
              <div class="detail-value">{{ formatDuration(selectedRecord.duration) }}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">总费用</div>
              <div class="detail-value fee">{{ selectedRecord.totalFee }} 元</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">状态</div>
              <div class="detail-value">
                <el-tag :type="getStatusType(selectedRecord.status)">
                  {{ getStatusText(selectedRecord.status) }}
                </el-tag>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">支付状态</div>
              <div class="detail-value">
                <el-tag :type="getPaymentStatusType(selectedRecord.paymentStatus)">
                  {{ getPaymentStatusText(selectedRecord.paymentStatus) }}
                </el-tag>
              </div>
            </div>
          </el-col>
          <el-col :span="24">
            <div class="detail-item">
              <div class="detail-label">备注</div>
              <div class="detail-value">{{ selectedRecord.remark || '无' }}</div>
            </div>
          </el-col>
        </el-row>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  RefreshRight, Download, Search, View, Stopwatch, Money, Delete 
} from '@element-plus/icons-vue'
import { recordApi } from '../../api/record'
import dayjs from 'dayjs'
import duration from 'dayjs/plugin/duration'

dayjs.extend(duration)

const router = useRouter()

// 停车记录列表数据
const parkingRecordList = ref([])
// 搜索表单
const searchForm = ref({
  licensePlate: '',
  status: '',
  dateRange: []
})
// 分页信息
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})
// 选中的记录
const selection = ref([])
const selectedRecord = ref({})
// 详情对话框状态
const detailDialogVisible = ref(false)
// 日期快捷选项
const dateShortcuts = [
  { text: '今天', value: () => [dayjs().startOf('day'), dayjs().endOf('day')] },
  { text: '昨天', value: () => [dayjs().subtract(1, 'day').startOf('day'), dayjs().subtract(1, 'day').endOf('day')] },
  { text: '最近7天', value: () => [dayjs().subtract(6, 'day').startOf('day'), dayjs().endOf('day')] },
  { text: '最近30天', value: () => [dayjs().subtract(29, 'day').startOf('day'), dayjs().endOf('day')] }
]

// 初始化数据
onMounted(() => {
  getParkingRecordList()
})

// 获取停车记录列表
const getParkingRecordList = async () => {
  try {
    const params = {
      page: pagination.value.currentPage,
      pageSize: pagination.value.pageSize,
      licensePlate: searchForm.value.licensePlate,
      status: searchForm.value.status
    }
    
    // 添加时间范围参数
    if (searchForm.value.dateRange && searchForm.value.dateRange.length === 2) {
      params.startTime = searchForm.value.dateRange[0]
      params.endTime = searchForm.value.dateRange[1]
    }
    
    let response;
    const user = JSON.parse(localStorage.getItem('userInfo') || '{}');
    if (user.role === 'ADMIN') {
      response = await recordApi.getParkingRecordList(params);
    } else {
      response = await recordApi.getMyParkingRecords(params);
    }
    parkingRecordList.value = response.data.list
    pagination.value.total = response.data.total
  } catch (error) {
    console.error('获取停车记录失败:', error)
  }
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

// 格式化时长
const formatDuration = (seconds) => {
  if (!seconds || seconds <= 0) return '0分钟'
  
  const dur = dayjs.duration(seconds, 'second')
  const hours = Math.floor(dur.asHours())
  const minutes = dur.minutes()
  
  if (hours > 0) {
    return `${hours}小时${minutes}分钟`
  } else {
    return `${minutes}分钟`
  }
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

// 获取支付状态文本
const getPaymentStatusText = (status) => {
  const statusMap = {
    'UNPAID': '未支付',
    'PAID': '已支付',
    'REFUNDED': '已退款',
    'FAILED': '支付失败'
  }
  return statusMap[status] || '未知'
}

// 获取支付状态类型
const getPaymentStatusType = (status) => {
  const typeMap = {
    'UNPAID': 'danger',
    'PAID': 'success',
    'REFUNDED': 'warning',
    'FAILED': 'info'
  }
  return typeMap[status] || 'default'
}

// 搜索
const handleSearch = () => {
  pagination.value.currentPage = 1
  getParkingRecordList()
}

// 刷新
const handleRefresh = () => {
  getParkingRecordList()
}

// 重置搜索
const handleReset = () => {
  searchForm.value = {
    licensePlate: '',
    status: '',
    dateRange: []
  }
  pagination.value.currentPage = 1
  getParkingRecordList()
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.value.pageSize = size
  getParkingRecordList()
}

// 当前页变化
const handleCurrentChange = (current) => {
  pagination.value.currentPage = current
  getParkingRecordList()
}

// 选择变化
const handleSelectionChange = (val) => {
  selection.value = val
}

// 查看记录详情
const handleViewRecord = (row) => {
  selectedRecord.value = { ...row }
  detailDialogVisible.value = true
}

// 结束停车
const handleEndParking = async (row) => {
  try {
    await recordApi.endParking(row.id)
    getParkingRecordList()
  } catch (error) {
    console.error('结束停车失败:', error)
  }
}

// 支付
const handlePay = (row) => {
  // 跳转到支付页面
  router.push({ 
    name: 'PaymentCreate',
    params: { recordId: row.id }
  })
}

// 删除记录
const handleDeleteRecord = async (row) => {
  try {
    await recordApi.deleteParkingRecord(row.id)
    getParkingRecordList()
  } catch (error) {
    console.error('删除记录失败:', error)
  }
}

// 导出记录
const handleExport = () => {
  // 这里可以实现导出功能，暂时使用模拟数据
  ElMessage.success('导出功能开发中')
}
</script>

<style scoped>
.parking-record-list-container {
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

.header-buttons {
  display: flex;
  gap: 10px;
}

.search-filter {
  margin-bottom: 20px;
}

.search-input {
  width: 100%;
}

.filter-select {
  width: 100%;
}

.filter-buttons {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 操作按钮样式 */
.btn-view {
  margin-right: 5px;
}

.btn-end {
  margin-right: 5px;
}

.btn-pay {
  margin-right: 5px;
}

.btn-delete {
  margin-right: 5px;
}

/* 费用文本样式 */
.fee-text {
  color: #f56c6c;
  font-weight: 500;
}

/* 详情对话框样式 */
.detail-content {
  padding: 20px 0;
}

.detail-item {
  margin-bottom: 20px;
}

.detail-label {
  font-weight: 500;
  color: #333;
  margin-bottom: 5px;
}

.detail-value {
  color: #666;
  line-height: 1.5;
}

.detail-value.fee {
  color: #f56c6c;
  font-size: 16px;
  font-weight: 500;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-buttons {
    margin-top: 10px;
  }
  
  .search-filter .el-col {
    width: 100% !important;
    margin-bottom: 20px;
  }
  
  .filter-buttons {
    margin-top: 10px;
  }
}
</style>
