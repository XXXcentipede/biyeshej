<template>
  <div class="parking-reserve-container">
    <div class="page-header">
      <h2>车位预约</h2>
      <el-button @click="handleBack">
        <el-icon><Back /></el-icon>
        返回列表
      </el-button>
    </div>
    
    <div class="card-container">
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="reserve-form">
            <h3>预约信息</h3>
            <el-form
              :model="reserveForm"
              :rules="reserveRules"
              ref="reserveFormRef"
              label-position="top"
              class="form-container"
            >
              <el-form-item label="选择车位" prop="spaceId">
                <el-select 
                  v-model="reserveForm.spaceId" 
                  placeholder="请选择车位"
                  filterable
                  remote
                  :remote-method="handleRemoteSearch"
                  :loading="spaceLoading"
                  clearable
                >
                  <el-option 
                    v-for="space in availableSpaces" 
                    :key="space.id" 
                    :label="`${space.area}区-${space.spaceNumber}（${space.floor}楼）`" 
                    :value="space.id"
                  >
                    <div class="option-content">
                      <div class="option-label">{{ space.area }}区-{{ space.spaceNumber }}</div>
                      <div class="option-desc">{{ space.floor }}楼 | 每小时{{ space.pricePerHour }}元</div>
                    </div>
                  </el-option>
                </el-select>
              </el-form-item>
              
              <el-form-item label="预约开始时间" prop="startTime">
                <el-date-picker
                  v-model="reserveForm.startTime"
                  type="datetime"
                  placeholder="请选择开始时间"
                  format="YYYY-MM-DD HH:mm"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  :disabled-date="disabledStartDate"
                />
              </el-form-item>
              
              <el-form-item label="预约结束时间" prop="endTime">
                <el-date-picker
                  v-model="reserveForm.endTime"
                  type="datetime"
                  placeholder="请选择结束时间"
                  format="YYYY-MM-DD HH:mm"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  :disabled-date="disabledEndDate"
                  :disabled-hours="disabledEndHours"
                  :disabled-minutes="disabledEndMinutes"
                />
              </el-form-item>
              
              <el-form-item label="联系电话" prop="contactPhone">
                <el-input 
                  v-model="reserveForm.contactPhone" 
                  placeholder="请输入联系电话"
                  :prefix-icon="Phone"
                  clearable
                />
              </el-form-item>
              
              <el-form-item label="备注" prop="remark">
                <el-input 
                  v-model="reserveForm.remark" 
                  placeholder="请输入备注信息"
                  type="textarea"
                  :rows="3"
                  clearable
                />
              </el-form-item>
              
              <el-form-item>
                <div class="form-actions">
                  <el-button type="primary" @click="handleSubmit" :loading="submitting">
                    <el-icon><Check /></el-icon>
                    确认预约
                  </el-button>
                  <el-button @click="handleReset">
                    <el-icon><RefreshRight /></el-icon>
                    重置
                  </el-button>
                </div>
              </el-form-item>
            </el-form>
          </div>
        </el-col>
        
        <el-col :span="12">
          <div class="reserve-info">
            <h3>预约须知</h3>
            <el-card class="info-card">
              <div class="info-item">
                <div class="info-label">可用车位数量：</div>
                <div class="info-value">
                  <el-tag type="success">{{ availableSpaceCount }}</el-tag>
                </div>
              </div>
              <div class="info-item">
                <div class="info-label">当前时间：</div>
                <div class="info-value">{{ currentTime }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">预计费用：</div>
                <div class="info-value fee">
                  {{ estimatedFee }} 元
                </div>
              </div>
            </el-card>
            
            <div class="rules-card">
              <h4>预约规则</h4>
              <ul>
                <li>• 预约时间范围：当前时间至7天内</li>
                <li>• 单次预约最长不超过24小时</li>
                <li>• 预约成功后请在15分钟内到达停车场</li>
                <li>• 如需取消预约，请提前1小时操作</li>
                <li>• 超过预约时间30分钟未到达，预约自动取消</li>
              </ul>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 预约成功对话框 -->
    <el-dialog
      v-model="successDialogVisible"
      title="预约成功"
      width="400px"
      center
    >
      <div class="success-content">
        <el-icon class="success-icon"><CircleCheck /></el-icon>
        <h3>预约成功！</h3>
        <div class="success-info">
          <p>车位：{{ reservedSpaceInfo }}</p>
          <p>时间：{{ formatTime(reserveForm.startTime) }} 至 {{ formatTime(reserveForm.endTime) }}</p>
          <p>费用：{{ estimatedFee }} 元</p>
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
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { 
  Back, Check, RefreshRight, Phone, CircleCheck, Search 
} from '@element-plus/icons-vue'
import { parkingApi } from '../../api/parking'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()

// 预约表单数据
const reserveForm = ref({
  spaceId: '',
  startTime: '',
  endTime: '',
  contactPhone: '',
  remark: ''
})

// 可用车位列表
const availableSpaces = ref([])
// 车位加载状态
const spaceLoading = ref(false)
// 提交状态
const submitting = ref(false)
// 预约成功对话框
const successDialogVisible = ref(false)
// 表单引用
const reserveFormRef = ref()
// 可用车位数量
const availableSpaceCount = ref(0)
// 当前时间
const currentTime = ref(dayjs().format('YYYY-MM-DD HH:mm:ss'))
// 选中的车位信息
const reservedSpaceInfo = ref('')

// 获取可用车位列表
const fetchAvailableSpaces = async () => {
  spaceLoading.value = true
  try {
    // 假设调用获取空闲车位接口，如果没有则模拟数据
    const res = await parkingApi.getParkingSpaces({ status: 'AVAILABLE', current: 1, size: 100 })
    if (res && res.records) {
      availableSpaces.value = res.records
      availableSpaceCount.value = res.total || res.records.length
    } else {
      // 模拟数据作为后备
      availableSpaces.value = [
        { id: 1, area: 'A', spaceNumber: '001', floor: 1, pricePerHour: 5 },
        { id: 2, area: 'A', spaceNumber: '002', floor: 1, pricePerHour: 5 },
        { id: 3, area: 'B', spaceNumber: '001', floor: 1, pricePerHour: 6 },
        { id: 4, area: 'C', spaceNumber: '001', floor: 2, pricePerHour: 4 }
      ]
      availableSpaceCount.value = availableSpaces.value.length
    }
  } catch (error) {
    console.error('获取车位失败:', error)
    // 模拟数据作为后备
    availableSpaces.value = [
      { id: 1, area: 'A', spaceNumber: '001', floor: 1, pricePerHour: 5 },
      { id: 2, area: 'A', spaceNumber: '002', floor: 1, pricePerHour: 5 },
      { id: 3, area: 'B', spaceNumber: '001', floor: 1, pricePerHour: 6 },
      { id: 4, area: 'C', spaceNumber: '001', floor: 2, pricePerHour: 4 }
    ]
    availableSpaceCount.value = availableSpaces.value.length
  } finally {
    spaceLoading.value = false
  }
}

// 初始化
onMounted(() => {
  fetchAvailableSpaces()
  
  // 如果路由参数中有spaceId，自动填充
  if (route.params.spaceId) {
    reserveForm.value.spaceId = Number(route.params.spaceId) || route.params.spaceId
  }
  // 更新当前时间
  setInterval(() => {
    currentTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss')
  }, 1000)
})

// 表单验证规则
const reserveRules = {
  spaceId: [
    { required: true, message: '请选择车位', trigger: 'change' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' },
    {
      validator: (rule, value, callback) => {
        if (reserveForm.value.startTime && value) {
          if (dayjs(value).isBefore(dayjs(reserveForm.value.startTime))) {
            callback(new Error('结束时间不能早于开始时间'))
          } else if (dayjs(value).diff(dayjs(reserveForm.value.startTime), 'hour') > 24) {
            callback(new Error('单次预约最长不超过24小时'))
          } else {
            callback()
          }
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

// 禁用的开始日期（只能选择当前时间之后的日期）
const disabledStartDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7 // 只能选择今天及以后
}

// 禁用的结束日期
const disabledEndDate = (time) => {
  if (!reserveForm.value.startTime) {
    return time.getTime() < Date.now() - 8.64e7
  }
  return time.getTime() < dayjs(reserveForm.value.startTime).valueOf()
}

// 禁用的结束小时
const disabledEndHours = () => {
  if (!reserveForm.value.startTime) {
    return []
  }
  const startHour = dayjs(reserveForm.value.startTime).hour()
  const hours = []
  for (let i = 0; i < startHour; i++) {
    hours.push(i)
  }
  return hours
}

// 禁用的结束分钟
const disabledEndMinutes = (selectedHour) => {
  if (!reserveForm.value.startTime) {
    return []
  }
  const startHour = dayjs(reserveForm.value.startTime).hour()
  if (selectedHour === startHour) {
    const startMinute = dayjs(reserveForm.value.startTime).minute()
    const minutes = []
    for (let i = 0; i < startMinute; i++) {
      minutes.push(i)
    }
    return minutes
  }
  return []
}

// 远程搜索车位
const handleRemoteSearch = (query) => {
  spaceLoading.value = true
  // 模拟搜索，实际应调用API
  setTimeout(() => {
    spaceLoading.value = false
  }, 500)
}

// 计算预计费用
const estimatedFee = computed(() => {
  if (!reserveForm.value.startTime || !reserveForm.value.endTime || !reserveForm.value.spaceId) {
    return 0
  }
  
  const start = dayjs(reserveForm.value.startTime)
  const end = dayjs(reserveForm.value.endTime)
  const hours = end.diff(start, 'hour', true)
  const space = availableSpaces.value.find(s => s.id === reserveForm.value.spaceId)
  
  if (!space) return 0
  
  return Math.ceil(hours * space.pricePerHour)
})

// 格式化时间
const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

// 监听车位变化，更新车位信息
watch(() => reserveForm.value.spaceId, (newVal) => {
  if (newVal) {
    const space = availableSpaces.value.find(s => s.id === newVal)
    if (space) {
      reservedSpaceInfo.value = `${space.area}区-${space.spaceNumber}（${space.floor}楼）`
    }
  } else {
    reservedSpaceInfo.value = ''
  }
})

// 返回列表
const handleBack = () => {
  router.push('/parking-spaces')
}

// 重置表单
const handleReset = () => {
  reserveForm.value = {
    spaceId: '',
    startTime: '',
    endTime: '',
    contactPhone: '',
    remark: ''
  }
  reserveFormRef.value.resetFields()
}

// 提交预约
const handleSubmit = async () => {
  await reserveFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        // 调用预约API
        await parkingApi.reserveParkingSpace(reserveForm.value)
        successDialogVisible.value = true
      } catch (error) {
        console.error('预约失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>

<style scoped>
.parking-reserve-container {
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

.reserve-form h3,
.reserve-info h3 {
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
  justify-content: flex-start;
}

.option-content {
  display: flex;
  flex-direction: column;
}

.option-label {
  font-weight: 500;
  color: #333;
}

.option-desc {
  font-size: 12px;
  color: #666;
}

.info-card {
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px dashed #eee;
}

.info-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.info-label {
  color: #666;
  font-size: 14px;
}

.info-value {
  font-weight: 500;
  color: #333;
}

.info-value.fee {
  color: #f56c6c;
  font-size: 16px;
}

.rules-card {
  background-color: #f0f9eb;
  border: 1px solid #e1f3d8;
  border-radius: 8px;
  padding: 20px;
}

.rules-card h4 {
  margin: 0 0 15px 0;
  color: #67c23a;
  font-size: 14px;
}

.rules-card ul {
  margin: 0;
  padding-left: 20px;
}

.rules-card li {
  color: #67c23a;
  font-size: 13px;
  line-height: 22px;
}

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
  .el-col {
    width: 100% !important;
  }
  
  .reserve-form,
  .reserve-info {
    margin-bottom: 20px;
  }
}
</style>
