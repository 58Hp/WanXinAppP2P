import request from '@/utils/request'

// ============================================================
// 第 2 层：鉴权服务层
// 职责：封装 OAuth2 相关接口，只关心"怎么和后端交互"
// ============================================================

// OAuth2 客户端配置（后端升级后如 client 变化，只改这里）
const OAUTH_CLIENT = {
  client_id: 'wanxin-p2p-web-admin',
  client_secret: 'itcastb'
}

// 登录：OAuth2 密码模式（grant_type=password）
export function loginByPassword(username, password) {
  return request({
    url: '/uaa/oauth2/token',
    method: 'post',
    data: {
      ...OAUTH_CLIENT,
      grant_type: 'password',
      username,
      password,
      domain: 'b'
    }
  })
}

// 续签：OAuth2 refresh_token 模式（grant_type=refresh_token）
export function refreshToken(refresh_token) {
  return request({
    url: '/uaa/oauth2/token',
    method: 'post',
    data: {
      ...OAUTH_CLIENT,
      grant_type: 'refresh_token',
      refresh_token
    }
  })
}

// 验证 token：获取当前用户信息（返回 401 即表示 token 失效）
export function fetchCurrentUser() {
  return request({
    url: '/consumer/my/consumers',
    method: 'get'
  })
}

// 登出
export function signOut() {
  return request({
    url: '/consumer/my/consumers',
    method: 'post'
  })
}
