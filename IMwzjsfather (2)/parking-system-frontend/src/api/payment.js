import request from '../utils/request'

// 支付API服务
export const paymentApi = {
  // 创建支付订单
  createPaymentOrder(data) {
    return request.post('/payments/create-order', data)
  },
  
  // 获取支付订单详情
  getPaymentOrderDetail(id) {
    return request.get(`/payments/order/${id}`)
  },
  
  // 获取支付记录列表
  getPaymentRecordList(params) {
    return request.get('/payments/record/list', params)
  },
  
  // 获取支付统计数据
  getPaymentStatistics(params) {
    return request.get('/payments/statistics', params)
  },
  
  // 取消支付订单
  cancelPaymentOrder(id) {
    return request.put(`/payments/order/${id}/cancel`)
  },

  // ==================== IC卡相关API ====================
  
  // 生成IC卡
  generateICCard(userId) {
    return request.post('/payments/ic-card/generate', { userId })
  },
  
  // 根据ID查询IC卡
  getICCardById(id) {
    return request.get(`/payments/ic-card/${id}`)
  },
  
  // 根据卡编号查询IC卡
  getICCardByCardNo(cardNo) {
    return request.get(`/payments/ic-card/card-no/${cardNo}`)
  },
  
  // 根据用户ID查询IC卡列表
  getICCardsByUserId(userId) {
    return request.get(`/payments/ic-card/user/${userId}`)
  },
  
  // 获取所有IC卡列表
  getAllICCards() {
    return request.get('/payments/ic-card/list')
  },
  
  // 充值IC卡
  rechargeICCard(cardNo, amount) {
    return request.post('/payments/ic-card/recharge', { cardNo, amount })
  },
  
  // IC卡消费
  consumeICCard(cardNo, amount) {
    return request.post('/payments/ic-card/consume', { cardNo, amount })
  },
  
  // 冻结IC卡
  freezeICCard(cardNo) {
    return request.put(`/payments/ic-card/${cardNo}/freeze`)
  },
  
  // 解冻IC卡
  unfreezeICCard(cardNo) {
    return request.put(`/payments/ic-card/${cardNo}/unfreeze`)
  },
  
  // 注销IC卡
  cancelICCard(cardNo) {
    return request.put(`/payments/ic-card/${cardNo}/cancel`)
  }
}
