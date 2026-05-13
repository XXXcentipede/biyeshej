<template>
  <div class="not-found-container">
    <div class="not-found-content">
      <div class="not-found-icon">
        <el-icon><DocumentDelete /></el-icon>
      </div>
      <h2>404</h2>
      <p>页面不存在</p>
      <p class="not-found-desc">抱歉，您访问的页面不存在或已被删除</p>
      <el-button type="primary" size="large" @click="handleGoHome">
        <el-icon><House /></el-icon>
        返回首页
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { DocumentDelete, House } from '@element-plus/icons-vue'

const router = useRouter()

const handleGoHome = () => {
  router.push('/dashboard')
}
</script>

<style scoped>
.not-found-container {
  width: 100%;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
}

.not-found-content {
  text-align: center;
  padding: 40px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  max-width: 400px;
  width: 100%;
}

.not-found-icon {
  font-size: 80px;
  color: #409eff;
  margin-bottom: 20px;
}

.not-found-content h2 {
  margin: 0 0 10px 0;
  font-size: 48px;
  color: #333;
  font-weight: 600;
}

.not-found-content p {
  margin: 0 0 5px 0;
  color: #666;
  font-size: 16px;
}

.not-found-desc {
  margin-bottom: 30px;
  color: #999;
  font-size: 14px;
}

.not-found-content .el-button {
  margin-top: 20px;
}
</style>
