import axios from 'axios'
import { Message } from 'element-ui'

const API_BASE_URL = 'http://localhost:8005/api'

const request = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000
})

request.interceptors.request.use(
  config => {
    return config
  },
  error => {
    console.log(error)
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      Message.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    } else {
      return res.data
    }
  },
  error => {
    console.log('err' + error)
    Message.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default {
  getDashboardData() {
    return request.get('/statistics/dashboard')
  },

  getBatches() {
    return request.get('/batches')
  },

  createBatch(data) {
    return request.post('/batches', data)
  },

  updateBatchStatus(id, status) {
    return request.put(`/batches/${id}/status`, null, { params: { status } })
  },

  updateBatchWeather(id, status) {
    return request.put(`/batches/${id}/weather`, null, { params: { status } })
  },

  getOrders() {
    return request.get('/orders')
  },

  createOrder(data) {
    return request.post('/orders', data)
  },

  updateOrderStatus(id, status) {
    return request.put(`/orders/${id}/status`, null, { params: { status } })
  },

  cancelOrder(id) {
    return request.put(`/orders/${id}/cancel`)
  },

  getPlans() {
    return request.get('/plans')
  },

  createPlan(data) {
    return request.post('/plans', data)
  },

  confirmPlan(id) {
    return request.put(`/plans/${id}/confirm`)
  },

  startPlan(id) {
    return request.put(`/plans/${id}/start`)
  },

  completePlan(id) {
    return request.put(`/plans/${id}/complete`)
  },

  cancelPlan(id) {
    return request.put(`/plans/${id}/cancel`)
  },

  getMaturityChecks() {
    return request.get('/maturity')
  },

  createMaturityCheck(data) {
    return request.post('/maturity', data)
  },

  getShipments() {
    return request.get('/shipments')
  },

  createShipment(orderId, logisticsCompany, trackingNo) {
    return request.post('/shipments', null, {
      params: { orderId, logisticsCompany, trackingNo }
    })
  },

  ship(id) {
    return request.put(`/shipments/${id}/ship`)
  },

  getAbnormals() {
    return request.get('/abnormals')
  },

  handleAbnormal(id, handler, handleResult) {
    return request.put(`/abnormals/${id}/handle`, null, {
      params: { handler, handleResult }
    })
  },

  getCompensations() {
    return request.get('/compensations')
  },

  createCompensation(orderId, amount, reason) {
    return request.post('/compensations', null, {
      params: { orderId, amount, reason }
    })
  },

  processCompensation(id) {
    return request.put(`/compensations/${id}/process`)
  }
}
