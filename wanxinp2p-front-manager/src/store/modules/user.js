import {fetchCurrentUser, loginByPassword, refreshToken, signOut} from '@/api/user'
import {clearTokens, getRefreshToken, getToken, setToken, setTokens} from '@/utils/auth'
import {resetRouter} from '@/router'

// ============================================================
// 第 3 层（状态编排）：Vuex user 模块
// 职责：把"服务层接口"和"存储层 token"编排成完整的鉴权动作
// ============================================================

const state = {
  token: getToken(),
  name: '',
  avatar: ''
}

const mutations = {
  SET_TOKEN: (state, token) => {
    state.token = token
  },
  SET_NAME: (state, name) => {
    state.name = name
  },
  SET_AVATAR: (state, avatar) => {
    state.avatar = avatar
  }
}

const actions = {
  // 登录：调接口拿 token → 写 store + cookie
  login({ commit }, { username, password }) {
    return loginByPassword(username.trim(), password).then(response => {
      const { access_token, refresh_token } = response.result
      commit('SET_TOKEN', access_token)
      setTokens(access_token, refresh_token)
    })
  },

  // 续签：用 refresh_token 换新 token
  refreshAccessToken({ commit }) {
    const refresh_token = getRefreshToken()
    if (!refresh_token) {
      return Promise.reject(new Error('refresh_token 不存在'))
    }
    return refreshToken(refresh_token).then(response => {
      const { access_token, refresh_token: newRefreshToken } = response.result
      commit('SET_TOKEN', access_token)
      // 后端若返回新 refresh_token 则一起更新，否则只更新 access_token
      if (newRefreshToken) {
        setTokens(access_token, newRefreshToken)
      } else {
        setToken(access_token)
      }
    })
  },

  // 验证 token：获取用户信息（401 会由 request.js 拦截器自动续签重试）
  getInfo({ commit }) {
    return fetchCurrentUser().then(response => {
      const { result } = response
      if (!result) {
        return Promise.reject(new Error('验证失败，请重新登录'))
      }
      const { username, avatar } = result
      commit('SET_NAME', username)
      commit('SET_AVATAR', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif')
      return result
    })
  },

  // 登出
  logout({ commit }) {
    return signOut().then(() => {
      commit('SET_TOKEN', '')
      clearTokens()
      resetRouter()
    })
  },

  // 清空 token
  resetToken({ commit }) {
    commit('SET_TOKEN', '')
    clearTokens()
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
