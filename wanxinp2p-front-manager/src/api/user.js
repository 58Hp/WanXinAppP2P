import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/uaa/oauth2/token',
    method: 'post',
    data
  })
}

export function getInfo() {
  return request({
    url: '/consumer/my/consumers',
    method: 'get'
  })
}

export function logout() {
  return request({
    url: '/consumer/my/consumers',
    method: 'post'
  })
}
