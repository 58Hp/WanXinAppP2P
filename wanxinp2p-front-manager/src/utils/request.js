import axios from 'axios'
import {ElMessage} from 'element-plus'
import store from '@/store'
import {getToken} from '@/utils/auth'

// ============================================================
// 第 3 层（请求编排）：axios 实例 + 拦截器
// 职责：token 注入 + 401 无感续签重试
// ============================================================

const service = axios.create({
  baseURL: 'http://127.0.0.1:53010/',
  timeout: 5000
})

// ---- 续签协调器：单飞锁 + 请求队列 ----
let isRefreshing = false
let pendingRequests = []

// 续签成功后，用新 token 重放所有挂起的请求
function flushPendingRequests() {
  pendingRequests.forEach(retry => retry())
  pendingRequests = []
}

// 续签失败后，清 token 并跳登录
async function redirectToLogin() {
  await store.dispatch('user/resetToken')
  ElMessage.error('登录已过期，请重新登录')
  window.location.href = '/#/login'
}

// ---- 请求拦截器：注入 token ----
service.interceptors.request.use(
  config => {
    if (store.getters.token) {
      config.headers['Authorization'] = `Bearer ${getToken()}`
    }
    // OAuth2 token 接口用 x-www-form-urlencoded 编码
    if (config.url && config.url.includes('/oauth2/token')) {
      config.headers['Content-Type'] = 'application/x-www-form-urlencoded'
      config.transformRequest = [data => {
        return Object.entries(data)
          .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(v)}`)
          .join('&')
      }]
    }
    // 兼容：若请求未传 body（data），则把 query 参数（params）补进 body
    // 注意：本项目部分 post/put 接口只传 params，后端从 body 读参，删掉这行会导致 body 为空
    config.data = config.data ? config.data : config.params
    return config
  },
  error => Promise.reject(error)
)

// ---- 响应拦截器：业务错误 + 401 续签 ----
service.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 0) {
      ElMessage.error(res.msg || res.message || 'Error')
      return Promise.reject(new Error(res.msg || res.message || 'Error'))
    }
    return res
  },
  async error => {
    const { response, config } = error
    const isUnauthorized = response && response.status === 401
    // 排除 token 接口本身，避免续签请求又触发续签造成递归
    const isTokenApi = config && config.url && config.url.includes('/oauth2/token')

    if (isUnauthorized && !isTokenApi) {
      // 续签进行中：挂起当前请求，等续签完成统一重放
      if (isRefreshing) {
        return new Promise(resolve => {
          pendingRequests.push(() => {
            config.headers['Authorization'] = `Bearer ${getToken()}`
            resolve(service(config))
          })
        })
      }

      // 发起续签（单飞：同一时刻只允许一个续签请求）
      isRefreshing = true
      try {
        await store.dispatch('user/refreshAccessToken')
        flushPendingRequests()
        // 用新 token 重试当前请求
        config.headers['Authorization'] = `Bearer ${getToken()}`
        return service(config)
      } catch (e) {
        pendingRequests = []
        await redirectToLogin()
        return Promise.reject(error)
      } finally {
        isRefreshing = false
      }
    }

    ElMessage.error(error.message)
    return Promise.reject(error)
  }
)

export default service
