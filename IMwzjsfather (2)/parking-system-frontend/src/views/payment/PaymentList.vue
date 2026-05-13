<template>
  <div class="payment-list-container">
    <div class="page-header">
      <h2>支付记录管理</h2>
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
              v-model="searchForm.orderNo" 
              placeholder="请输入订单号" 
              class="search-input"
              :prefix-icon="Search"
              clearable
            />
          </el-col>
          <el-col :span="6">
            <el-select 
              v-model="searchForm.paymentMethod" 
              placeholder="请选择支付方式"
              clearable
              class="filter-select"
            >
              <el-option label="IC卡支付" value="IC_CARD" />
              <el-option label="现金支付" value="CASH" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-select 
              v-model="searchForm.status" 
              placeholder="请选择支付状态"
              clearable
              class="filter-select"
            >
              <el-option label="未支付" value="UNPAID" />
              <el-option label="已支付" value="PAID" />
              <el-option label="已退款" value="REFUNDED" />
              <el-option label="支付失败" value="FAILED" />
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
        :data="paymentList" 
        stripe 
        border 
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="支付ID" width="100" />
        <el-table-column prop="orderNo" label="订单号" width="200" show-overflow-tooltip />
        <el-table-column prop="recordId" label="停车记录ID" width="120" />
        <el-table-column prop="amount" label="支付金额(元)" width="120">
          <template #default="scope">
            <span class="amount-text">{{ scope.row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="120">
          <template #default="scope">
            <el-tag :type="getPaymentMethodType(scope.row.paymentMethod)">
              {{ getPaymentMethodText(scope.row.paymentMethod) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="支付状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentTime" label="支付时间" width="180">
          <template #default="scope">
            {{ scope.row.paymentTime ? formatDate(scope.row.paymentTime) : '未支付' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small" 
              @click="handleViewPayment(scope.row)"
              :icon="View"
              circle
              class="btn-view"
            />
            <el-button 
              v-if="scope.row.status === 'UNPAID'"
              type="success" 
              size="small" 
              @click="handlePayAgain(scope.row)"
              :icon="Money"
              circle
              class="btn-pay"
            />
            <el-button 
              v-if="scope.row.status === 'PAID'"
              type="warning" 
              size="small" 
              @click="handleRefund(scope.row)"
              :icon="CircleClose"
              circle
              class="btn-refund"
            />
            <el-button 
              type="danger" 
              size="small" 
              @click="handleDeletePayment(scope.row)"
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
      :title="'支付详情 - ' + (selectedPayment.orderNo || '')"
      width="600px"
    >
      <div class="detail-content" v-if="selectedPayment.id">
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">订单号</div>
              <div class="detail-value">{{ selectedPayment.orderNo }}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">停车记录ID</div>
              <div class="detail-value">{{ selectedPayment.recordId }}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">支付金额</div>
              <div class="detail-value amount">{{ selectedPayment.amount }} 元</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">支付方式</div>
              <div class="detail-value">
                <el-tag :type="getPaymentMethodType(selectedPayment.paymentMethod)">
                  {{ getPaymentMethodText(selectedPayment.paymentMethod) }}
                </el-tag>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">支付状态</div>
              <div class="detail-value">
                <el-tag :type="getStatusType(selectedPayment.status)">
                  {{ getStatusText(selectedPayment.status) }}
                </el-tag>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">支付时间</div>
              <div class="detail-value">{{ selectedPayment.paymentTime ? formatDate(selectedPayment.paymentTime) : '未支付' }}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">交易流水号</div>
              <div class="detail-value">{{ selectedPayment.transactionId || '无' }}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">创建时间</div>
              <div class="detail-value">{{ formatDate(selectedPayment.createTime) }}</div>
            </div>
          </el-col>
          <el-col :span="24">
            <div class="detail-item">
              <div class="detail-label">备注</div>
              <div class="detail-value">{{ selectedPayment.remark || '无' }}</div>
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
  RefreshRight, Download, Search, View, Money, CircleClose, Delete 
} from '@element-plus/icons-vue'
import { paymentApi } from '../../api/payment'
import dayjs from 'dayjs'

const router = useRouter()

// 支付记录列表数据
const paymentList = ref([])
// 搜索表单
const searchForm = ref({
  orderNo: '',
  paymentMethod: '',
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
const selectedPayment = ref({})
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
  getPaymentRecordList()
})

// 获取支付记录列表
const getPaymentRecordList = async () => {
  try {
    const params = {
      page: pagination.value.currentPage,
      pageSize: pagination.value.pageSize,
      orderNo: searchForm.value.orderNo,
      paymentMethod: searchForm.value.paymentMethod,
      status: searchForm.value.status
    }
    
    // 添加时间范围参数
    if (searchForm.value.dateRange && searchForm.value.dateRange.length === 2) {
      params.startTime = searchForm.value.dateRange[0]
      params.endTime = searchForm.value.dateRange[1]
    }
    
    const response = await paymentApi.getPaymentRecordList(params)
    paymentList.value = response.data.list
    pagination.value.total = response.data.total
  } catch (error) {
    console.error('获取支付记录失败:', error)
  }
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

// 获取支付方式文本
const getPaymentMethodText = (method) => {
  const methodMap = {
    'IC_CARD': 'IC卡支付',
    'CASH': '现金支付'
  }
  return methodMap[method] || '未知'
}

// 获取支付方式类型
const getPaymentMethodType = (method) => {
  const typeMap = {
    'IC_CARD': 'success',
    'CASH': 'info'
  }
  return typeMap[method] || 'default'
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    'UNPAID': '未支付',
    'PAID': '已支付',
    'REFUNDED': '已退款',
    'FAILED': '支付失败'
  }
  return statusMap[status] || '未知'
}

// 获取状态类型
const getStatusType = (status) => {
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
  getPaymentRecordList()
}

// 刷新
const handleRefresh = () => {
  getPaymentRecordList()
}

// 重置搜索
const handleReset = () => {
  searchForm.value = {
    orderNo: '',
    paymentMethod: '',
    status: '',
    dateRange: []
  }
  pagination.value.currentPage = 1
  getPaymentRecordList()
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.value.pageSize = size
  getPaymentRecordList()
}

// 当前页变化
const handleCurrentChange = (current) => {
  pagination.value.currentPage = current
  getPaymentRecordList()
}

// 选择变化
const handleSelectionChange = (val) => {
  selection.value = val
}

// 查看支付详情
const handleViewPayment = (row) => {
  selectedPayment.value = { ...row }
  detailDialogVisible.value = true
}

// 再次支付
const handlePayAgain = (row) => {
  // 跳转到支付页面
  router.push({ 
    name: 'PaymentCreate',
    params: { recordId: row.recordId }
  })
}

// 退款
const handleRefund = async (row) => {
  try {
    // 调用退款API
    await paymentApi.cancelPaymentOrder(row.id)
    getPaymentRecordList()
  } catch (error) {
    console.error('退款失败:', error)
  }
}

// 删除支付记录
const handleDeletePayment = async (row) => {
  try {
    // 调用删除API，暂时使用模拟数据
    getPaymentRecordList()
  } catch (error) {
    console.error('删除失败:', error)
  }
}

// 导出记录
const handleExport = () => {
  // 这里可以实现导出功能，暂时使用模拟数据
  ElMessage.success('导出功能开发中')
}
</script>

<style scoped>
.payment-list-container {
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

.btn-pay {
  margin-right: 5px;
}

.btn-refund {
  margin-right: 5px;
}

.btn-delete {
  margin-right: 5px;
}

/* 金额文本样式 */
.amount-text {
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

.detail-value.amount {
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
