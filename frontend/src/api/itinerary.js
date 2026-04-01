import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    // 从localStorage获取token
    const token = localStorage.getItem('token')
    // 如果token存在，添加到请求头
    if (token) {
      config.headers.Authorization = token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    const message = error.response?.data?.error || error.message || '请求失败'
    return Promise.reject(new Error(message))
  }
)

export const itineraryApi = {
  // 获取所有行程记录
  getAllItineraries() {
    return api.get('/v1/itineraries')
  },

  // 分页获取行程记录
  getItinerariesByPage(page, size) {
    return api.get('/v1/itineraries/page', {
      params: { page, size }
    })
  },
  
  // 根据ID获取行程记录
  getItineraryById(id) {
    return api.get(`/v1/itineraries/${id}`)
  },

  // 根据Code获取行程记录
  getItineraryByCode(code) {
    return api.get(`/v1/itineraries/s/${code}`)
  },
  
  // 创建行程记录
  createItinerary(itineraryData) {
    return api.post('/v1/itineraries', itineraryData)
  },
  
  // 更新行程记录
  updateItinerary(id, itineraryData) {
    return api.put(`/v1/itineraries/${id}`, itineraryData)
  },
  
  // 删除行程记录
  deleteItinerary(id) {
    return api.delete(`/v1/itineraries/${id}`)
  },
  
  // 上传凭证图片
  uploadVouchers() {
    return `/api/v1/itineraries/vouchers/upload`
  },

  // 获取凭证图片
  getVouchers(voucher) {
    return api.get(`/v1/itineraries/vouchers?voucher=${voucher}`)
  }
}

