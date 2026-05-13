<template>
  <el-container class="layout-container">
    <!-- 左侧菜单 -->
    <el-aside width="200px" class="aside-container">
      <div class="logo">
        <h1>智慧停车系统</h1>
      </div>
      <el-menu 
        :default-active="activeMenu" 
        class="el-menu-vertical-demo" 
        @select="handleMenuSelect"
        background-color="#001529"
        text-color="#fff"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <template #title>
            <el-icon><House /></el-icon>
            <span>仪表盘</span>
          </template>
        </el-menu-item>
        
        <!-- 用户管理 -->
        <el-sub-menu index="user" v-if="isAdmin">
          <template #title>
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </template>
          <el-menu-item index="/users">用户列表</el-menu-item>
        </el-sub-menu>
        
        <!-- 停车场管理 -->
        <el-sub-menu index="parking">
          <template #title>
            <el-icon><Location /></el-icon>
            <span>停车场管理</span>
          </template>
          <el-menu-item index="/parking-spaces" v-if="isAdmin">车位列表</el-menu-item>
          <el-menu-item index="/parking-reserve">车位预约</el-menu-item>
        </el-sub-menu>
        
        <!-- 停车记录 -->
        <el-menu-item index="/parking-records">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>停车记录</span>
          </template>
        </el-menu-item>
        
        <!-- 支付管理 -->
        <el-sub-menu index="payment">
          <template #title>
            <el-icon><Money /></el-icon>
            <span>支付管理</span>
          </template>
          <el-menu-item index="/payments" v-if="isAdmin">支付记录</el-menu-item>
          <el-menu-item index="/payment/create">创建支付</el-menu-item>
          <el-menu-item index="/ic-cards" v-if="isAdmin">IC卡管理</el-menu-item>
        </el-sub-menu>
        
        <!-- 统计分析 -->
        <el-menu-item index="/statistics" v-if="isAdmin">
          <template #title>
            <el-icon><DataAnalysis /></el-icon>
            <span>统计分析</span>
          </template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header-container">
        <div class="header-left">
          <el-button type="text" @click="toggleCollapse" class="menu-toggle">
            <el-icon>
              <Expand v-if="isCollapse" />
              <Fold v-else />
            </el-icon>
          </el-button>
        </div>
        <div class="header-right">
          <div class="role-switch">
            <el-switch
              v-model="isAdminRole"
              active-text="管理员"
              inactive-text="普通用户"
              @change="handleRoleSwitch"
              style="margin-right: 20px;"
            />
          </div>
          <el-dropdown>
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ isAdmin ? '管理员：' : '用户：' }}{{ userInfo.username || '未知用户' }}
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 主内容区域 -->
      <el-main class="main-container">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { 
  House, User, Location, Document, Money, DataAnalysis, 
  Expand, Fold, ArrowDown, SwitchButton 
} from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

// 菜单相关状态
const isCollapse = ref(false)
const activeMenu = computed(() => {
  return route.path
})

// 用户信息
const userInfo = ref({
  username: '',
  role: ''
})

const isAdminRole = ref(false)

const isAdmin = computed(() => isAdminRole.value)

// 角色切换处理
const handleRoleSwitch = (val) => {
  if (val) {
    // 切换到管理员，需要密码
    ElMessageBox.prompt('请输入管理员密码', '权限验证', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputType: 'password',
      inputPattern: /^admin$/,
      inputErrorMessage: '密码错误'
    }).then(({ value }) => {
      isAdminRole.value = true
      userInfo.value.role = 'ADMIN'
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
      ElMessage.success('已切换至管理员视角')
    }).catch(() => {
      // 取消或密码错误，恢复原状
      isAdminRole.value = false
    })
  } else {
    // 切换回普通用户，不需要密码
    isAdminRole.value = false
    userInfo.value.role = 'USER'
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    ElMessage.success('已切换至普通用户视角')
  }
}

// 初始化用户信息
onMounted(() => {
  const userStr = localStorage.getItem('userInfo')
  if (userStr) {
    try {
      const user = JSON.parse(userStr)
      console.log('从localStorage读取的用户信息:', user)
      if (user) {
        userInfo.value = {
          username: user.username || '未知用户',
          role: user.role || 'USER'
        }
        isAdminRole.value = userInfo.value.role === 'ADMIN'
        console.log('设置后的用户信息:', userInfo.value)
      }
    } catch (e) {
      console.error('解析用户信息失败:', e)
    }
  }
  
  // 如果没有用户信息，设置默认值
  if (!userInfo.value.username || userInfo.value.username === '未知用户') {
    const username = localStorage.getItem('username')
    if (username) {
      userInfo.value.username = username
      userInfo.value.role = 'USER'
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    }
  }
  
  // 如果没有角色，默认USER
  if (!userInfo.value.role) {
    userInfo.value.role = 'USER'
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }
})

// 切换菜单折叠状态
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 菜单选择事件
const handleMenuSelect = (index) => {
  router.push(index)
}

// 退出登录
const handleLogout = () => {
  // 清除本地存储
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  // 跳转到登录页
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
  overflow: hidden;
}

.aside-container {
  background-color: #001529;
  overflow: auto;
  height: 100%;
  box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #001529;
  border-bottom: 1px solid #1890ff;
}

.logo h1 {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.header-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
}

.menu-toggle {
  color: #606266;
}

.menu-toggle:hover {
  color: #409eff;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #606266;
  font-size: 14px;
}

.user-info:hover {
  color: #409eff;
}

.user-info .el-icon {
  margin-right: 5px;
}

.main-container {
  padding: 20px;
  overflow-y: auto;
  background-color: #f5f7fa;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .aside-container {
    width: 60px !important;
  }
  
  .logo h1 {
    font-size: 12px;
  }
  
  .el-menu-vertical-demo:not(.el-menu--collapse) {
    width: 200px;
    min-height: 400px;
  }
}
</style>
