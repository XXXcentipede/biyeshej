<template>
  <div class="register-container">
    <div class="register-box">
      <div class="register-header">
        <h2>停车场管理系统</h2>
        <p>创建您的账号</p>
      </div>
      
      <el-form 
        :model="registerForm" 
        :rules="registerRules" 
        ref="registerFormRef"
        label-position="top"
        class="register-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="registerForm.username" 
            placeholder="请输入用户名"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="registerForm.password" 
            type="password" 
            placeholder="请输入密码"
            :prefix-icon="Lock"
            :show-password="showPassword"
          />
          <div class="password-strength" v-if="registerForm.password">
            <div class="strength-label">密码强度：</div>
            <div class="strength-bar">
              <div 
                class="strength-item" 
                :class="getPasswordStrengthClass('weak')"
              ></div>
              <div 
                class="strength-item" 
                :class="getPasswordStrengthClass('medium')"
              ></div>
              <div 
                class="strength-item" 
                :class="getPasswordStrengthClass('strong')"
              ></div>
            </div>
            <div class="strength-text">{{ getPasswordStrengthText() }}</div>
          </div>
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input 
            v-model="registerForm.confirmPassword" 
            type="password" 
            placeholder="请再次输入密码"
            :prefix-icon="Lock"
            :show-password="showConfirmPassword"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            @click="handleRegister" 
            :loading="loading"
            class="register-btn"
            native-type="submit"
          >
            注册
          </el-button>
        </el-form-item>
        
        <div class="register-footer">
          <span>已有账号？</span>
          <el-button type="text" @click="goToLogin">立即登录</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { userApi } from '../api/user'

const router = useRouter()
const registerFormRef = ref()
const loading = ref(false)
const showPassword = ref(false)
const showConfirmPassword = ref(false)

// 注册表单数据
const registerForm = ref({
  username: '',
  password: '',
  confirmPassword: ''
})

// 密码强度计算
const passwordStrength = computed(() => {
  const password = registerForm.value.password
  if (!password) return 0
  
  let strength = 0
  if (password.length >= 8) strength++
  if (/[A-Z]/.test(password)) strength++
  if (/[a-z]/.test(password)) strength++
  if (/[0-9]/.test(password)) strength++
  if (/[^A-Za-z0-9]/.test(password)) strength++
  
  return strength
})

// 获取密码强度文本
const getPasswordStrengthText = () => {
  const strength = passwordStrength.value
  if (strength <= 2) return '弱'
  if (strength <= 3) return '中'
  return '强'
}

// 获取密码强度样式类
const getPasswordStrengthClass = (level) => {
  const strength = passwordStrength.value
  const strengthMap = {
    weak: 2,
    medium: 3,
    strong: 5
  }
  
  if (strength >= strengthMap[level]) {
    return level
  }
  return ''
}

// 表单验证规则
const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, max: 20, message: '密码长度在 8 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.value.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 切换密码显示/隐藏
const togglePasswordVisibility = () => {
  showPassword.value = !showPassword.value
}

const toggleConfirmPasswordVisibility = () => {
  showConfirmPassword.value = !showConfirmPassword.value
}

// 处理注册
const handleRegister = async () => {
  // 表单验证
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 调用注册API，移除confirmPassword字段
        const { confirmPassword, ...registerData } = registerForm.value
        console.log('注册数据:', registerData) // 添加调试日志
        await userApi.register(registerData)
        
        // 注册成功，跳转到登录页
        router.push('/login')
      } catch (error) {
        console.error('注册失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

// 跳转到登录页面
const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.register-container {
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: center;
  align-items: center;
}

.register-box {
  width: 450px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  padding: 40px;
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
}

.register-header h2 {
  color: #333;
  font-size: 24px;
  margin-bottom: 10px;
  font-weight: 600;
}

.register-header p {
  color: #666;
  font-size: 14px;
}

.register-form {
  margin-top: 20px;
}

.register-form .el-form-item {
  margin-bottom: 20px;
}

.password-strength {
  margin-top: 10px;
  font-size: 12px;
}

.strength-label {
  margin-bottom: 5px;
  color: #666;
}

.strength-bar {
  display: flex;
  gap: 5px;
  margin-bottom: 5px;
}

.strength-item {
  flex: 1;
  height: 6px;
  background-color: #e0e0e0;
  border-radius: 3px;
  transition: background-color 0.3s ease;
}

.strength-item.weak {
  background-color: #ff4d4f;
}

.strength-item.medium {
  background-color: #faad14;
}

.strength-item.strong {
  background-color: #52c41a;
}

.strength-text {
  color: #666;
}

.register-btn {
  width: 100%;
  height: 40px;
  font-size: 16px;
  font-weight: 500;
  margin-top: 10px;
}

.register-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #666;
}

.register-footer .el-button {
  padding: 0;
  color: #409eff;
}

/* 响应式设计 */
@media screen and (max-width: 576px) {
  .register-box {
    width: 90%;
    padding: 30px 20px;
  }
  
  .register-header h2 {
    font-size: 20px;
  }
}
</style>
