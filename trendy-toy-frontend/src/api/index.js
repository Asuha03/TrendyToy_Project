import request from './request'

/**
 * 商品相关 API
 */
export const getToyList = (params) => {
  return request.get('/api/toy/list', { params })
}

export const getToyDetail = (id) => {
  return request.get('/api/toy/detail', { params: { id } })
}

export const addToy = (data) => {
  return request.post('/api/toy/add', data)
}

export const updateToy = (data) => {
  return request.put('/api/toy/update', data)
}

export const deleteToy = (id) => {
  return request.delete(`/api/toy/delete/${id}`)
}

/**
 * 购物车相关 API
 */
export const getCartList = (userId) => {
  return request.get(`/api/cart/list/${userId}`)
}

export const deleteCartItem = (cartId) => {
  return request.delete(`/api/cart/remove/${cartId}`)
}

/**
 * 订单相关 API
 */
export const checkoutCart = (userId) => {
  return request.post(`/api/order/checkout/${userId}`)
}

export const getAdminOrderList = () => {
  return request.get('/api/order/admin/list')
}

export const shipOrder = (orderId) => {
  return request.post(`/api/order/admin/ship/${orderId}`)
}

/**
 * 推荐与行为埋点 API
 */
export const getRealTimeRecommendations = (userId) => {
  return request.get(`/api/recommend/user/${userId}`)
}

export const recordUserBehavior = (data) => {
  return request.post('/api/behavior/record', data)
}

/**
 * 管理后台与用户画像 API
 */
export const getAdminUserList = () => {
  return request.get('/api/admin/users')
}

export const getUserPersona = (userId) => {
  return request.get(`/api/admin/persona/${userId}`)
}

export const getAdminStats = () => {
  return request.get('/api/admin/stats')
}

/**
 * 用户身份验证相关 API
 */
export const userLogin = (data) => {
  return request.post('/api/user/login', data)
}

export const userRegister = (data) => {
  return request.post('/api/user/register', data)
}