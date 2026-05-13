<template>
  <div class="user-list-container">
    <div class="page-header">
      <h2>用户管理</h2>
      <el-button type="primary" @click="handleAddUser">
        <el-icon><Plus /></el-icon>
        新增用户
      </el-button>
    </div>
    
    <div class="card-container">
      <div class="search-filter">
        <el-input 
          v-model="searchForm.username" 
          placeholder="请输入用户名" 
          class="search-input"
          :prefix-icon="Search"
          clearable
        >
          <template #append>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">
              <el-icon><RefreshRight /></el-icon>
              重置
            </el-button>
          </template>
        </el-input>
      </div>
      
      <el-table 
        :data="userList" 
        stripe 
        border 
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="用户ID" width="100" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="phone" label="手机号" width="150" />
        <el-table-column prop="email" label="邮箱" width="200" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.role === 'ADMIN' ? 'danger' : 'success'">
              {{ scope.row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-switch 
              v-model="scope.row.status" 
              :active-value="1"
              :inactive-value="0"
              active-text="启用" 
              inactive-text="禁用"
              @change="handleStatusChange(scope.row)"
            />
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
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small" 
              @click="handleEditUser(scope.row)"
              :icon="Edit"
              circle
              class="btn-edit"
            />
            <el-button 
              type="danger" 
              size="small" 
              @click="handleDeleteUser(scope.row)"
              :icon="Delete"
              circle
              class="btn-delete"
            />
            <el-button 
              type="info" 
              size="small" 
              @click="handleViewUser(scope.row)"
              :icon="View"
              circle
              class="btn-view"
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
    
    <!-- 添加/编辑用户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form
        :model="formData"
        :rules="formRules"
        ref="formRef"
        label-position="top"
        class="dialog-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号" clearable />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!formData.id">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码" clearable />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="formData.role" placeholder="请选择角色">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Plus, Search, RefreshRight, Edit, Delete, View,
  User, Lock, Phone, Message 
} from '@element-plus/icons-vue'
import { userApi } from '../../api/user'
import dayjs from 'dayjs'

const router = useRouter()

// 用户列表数据
const userList = ref([])
// 搜索表单
const searchForm = ref({
  username: ''
})
// 分页信息
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})
// 选中的用户
const selection = ref([])
// 对话框状态
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
// 表单数据
const formData = ref({
  id: null,
  username: '',
  password: '',
  phone: '',
  email: '',
  role: 'USER'
})
// 表单引用
const formRef = ref()

// 表单验证规则
const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur', validator: (rule, value, callback) => {
        // 只在新增用户时验证密码
        if (!formData.value.id && (!value || value.length < 8)) {
          callback(new Error('密码长度不能少于8个字符'))
        } else {
          callback()
        }
      }}
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

// 获取用户列表
const getUserList = async () => {
  try {
    const params = {
      page: pagination.value.currentPage,
      size: pagination.value.pageSize,
      username: searchForm.value.username
    }
    const response = await userApi.getUserList(params)
    userList.value = response.data.list
    pagination.value.total = response.data.total
  } catch (error) {
    console.error('获取用户列表失败:', error)
  }
}

// 初始化数据
onMounted(() => {
  getUserList()
})

// 搜索
const handleSearch = () => {
  pagination.value.currentPage = 1
  getUserList()
}

// 重置搜索
const handleReset = () => {
  searchForm.value = {
    username: ''
  }
  pagination.value.currentPage = 1
  getUserList()
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.value.pageSize = size
  getUserList()
}

// 当前页变化
const handleCurrentChange = (current) => {
  pagination.value.currentPage = current
  getUserList()
}

// 选择变化
const handleSelectionChange = (val) => {
  selection.value = val
}

// 状态变化
const handleStatusChange = async (row) => {
  try {
    await userApi.changeUserStatus(row.id, row.status)
  } catch (error) {
    console.error('更新状态失败:', error)
  }
}

// 添加用户
const handleAddUser = () => {
  dialogTitle.value = '新增用户'
  formData.value = {
    id: null,
    username: '',
    password: '',
    phone: '',
    email: '',
    role: 'USER'
  }
  dialogVisible.value = true
}

// 编辑用户
const handleEditUser = (row) => {
  dialogTitle.value = '编辑用户'
  formData.value = { ...row }
  dialogVisible.value = true
}

// 删除用户
const handleDeleteUser = async (row) => {
  try {
    await userApi.deleteUser(row.id)
    getUserList()
  } catch (error) {
    console.error('删除用户失败:', error)
  }
}

// 查看用户
const handleViewUser = (row) => {
  // 可以跳转到用户详情页，这里暂时使用编辑对话框
  dialogTitle.value = '查看用户'
  formData.value = { ...row }
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (formData.value.id) {
          // 编辑用户
          await userApi.updateUser(formData.value.id, formData.value)
        } else {
          // 新增用户
          await userApi.register(formData.value)
        }
        dialogVisible.value = false
        getUserList()
      } catch (error) {
        console.error('操作失败:', error)
      }
    }
  })
}
</script>

<style scoped>
.user-list-container {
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

.search-filter {
  margin-bottom: 20px;
}

.search-input {
  width: 400px;
}

.search-filter .el-button {
  margin-left: 10px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 操作按钮样式 */
.btn-edit {
  margin-right: 5px;
}

.btn-delete {
  margin-right: 5px;
}

.dialog-form .el-form-item {
  margin-bottom: 20px;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .search-input {
    width: 100%;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .page-header .el-button {
    margin-top: 10px;
  }
}
</style>
