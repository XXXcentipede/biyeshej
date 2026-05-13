import request from '../utils/request'

// 停车记录API服务
export const recordApi = {
  // 获取停车记录列表
  getParkingRecordList(params) {
    return request.get('/parking-record/list', params)
  },
  
  // 获取停车记录详情
  getParkingRecordDetail(id) {
    return request.get(`/parking-record/${id}`)
  },
  
  // 创建停车记录
  createParkingRecord(data) {
    return request.post('/parking-record/create', data)
  },
  
  // 更新停车记录
  updateParkingRecord(id, data) {
    return request.put(`/parking-record/${id}`, data)
  },
  
  // 删除停车记录
  deleteParkingRecord(id) {
    return request.delete(`/parking-record/${id}`)
  },
  
  // 查询当前用户的停车记录
  getMyParkingRecords(params) {
    return request.get('/parking-record/my-records', params)
  },
  
  // 结束停车
  endParking(id) {
    return request.put(`/parking-record/${id}/end`)
  },
  
  // 计算停车费用
  calculateParkingFee(params) {
    return request.get('/parking-record/calculate-fee', params)
  }
}
