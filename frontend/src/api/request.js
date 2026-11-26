import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'

const { state, clearSession } = useUserStore()

const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

service.interceptors.request.use((config) => {
  if (state.token) {
    config.headers.Authorization = `Bearer ${state.token}`
  }
  return config
})

service.interceptors.response.use(
  (response) => {
    const payload = response.data
    if (payload && typeof payload.code !== 'undefined') {
      if (payload.code === 0) {
        return payload.data
      }
      if (payload.code === 401) {
        clearSession()
        if (!window.location.pathname.startsWith('/login')) {
          const redirect = encodeURIComponent(window.location.pathname + window.location.search)
          window.location.assign(`/login?redirect=${redirect}`)
        }
      }
      return Promise.reject(new Error(payload.message || '操作失败'))
    }
    return payload
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      clearSession()
    }
    const message = error.response?.data?.message || (error.code === 'ECONNABORTED' ? '请求超时，请稍后重试' : '网络连接异常')
    return Promise.reject(new Error(message))
  }
)

export function showError(error) {
  ElMessage.error(error?.message || '操作失败，请稍后重试')
}

export default service
