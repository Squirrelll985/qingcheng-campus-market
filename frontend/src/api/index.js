import request from './request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  me: () => request.get('/auth/me')
}

export const productApi = {
  list: (params) => request.get('/products', { params }),
  hot: (limit = 6) => request.get('/products/hot', { params: { limit } }),
  recommend: (limit = 8) => request.get('/products/recommend', { params: { limit } }),
  detail: (id) => request.get(`/products/${id}`),
  mine: (params) => request.get('/products/mine', { params }),
  favorites: (params) => request.get('/products/favorites', { params }),
  create: (data) => request.post('/products', data),
  update: (id, data) => request.put(`/products/${id}`, data),
  changeStatus: (id, status) => request.put(`/products/${id}/status`, { status }),
  remove: (id) => request.delete(`/products/${id}`),
  favorite: (id) => request.post(`/products/${id}/favorite`)
}

export const categoryApi = {
  list: () => request.get('/categories')
}

export const orderApi = {
  create: (data) => request.post('/orders', data),
  list: (params) => request.get('/orders', { params }),
  detail: (id) => request.get(`/orders/${id}`),
  sellerConfirm: (id) => request.put(`/orders/${id}/seller-confirm`),
  confirm: (id) => request.put(`/orders/${id}/confirm`),
  cancel: (id, reason) => request.put(`/orders/${id}/cancel`, { reason })
}

export const messageApi = {
  list: (productId) => request.get(`/products/${productId}/messages`),
  create: (productId, data) => request.post(`/products/${productId}/messages`, data)
}

export const reviewApi = {
  create: (data) => request.post('/reviews', data),
  byProduct: (productId) => request.get(`/reviews/product/${productId}`),
  byUser: (userId) => request.get(`/reviews/user/${userId}`)
}

export const userApi = {
  profile: (id) => request.get(`/users/${id}`),
  me: () => request.get('/users/me'),
  update: (data) => request.put('/users/me', data),
  password: (data) => request.put('/users/password', data)
}

export const adminApi = {
  stats: () => request.get('/admin/stats'),
  users: (params) => request.get('/admin/users', { params }),
  userStatus: (id, status) => request.put(`/admin/users/${id}/status`, { status }),
  verify: (id, verified) => request.put(`/admin/users/${id}/verify`, { verified }),
  products: (params) => request.get('/admin/products', { params }),
  productStatus: (id, status) => request.put(`/admin/products/${id}/status`, { status }),
  orders: (params) => request.get('/admin/orders', { params }),
  categories: () => request.get('/admin/categories'),
  createCategory: (data) => request.post('/admin/categories', data),
  updateCategory: (id, data) => request.put(`/admin/categories/${id}`, data),
  categoryStatus: (id, status) => request.put(`/admin/categories/${id}/status`, { status }),
  configs: () => request.get('/admin/configs'),
  updateConfigs: (data) => request.put('/admin/configs', data)
}
