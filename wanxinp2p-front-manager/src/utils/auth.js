import Cookies from 'js-cookie'

const ACCESS_TOKEN_KEY = 'wanxin_access_token'
const REFRESH_TOKEN_KEY = 'wanxin_refresh_token'

// ---- 读取 ----
export function getToken() {
  return Cookies.get(ACCESS_TOKEN_KEY)
}

export function getRefreshToken() {
  return Cookies.get(REFRESH_TOKEN_KEY)
}

// ---- 写入 ----
export function setToken(accessToken) {
  Cookies.set(ACCESS_TOKEN_KEY, accessToken)
}

// 成对写入（登录/续签时 access + refresh 一起存）
export function setTokens(accessToken, refreshToken) {
  setToken(accessToken)
  Cookies.set(REFRESH_TOKEN_KEY, refreshToken)
}

// ---- 清空 ----
export function clearTokens() {
  Cookies.remove(ACCESS_TOKEN_KEY)
  Cookies.remove(REFRESH_TOKEN_KEY)
}
