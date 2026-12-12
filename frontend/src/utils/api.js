import axios from 'axios'
import { useAuthStore } from '../store/authStore'

const api = axios.create({
  baseURL: 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json',
  },
})

// Request interceptor to add auth token
api.interceptors.request.use(
  (config) => {
    const token = useAuthStore.getState().token
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// Response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      useAuthStore.getState().logout()
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export const authAPI = {
  signup: (data) => api.post('/auth/signup', data),
  login: (data) => api.post('/auth/login', data),
}

export const userAPI = {
  getUser: (id) => api.get(`/api/users/${id}`),
  getAllUsers: () => api.get('/api/users/all'),
}

export const walletAPI = {
  createWallet: (data) => api.post('/api/v1/wallets', data),
  getWallet: async (userId) => {
    const response = await api.get(`/api/v1/wallets/${userId}`)
    // Convert Long (cents) to Double (dollars) for display
    if (response.data) {
      response.data.balance = response.data.balance / 100
      response.data.availableBalance = response.data.availableBalance / 100
      // Add onHold calculation
      response.data.onHold = (response.data.balance - response.data.availableBalance)
    }
    return response
  },
  credit: (data) => {
    // Convert dollars to cents
    const requestData = { ...data, amount: Math.round(data.amount * 100) }
    return api.post('/api/v1/wallets/credit', requestData)
  },
  debit: (data) => {
    // Convert dollars to cents
    const requestData = { ...data, amount: Math.round(data.amount * 100) }
    return api.post('/api/v1/wallets/debit', requestData)
  },
  placeHold: (data) => {
    const requestData = { ...data, amount: Math.round(data.amount * 100) }
    return api.post('/api/v1/wallets/hold', requestData)
  },
  captureHold: (data) => api.post('/api/v1/wallets/capture', data),
  releaseHold: (ref) => api.post(`/api/v1/wallets/release/${ref}`),
}

export const transactionAPI = {
  create: (data) => api.post('/api/transactions/create', data),
  getAll: () => api.get('/api/transactions/all'),
}

export const notificationAPI = {
  getAll: (userId) => api.get(`/api/notifications/${userId}`),
}

export default api
