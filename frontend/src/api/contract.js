import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    const message = error.response?.data?.message || error.message || '请求失败'
    return Promise.reject(new Error(message))
  }
)

export const contractApi = {
  getAllTravelContracts() {
    return api.get('/v1/travel-contracts')
  },

  getTravelContractsByPage(page, size) {
    return api.get('/v1/travel-contracts/page', {
      params: { page, size }
    })
  },
  
  getTravelContractById(id) {
    return api.get(`/v1/travel-contracts/${id}`)
  },

  getTravelContractByCode(code) {
    return api.get(`/v1/travel-contracts/s/${code}`)
  },

  verifyContract(verificationData) {
    return api.post('/v1/travel-contracts/verify', verificationData)
  },

  signContract(code, signatureData) {
    return api.post(`/v1/travel-contracts/s/${code}/signature`, signatureData)
  },
  
  createTravelContract(contractData) {
    return api.post('/v1/travel-contracts', contractData)
  },
  
  updateTravelContract(id, contractData) {
    return api.put(`/v1/travel-contracts/${id}`, contractData)
  },
  
  deleteTravelContract(id) {
    return api.delete(`/v1/travel-contracts/${id}`)
  }
}
