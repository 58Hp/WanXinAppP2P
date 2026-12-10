// ============================================================
// 1. 配置层：常量 + 白名单
// ============================================================
const BaseUrl = 'http://localhost:53010/'
const FileServiceUrl = 'http://localhost:56082/farming'

const CLIENT_ID = 'wanxin-p2p-web-h5'
const CLIENT_SECRET = 'wanxinp2p'

// 无需 token 的接口（登录、验证码、手机号）
const WHITE_LIST = ['uaa/oauth2/token', 'account/sms', 'account/mobiles']

function inWhiteList(url) {
	return WHITE_LIST.some(w => url === w || url.startsWith(w + '/'))
}

// ============================================================
// 2. 工具层：读取 token、判断验签失败、跳登录
// ============================================================
function getToken() {
	return uni.getStorageSync('access_token') || ''
}

function getRefreshToken() {
	return uni.getStorageSync('refresh_token') || ''
}

// 验签不通过：401 或返回里明确提示 Access token expired
function isUnauthorized(res) {
	return res.statusCode === 401 ||
		(res.data && res.data.msg && String(res.data.msg).indexOf('Access token expired') > -1)
}

// 重新登录：清空本地凭证 + 跳登录页 + 返回失败
function toLogin(msg) {
	uni.clearStorage()
	uni.navigateTo({ url: '/pages/user/login' })
	return Promise.reject({ data: { msg: msg || '登录已过期，请重新登录' } })
}

// 业务结果判断：code == 0 成功，否则失败
function checkCode(res) {
	if (res.data && res.data.code == 0) {
		return res
	}
	throw res
}

// ============================================================
// 3. 底层请求层：只负责发一次请求（带 token），不判断、不刷新
// ============================================================
function rawRequest(url, params, method) {
	return new Promise((resolve, reject) => {
		const token = getToken()
		const header = {
			'Accept': 'application/json',
			'Content-Type': url === 'uaa/oauth2/token'
				? 'application/x-www-form-urlencoded'
				: 'application/json'
		}
		// token 端点走 client_id/client_secret 认证，不要带 Bearer access_token（否则过期的 JWT 会被网关先拒掉）
		if (token && url !== 'uaa/oauth2/token') {
			header['Authorization'] = `Bearer ${token}`
		}
		uni.request({
			url: BaseUrl + url,
			data: params,
			header: header,
			method: method,
			success: resolve,
			fail: err => reject({ data: { msg: err } })
		})
	})
}

// ============================================================
// 4. token 刷新层：refresh_token 换新 token，并发去重
// ============================================================
let refreshPromise = null

function refreshToken() {
	const oldRefreshToken = getRefreshToken()
	if (!oldRefreshToken) {
		return Promise.reject({ data: { msg: '无 refresh_token' } })
	}
	return rawRequest('uaa/oauth2/token', {
		grant_type: 'refresh_token',
		refresh_token: oldRefreshToken,
		client_id: CLIENT_ID,
		client_secret: CLIENT_SECRET
	}, 'POST').then(res => {
		const result = res.data && res.data.result
		if (res.statusCode === 200 && res.data.code == 0 && result && result.access_token) {
			// 保存新 token
			uni.setStorageSync('access_token', result.access_token)
			if (result.refresh_token) {
				uni.setStorageSync('refresh_token', result.refresh_token)
			}
			return result.access_token
		}
		throw res
	})
}

// 多个请求同时 401 时，只发一次刷新请求，其余共享同一个 Promise
function refreshOnce() {
	if (!refreshPromise) {
		refreshPromise = refreshToken().finally(() => {
			refreshPromise = null
		})
	}
	return refreshPromise
}

// ============================================================
// 5. 业务入口层：有 token 直接验签 → 失败刷新重放 → 仍失败重新登录
// ============================================================
async function request({ url = '', params = {}, method = 'GET' }) {
	// 白名单：直接请求，不需要 token
	if (inWhiteList(url)) {
		return checkCode(await rawRequest(url, params, method))
	}

	// 非白名单且无 token：未登录
	if (!getToken()) {
		uni.showToast({ icon: 'none', title: '登录失效，请重新登录！' })
		return toLogin('未登录')
	}

	// 第 1 步：有 token，直接验签（发请求，服务端验签）
	let res = await rawRequest(url, params, method)

	// 第 2 步：验签不通过 → 刷新 token → 保存 → 用新 token 再验签（重放）
	if (isUnauthorized(res)) {
		try {
			await refreshOnce()
			res = await rawRequest(url, params, method)
		} catch (e) {
			// 刷新失败（refresh_token 也过期）→ 重新登录
			return toLogin()
		}

		// 第 3 步：刷新后仍验签不通过 → 重新登录
		if (isUnauthorized(res)) {
			return toLogin()
		}
	}

	return checkCode(res)
}

export default {
	request,
	baseUrl: BaseUrl,
	fileServiceUrl: FileServiceUrl
}
