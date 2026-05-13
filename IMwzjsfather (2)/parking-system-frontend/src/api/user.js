/**
 * 用户API服务
 * 作用：这是分布式停车管理系统前端的用户API服务，封装了所有与用户相关的API请求，为前端组件提供统一的用户相关数据访问接口。
 * 核心技术：基于JavaScript模块化设计，使用封装好的request工具函数发送HTTP请求，采用RESTful API设计风格。
 * 结构设计：使用对象字面量的形式定义了一个userApi对象，包含了登录、注册、获取当前用户信息、获取用户列表、获取用户详情、更新用户信息、删除用户、更改用户状态等方法。每个方法都封装了对应的API请求，调用request工具函数发送请求。
 * 系统作用：作为前端和后端用户服务之间的桥梁，该API服务简化了用户相关功能的实现，为前端组件提供了统一的用户数据访问接口。它封装了API请求的细节，包括URL、请求方法、请求参数等，使前端组件能够更专注于业务逻辑和UI展示。所有前端组件中的用户相关操作都是通过调用这个API服务来实现的。
 */
import request from '../utils/request'

// 用户API服务
export const userApi = {
  // 登录
  login(data) {
    return request.post('/users/login', data)
  },
  
  // 注册
  register(data) {
    return request.post('/users/register', data)
  },
  
  // 获取用户列表
  getUserList(params) {
    return request.get('/users/list', params)
  },
  
  // 获取用户详情
  getUserDetail(id) {
    return request.get(`/users/${id}`)
  },
  
  // 更新用户信息
  updateUser(id, data) {
    return request.put(`/users/${id}`, data)
  },
  
  // 删除用户
  deleteUser(id) {
    return request.delete(`/users/${id}`)
  },
  
  // 更改用户状态
  changeUserStatus(id, status) {
    return request.put(`/users/${id}/status`, { status })
  }
}
