import api from './api'
import { VUE_APP_ADMIN_URL } from '@/config'

export function merchantCustomerPage(params) {
  return api.get(`${VUE_APP_ADMIN_URL}/member/merchant-customer/page`, params, { login: true })
}

export function merchantCustomerDetail(id) {
  return api.get(`${VUE_APP_ADMIN_URL}/member/merchant-customer/get`, { id }, { login: true })
}

export function merchantCustomerBillPage(params) {
  return api.get(`${VUE_APP_ADMIN_URL}/member/merchant-customer/bill-page`, params, { login: true })
}

export function merchantCustomerBalanceUpdate(data) {
  return api.put(`${VUE_APP_ADMIN_URL}/member/merchant-customer/balance`, data, { login: true })
}

export function merchantCustomerGoodsList(params) {
  return api.get(`${VUE_APP_ADMIN_URL}/member/merchant-customer/goods-list`, params, { login: true })
}

export function merchantCustomerOrderPage(params) {
  return api.get(`${VUE_APP_ADMIN_URL}/member/merchant-customer/order-page`, params, { login: true })
}

export function merchantCustomerOrderDetail(id) {
  return api.get(`${VUE_APP_ADMIN_URL}/member/merchant-customer/order-detail`, { id }, { login: true })
}

export function merchantCustomerCreateOrder(data) {
  return api.post(`${VUE_APP_ADMIN_URL}/member/merchant-customer/assisted-order`, data, { login: true })
}
