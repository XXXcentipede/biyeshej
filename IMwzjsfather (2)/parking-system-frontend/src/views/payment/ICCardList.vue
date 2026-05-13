<template>
  <div class="ic-card-list-container">
    <div class="page-header">
      <h2>IC卡管理</h2>
      <div class="header-buttons">
        <el-button @click="handleRefresh">
          <el-icon><RefreshRight /></el-icon>
          刷新
        </el-button>
        <el-button type="primary" @click="handleGenerateICCard">
          <el-icon><Plus /></el-icon>
          生成IC卡
        </el-button>
      </div>
    </div>
    
    <div class="card-container">
      <div class="search-filter">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input 
              v-model="searchForm.cardNo" 
              placeholder="请输入卡编号" 
              class="search-input"
              :prefix-icon="Search"
              clearable
            />
          </el-col>
          <el-col :span="6">
            <el-input 
              v-model="searchForm.userId" 
              placeholder="请输入用户ID" 
              class="search-input"
              :prefix-icon="User"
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
              <el-option label="正常" value="1" />
              <el-option label="冻结" value="2" />
              <el-option label="注销" value="3" />
            </el-select>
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
        :data="icCardList" 
        stripe 
        border 
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="cardNo" label="卡编号" width="200" show-overflow-tooltip />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="balance" label="余额(元)" width="120">
          <template #default="scope">
            <span class="balance-text">{{ scope.row.balance }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.updateTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small" 
              @click="handleViewICCard(scope.row)"
              :icon="View"
              circle
              class="btn-view"
            />
            <el-button 
              type="success" 
              size="small" 
              @click="handleRechargeICCard(scope.row)"
              :icon="Money"
              circle
              class="btn-recharge"
            />
            <el-button 
              v-if="scope.row.status === 1"
              type="warning" 
              size="small" 
              @click="handleFreezeICCard(scope.row)"
              :icon="Lock"
              circle
              class="btn-freeze"
            />
            <el-button 
              v-else-if="scope.row.status === 2"
              type="info" 
              size="small" 
              @click="handleUnfreezeICCard(scope.row)"
              :icon="Unlock"
              circle
              class="btn-unfreeze"
            />
            <el-button 
              v-if="scope.row.status !== 3"
              type="danger" 
              size="small" 
              @click="handleCancelICCard(scope.row)"
              :icon="Delete"
              circle
              class="btn-cancel"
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
    
    <!-- 生成IC卡对话框 -->
    <el-dialog
      v-model="generateDialogVisible"
      title="生成IC卡"
      width="400px"
    >
      <el-form
        :model="generateForm"
        :rules="generateRules"
        ref="generateFormRef"
        label-position="top"
      >
        <el-form-item label="用户ID" prop="userId">
          <el-input 
            v-model="generateForm.userId" 
            placeholder="请输入用户ID" 
            type="number"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="generateDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitGenerate">生成</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 充值IC卡对话框 -->
    <el-dialog
      v-model="rechargeDialogVisible"
      title="充值IC卡"
      width="400px"
    >
      <el-form
        :model="rechargeForm"
        :rules="rechargeRules"
        ref="rechargeFormRef"
        label-position="top"
      >
        <el-form-item label="卡编号" prop="cardNo">
          <el-input 
            v-model="rechargeForm.cardNo" 
            placeholder="请输入卡编号"
            disabled
          />
        </el-form-item>
        <el-form-item label="当前余额" prop="balance">
          <el-input 
            v-model="rechargeForm.balance" 
            placeholder="当前余额"
            disabled
          />
        </el-form-item>
        <el-form-item label="充值金额" prop="amount">
          <el-input 
            v-model="rechargeForm.amount" 
            placeholder="请输入充值金额" 
            type="number"
            min="0.01"
            step="0.01"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="rechargeDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitRecharge">充值</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- IC卡详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="'IC卡详情 - ' + (selectedICCard.cardNo || '')"
      width="600px"
    >
      <div class="detail-content" v-if="selectedICCard.id">
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">卡编号</div>
              <div class="detail-value">{{ selectedICCard.cardNo }}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">用户ID</div>
              <div class="detail-value">{{ selectedICCard.userId }}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">余额</div>
              <div class="detail-value balance">{{ selectedICCard.balance }} 元</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">状态</div>
              <div class="detail-value">
                <el-tag :type="getStatusType(selectedICCard.status)">
                  {{ getStatusText(selectedICCard.status) }}
                </el-tag>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">创建时间</div>
              <div class="detail-value">{{ formatDate(selectedICCard.createTime) }}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-item">
              <div class="detail-label">更新时间</div>
              <div class="detail-value">{{ formatDate(selectedICCard.updateTime) }}</div>
            </div>
          </el-col>
          <el-col :span="24">
            <div class="detail-item">
              <div class="detail-label">备注</div>
              <div class="detail-value">{{ selectedICCard.remark || '无' }}</div>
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
  RefreshRight, Search, User, Plus, View, Money, Lock, Unlock, Delete 
} from '@element-plus/icons-vue'
import { paymentApi } from '../../api/payment'
import dayjs from 'dayjs'

const router = useRouter()

// IC卡列表数据
const icCardList = ref([])
// 搜索表单
const searchForm = ref({
  cardNo: '',
  userId: '',
  status: ''
})
// 分页信息
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})
// 选中的记录
const selection = ref([])
const selectedICCard = ref({})
// 对话框状态
const generateDialogVisible = ref(false)
const rechargeDialogVisible = ref(false)
const detailDialogVisible = ref(false)
// 表单数据
const generateForm = ref({ userId: '' })
const rechargeForm = ref({ cardNo: '', balance: 0, amount: '' })
// 表单验证规则
const generateRules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }]
}
const rechargeRules = {
  amount: [{ required: true, message: '请输入充值金额', trigger: 'blur' }, { type: 'number', min: 0.01, message: '充值金额必须大于0', trigger: 'blur' }]
}
// 表单引用
const generateFormRef = ref()
const rechargeFormRef = ref()

// 初始化数据
onMounted(() => {
  getICCardList()
})

// 获取IC卡列表
const getICCardList = async () => {
  try {
    const response = await paymentApi.getAllICCards()
    icCardList.value = response.data
    pagination.value.total = response.data.length
  } catch (error) {
    console.error('获取IC卡列表失败:', error)
  }
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    1: '正常',
    2: '冻结',
    3: '注销'
  }
  return statusMap[status] || '未知'
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    1: 'success',
    2: 'warning',
    3: 'danger'
  }
  return typeMap[status] || 'default'
}

// 搜索
const handleSearch = () => {
  pagination.value.currentPage = 1
  getICCardList()
}

// 刷新
const handleRefresh = () => {
  getICCardList()
}

// 重置搜索
const handleReset = () => {
  searchForm.value = {
    cardNo: '',
    userId: '',
    status: ''
  }
  pagination.value.currentPage = 1
  getICCardList()
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.value.pageSize = size
  getICCardList()
}

// 当前页变化
const handleCurrentChange = (current) => {
  pagination.value.currentPage = current
  getICCardList()
}

// 选择变化
const handleSelectionChange = (val) => {
  selection.value = val
}

// 生成IC卡
const handleGenerateICCard = () => {
  generateForm.value = { userId: '' }
  generateDialogVisible.value = true
}

// 提交生成IC卡
const handleSubmitGenerate = async () => {
  await generateFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await paymentApi.generateICCard(generateForm.value.userId)
        generateDialogVisible.value = false
        getICCardList()
      } catch (error) {
        console.error('生成IC卡失败:', error)
      }
    }
  })
}

// 查看IC卡详情
const handleViewICCard = (row) => {
  selectedICCard.value = { ...row }
  detailDialogVisible.value = true
}

// 充值IC卡
const handleRechargeICCard = (row) => {
  rechargeForm.value = {
    cardNo: row.cardNo,
    balance: row.balance,
    amount: ''
  }
  rechargeDialogVisible.value = true
}

// 提交充值
const handleSubmitRecharge = async () => {
  await rechargeFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await paymentApi.rechargeICCard(rechargeForm.value.cardNo, rechargeForm.value.amount)
        rechargeDialogVisible.value = false
        getICCardList()
      } catch (error) {
        console.error('充值IC卡失败:', error)
      }
    }
  })
}

// 冻结IC卡
const handleFreezeICCard = async (row) => {
  try {
    await paymentApi.freezeICCard(row.cardNo)
    getICCardList()
  } catch (error) {
    console.error('冻结IC卡失败:', error)
  }
}

// 解冻IC卡
const handleUnfreezeICCard = async (row) => {
  try {
    await paymentApi.unfreezeICCard(row.cardNo)
    getICCardList()
  } catch (error) {
    console.error('解冻IC卡失败:', error)
  }
}

// 注销IC卡
const handleCancelICCard = async (row) => {
  try {
    await paymentApi.cancelICCard(row.cardNo)
    getICCardList()
  } catch (error) {
    console.error('注销IC卡失败:', error)
  }
}
</script>

<style scoped>
.ic-card-list-container {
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

.btn-recharge {
  margin-right: 5px;
}

.btn-freeze {
  margin-right: 5px;
}

.btn-unfreeze {
  margin-right: 5px;
}

.btn-cancel {
  margin-right: 5px;
}

/* 金额文本样式 */
.balance-text {
  color: #67c23a;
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

.detail-value.balance {
  color: #67c23a;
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