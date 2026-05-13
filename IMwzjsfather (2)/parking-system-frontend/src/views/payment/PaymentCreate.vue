<template>
  <div class="payment-create-container">
    <div class="page-header">
      <h2>创建支付</h2>
      <el-button @click="handleBack">
        <el-icon><Back /></el-icon>
        返回列表
      </el-button>
    </div>
    
    <div class="card-container">
      <div class="payment-form">
        <h3>支付信息</h3>
        <el-form
          :model="paymentForm"
          :rules="paymentRules"
          ref="paymentFormRef"
          label-position="top"
          class="form-container"
        >
          <!-- 选择停车记录 -->
          <el-form-item label="选择停车记录" prop="recordId">
            <el-select 
              v-model="paymentForm.recordId" 
              placeholder="请选择停车记录"
              filterable
              remote
              :remote-method="handleRemoteSearch"
              :loading="recordLoading"
              clearable
              @change="handleRecordChange"
            >
              <el-option 
                v-for="record in recordOptions" 
                :key="record.id" 
                :label="`${record.licensePlate} - ${formatDuration(record.duration)}`" 
                :value="record.id"
              >
                <div class="option-content">
                  <div class="option-label">车牌号：{{ record.licensePlate }}</div>
                  <div class="option-desc">
                    <span>车位：{{ record.spaceNumber }}</span>
                    <span>时长：{{ formatDuration(record.duration) }}</span>
                    <span>费用：{{ record.totalFee }}元</span>
                  </div>
                  <div class="option-status">
                    <el-tag :type="getStatusType(record.status)">
                      {{ getStatusText(record.status) }}
                    </el-tag>
                    <el-tag :type="getPaymentStatusType(record.paymentStatus)" style="margin-left: 10px;">
                      {{ getPaymentStatusText(record.paymentStatus) }}
                    </el-tag>
                  </div>
                </div>
              </el-option>
            </el-select>
          </el-form-item>
          
          <!-- 停车详情 -->
          <div v-if="selectedRecord.id" class="record-details">
            <h4>停车详情</h4>
            <el-row :gutter="20">
              <el-col :span="8">
                <div class="detail-item">
                  <div class="detail-label">车牌号</div>
                  <div class="detail-value">{{ selectedRecord.licensePlate }}</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="detail-item">
                  <div class="detail-label">车位号</div>
                  <div class="detail-value">{{ selectedRecord.spaceNumber }}</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="detail-item">
                  <div class="detail-label">入场时间</div>
                  <div class="detail-value">{{ formatDate(selectedRecord.enterTime) }}</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="detail-item">
                  <div class="detail-label">出场时间</div>
                  <div class="detail-value">{{ formatDate(selectedRecord.exitTime) }}</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="detail-item">
                  <div class="detail-label">停车时长</div>
                  <div class="detail-value">{{ formatDuration(selectedRecord.duration) }}</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="detail-item">
                  <div class="detail-label">应支付金额</div>
                  <div class="detail-value amount">{{ selectedRecord.totalFee }} 元</div>
                </div>
              </el-col>
            </el-row>
          </div>
          
          <!-- 支付方式选择 -->
          <el-form-item label="支付方式" prop="paymentMethod">
            <div class="payment-methods">
              <el-radio-group v-model="paymentForm.paymentMethod">
                <el-radio-button label="IC_CARD" class="payment-method-item">
                  <div class="method-content">
                    <el-icon class="method-icon ic-card"><CreditCard /></el-icon>
                    <span>IC卡支付</span>
                  </div>
                </el-radio-button>
              </el-radio-group>
            </div>
          </el-form-item>
          
          <!-- 支付按钮 -->
          <el-form-item>
            <div class="form-actions">
              <el-button type="primary" @click="handleSubmit" :loading="submitting" size="large">
                <el-icon><Money /></el-icon>
                立即支付
              </el-button>
              <el-button @click="handleReset" size="large">
                <el-icon><RefreshRight /></el-icon>
                重置
              </el-button>
            </div>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- IC卡支付确认 -->
      <div v-if="showICCardPayment" class="qr-code-container">
        <h3>IC卡支付</h3>
        <div class="qr-code-box">
          <div class="qr-code">
            <img src="https://picsum.photos/200/200" alt="IC卡" />
          </div>
          <div class="qr-code-desc">
            <p>请使用您的IC卡进行支付</p>
            <p class="amount-text">支付金额：{{ selectedRecord.totalFee }} 元</p>
            <p class="expire-text">IC卡余额将自动扣除相应金额</p>
          </div>
        </div>
        <div class="qr-code-actions">
          <el-button @click="showICCardPayment = false">取消支付</el-button>
          <el-button type="primary" @click="handleICCardPayment">
            <el-icon><Check /></el-icon>
            确认支付
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 支付成功对话框 -->
    <el-dialog
      v-model="successDialogVisible"
      title="支付成功"
      width="400px"
      center
    >
      <div class="success-content">
        <el-icon class="success-icon"><CircleCheck /></el-icon>
        <h3>支付成功！</h3>
        <div class="success-info">
          <p>订单号：{{ paymentResult.orderNo }}</p>
          <p>支付金额：{{ paymentResult.amount }} 元</p>
          <p>支付方式：{{ getPaymentMethodText(paymentResult.paymentMethod) }}</p>
          <p>支付时间：{{ formatDate(paymentResult.paymentTime) }}</p>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="successDialogVisible = false">
            确认
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { 
  Back, Money, RefreshRight, CircleCheck, Search, CreditCard, Check,
  // 使用Element Plus的图标，或者自定义图标
  House, User, Location, Document, Delete, View, Stopwatch
} from '@element-plus/icons-vue'
import { paymentApi } from '../../api/payment'
import { recordApi } from '../../api/record'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()

// 支付表单数据
const paymentForm = ref({
  recordId: '',
  paymentMethod: 'IC_CARD'
})
// 停车记录选项
const recordOptions = ref([])
// 记录加载状态
const recordLoading = ref(false)
// 提交状态
const submitting = ref(false)
// 支付成功对话框
const successDialogVisible = ref(false)
// 显示IC卡支付确认
const showICCardPayment = ref(false)
// 表单引用
const paymentFormRef = ref()
// 选中的记录
const selectedRecord = ref({})
// 支付结果
const paymentResult = ref({})

// 初始化
onMounted(() => {
  // 如果路由参数中有recordId，自动填充
  if (route.params.recordId) {
    paymentForm.value.recordId = route.params.recordId
    handleRecordChange(route.params.recordId)
  }
})

// 表单验证规则
const paymentRules = {
  recordId: [
    { required: true, message: '请选择停车记录', trigger: 'change' }
  ],
  paymentMethod: [
    { required: true, message: '请选择支付方式', trigger: 'change' }
  ]
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

// 格式化时长
const formatDuration = (seconds) => {
  if (!seconds || seconds <= 0) return '0分钟'
  
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  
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

// 获取支付方式文本
const getPaymentMethodText = (method) => {
  const methodMap = {
    'IC_CARD': 'IC卡支付',
    'CASH': '现金支付'
  }
  return methodMap[method] || '未知'
}

// 远程搜索停车记录
const handleRemoteSearch = (query) => {
  recordLoading.value = true
  // 调用API获取停车记录
  setTimeout(() => {
    recordLoading.value = false
    // 模拟数据，实际应调用recordApi.getParkingRecordList
    recordOptions.value = [
      {
        id: 1,
        licensePlate: '京A12345',
        spaceNumber: 'A-001',
        duration: 3600, // 秒
        totalFee: 10,
        status: 'COMPLETED',
        paymentStatus: 'UNPAID'
      },
      {
        id: 2,
        licensePlate: '沪B67890',
        spaceNumber: 'B-002',
        duration: 7200,
        totalFee: 20,
        status: 'COMPLETED',
        paymentStatus: 'UNPAID'
      }
    ].filter(item => !query || item.licensePlate.includes(query))
  }, 500)
}

// 停车记录变化，更新详情
const handleRecordChange = (recordId) => {
  // 调用API获取记录详情
  setTimeout(() => {
    // 模拟数据，实际应调用recordApi.getParkingRecordDetail
    selectedRecord.value = {
      id: recordId,
      licensePlate: recordId === 1 ? '京A12345' : '沪B67890',
      spaceNumber: recordId === 1 ? 'A-001' : 'B-002',
      enterTime: new Date().toISOString(),
      exitTime: new Date(Date.now() + 3600000).toISOString(),
      duration: 3600,
      totalFee: recordId === 1 ? 10 : 20,
      status: 'COMPLETED',
      paymentStatus: 'UNPAID'
    }
  }, 300)
}

// 返回列表
const handleBack = () => {
  router.push('/payments')
}

// 重置表单
const handleReset = () => {
  paymentForm.value = {
    recordId: '',
    paymentMethod: 'IC_CARD'
  }
  selectedRecord.value = {}
  showICCardPayment.value = false
  paymentFormRef.value.resetFields()
}

// 提交支付
const handleSubmit = async () => {
  await paymentFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        // 调用创建支付订单API
        const response = await paymentApi.createPaymentOrder({
          recordId: paymentForm.value.recordId,
          paymentMethod: paymentForm.value.paymentMethod
        })
        
        // 显示IC卡支付确认
        showICCardPayment.value = true
      } catch (error) {
        console.error('创建支付订单失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

// IC卡支付
const handleICCardPayment = async () => {
  try {
    // 模拟IC卡支付成功
    paymentResult.value = {
      orderNo: 'test-order-no',
      amount: selectedRecord.value.totalFee,
      paymentMethod: paymentForm.value.paymentMethod,
      paymentTime: new Date().toISOString()
    }
    showICCardPayment.value = false
    successDialogVisible.value = true
  } catch (error) {
    console.error('IC卡支付失败:', error)
  }
}
</script>

<style scoped>
.payment-create-container {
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

.card-container {
  display: flex;
  gap: 20px;
}

.payment-form {
  flex: 1;
}

.payment-form h3,
.qr-code-container h3 {
  margin: 0 0 20px 0;
  color: #333;
  font-size: 16px;
}

.form-container {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.form-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

/* 停车详情样式 */
.record-details {
  margin: 20px 0;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.record-details h4 {
  margin: 0 0 15px 0;
  color: #333;
  font-size: 14px;
}

.detail-item {
  margin-bottom: 15px;
}

.detail-label {
  font-weight: 500;
  color: #333;
  margin-bottom: 5px;
}

.detail-value {
  color: #666;
}

.detail-value.amount {
  color: #f56c6c;
  font-size: 16px;
  font-weight: 500;
}

/* 支付方式样式 */
.payment-methods {
  display: flex;
  gap: 20px;
}

.payment-method-item {
  flex: 1;
  text-align: center;
}

.method-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
}

.method-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.method-icon.alipay {
  color: #1677FF;
}

.method-icon.wechat {
  color: #52c41a;
}

/* 二维码容器样式 */
.qr-code-container {
  width: 400px;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.qr-code-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.qr-code {
  margin-bottom: 20px;
}

.qr-code img {
  width: 200px;
  height: 200px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
}

.qr-code-desc {
  text-align: center;
  color: #666;
}

.qr-code-desc p {
  margin: 5px 0;
}

.qr-code-desc .amount-text {
  font-size: 18px;
  color: #f56c6c;
  font-weight: 500;
}

.qr-code-desc .expire-text {
  color: #999;
  font-size: 12px;
}

.qr-code-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 支付成功样式 */
.success-content {
  text-align: center;
  padding: 20px 0;
}

.success-icon {
  font-size: 64px;
  color: #67c23a;
  margin-bottom: 20px;
}

.success-content h3 {
  margin: 0 0 20px 0;
  color: #333;
  font-size: 20px;
}

.success-info p {
  margin: 10px 0;
  color: #666;
  font-size: 14px;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .card-container {
    flex-direction: column;
  }
  
  .qr-code-container {
    width: 100%;
  }
  
  .payment-methods {
    flex-direction: column;
  }
}
</style>
