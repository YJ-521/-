import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  withCredentials: true
})
export default {
  // 登录
  login(data) {
    return api.post('/user/login', data)
  },
  // 注册
  register(data) {
    return api.post('/user/register', data)
  },
  // 获取当前用户
  getCurrentUser() {
    return api.get('/user/current')
  },
  // 退出登录
  logout() {
    return api.post('/user/logout')
  },
  // 获取卖家信息
  getUserInfo(id) {
    return api.get(`/user/info/${id}`)
  },
  // 发布商品
  publishProduct(data) {
    return api.post('/product/publish', data)
  },
  // 商品详情
  getProductDetail(id) {
    return api.get(`/product/detail/${id}`)
  },
  // 商品列表
  getProductList(params) {
    return api.get('/product/list', { params })
  },
  // 我的发布
  getMyProducts() {
    return api.get('/product/my')
  },
  // 删除商品
  deleteProduct(id) {
    return api.delete(`/product/${id}`)
  },
  // 下单
  createOrder(productId) {
    return api.post('/order/create', null, { params: { productId } })
  },
  // 我买到的
  getMyBuyOrders() {
    return api.get('/order/buy')
  },
  // 我卖出的
  getMySellOrders() {
    return api.get('/order/sell')
  },
  // 更新订单状态
  updateOrderStatus(id, status) {
    return api.put(`/order/${id}/status`, null, { params: { status } })
  }
}
