import axios from 'axios'

// 创建axios实例
const api = axios.create({
  baseURL: '/api', // 基础URL配置
  timeout: 10000 // 请求超时时间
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
    // 统一处理响应数据
    return response.data
  },
  error => {
    // 统一处理错误
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

export default api
