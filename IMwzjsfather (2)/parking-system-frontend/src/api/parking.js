import request from '../utils/request'

export const parkingApi = {
  getParkingSpaces(params) {
    return request.get('/parking-space/page', params)
  },

  addParkingSpace(data) {
    return request.post('/parking-space', data)
  },

  updateParkingSpace(data) {
    return request.put('/parking-space', data)
  },

  getParkingSpaceList(params) {
    return request.get('/parking-space/list', params)
  },
  
  getParkingSpaceDetail(id) {
    return request.get(`/parking-space/${id}`)
  },
  
  reserveParkingSpace(data) {
    return request.post('/parking-space/reserve', data)
  },
  
  releaseParkingSpace(id) {
    return request.put(`/parking-space/${id}/release`)
  },
  
  updateParkingSpaceStatus(id, status) {
    return request.patch(`/parking-space/${id}/status`, { status })
  },
  
  getAvailableParkingSpaceCount() {
    return request.get('/parking-space/available-count')
  },
  
  getParkingSpaceStatistics(params) {
    return request.get('/parking-space/statistics', params)
  }
}
