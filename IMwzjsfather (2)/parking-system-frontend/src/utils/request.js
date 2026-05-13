/**
 * HTTP请求工具类
 * 作用：这是分布式停车管理系统前端的HTTP请求工具，封装了Axios库，用于处理所有与后端API的通信，包括请求发送、响应处理、错误统一处理等。
 * 核心技术：基于Axios库，结合Element Plus的Loading和Message组件，实现请求拦截、响应拦截、加载动画、错误处理等功能。
 * 结构设计：创建了一个配置好的Axios实例，设置了基础URL、超时时间和默认请求头。实现了请求拦截器，用于添加认证token和显示加载动画；实现了响应拦截器，用于统一处理响应结果、关闭加载动画和处理错误。最后导出了常用的HTTP请求方法（get、post、put、delete、patch）。
 * 系统作用：作为前端和后端通信的桥梁，该工具类简化了API调用的复杂度，统一了请求和响应的处理逻辑，提高了代码的可维护性和复用性。它还实现了认证token的自动添加、请求状态的可视化反馈和错误的统一处理，提升了用户体验和系统的健壮性。所有前端API调用都是通过这个工具类进行的。
 */
import axios from 'axios'
import { ElMessage, ElLoading } from 'element-plus'

// 创建axios实例
const service = axios.create({
  baseURL: '/api', // api的base_url
  timeout: 15000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

let loadingInstance = null

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 显示加载动画
    loadingInstance = ElLoading.service({
      lock: true,
      text: '加载中...',
      background: 'rgba(0, 0, 0, 0.7)'
    })
    
    // 从localStorage获取token
    const token = localStorage.getItem('token')
    if (token) {
      // 设置token到请求头
      config.headers['Authorization'] = `Bearer ${token}`
    }
    
    return config
  },
  error => {
    // 请求错误处理
    console.log('请求错误:', error)
    if (loadingInstance) {
      loadingInstance.close()
    }
    ElMessage.error('请求失败，请稍后重试')
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    // 关闭加载动画
    if (loadingInstance) {
      loadingInstance.close()
    }
    
    const res = response.data
    
    // 统一处理响应
    if (res.code === 200) {
      // 请求成功
      return res
    } else {
      // 请求失败，显示错误信息
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    // 关闭加载动画
    if (loadingInstance) {
      loadingInstance.close()
    }
    
    // 统一处理错误
    let errorMessage = '请求失败，请稍后重试'
    
    if (error.response) {
      // 服务器返回错误状态码
      const status = error.response.status
      switch (status) {
        case 400:
          errorMessage = '请求参数错误'
          break
        case 401:
          errorMessage = '未授权，请重新登录'
          // 清除token并跳转到登录页
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          window.location.href = '/login'
          break
        case 403:
          errorMessage = '拒绝访问'
          break

        case 500:
          errorMessage = '服务器内部错误'
          break
        default:
          errorMessage = `请求错误，状态码: ${status}`
      }
      
      // 显示错误信息（404不显示）
      if (status !== 404) {
        ElMessage.error(errorMessage)
      }
    } else if (error.request) {
      // 请求已发送但没有收到响应
      ElMessage.error('网络错误，请检查网络连接')
    } else {
      // 请求配置错误
      ElMessage.error(error.message || '请求失败')
    }
    
    return Promise.reject(error)
  }
)

// 导出常用请求方法
export default {
  get(url, params = {}) {
    return service.get(url, { params })
  },
  
  post(url, data = {}) {
    return service.post(url, data)
  },
  
  put(url, data = {}) {
    return service.put(url, data)
  },
  
  delete(url, params = {}) {
    return service.delete(url, { params })
  },
  
  patch(url, data = {}) {
    return service.patch(url, data)
  }
}
