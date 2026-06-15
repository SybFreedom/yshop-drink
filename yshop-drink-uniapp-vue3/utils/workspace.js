import { useMainStore } from '@/store/store'

export const WORKSPACE_ROLE_CUSTOMER = 'customer'
export const WORKSPACE_ROLE_MERCHANT = 'merchant'

export const workspaceConfig = {
  [WORKSPACE_ROLE_CUSTOMER]: {
    defaultPage: '/pages/index/index',
    allowedRoutes: [
      '/pages/index/index',
      '/pages/order/order',
      '/pages/mine/mine',
      '/pages/components/pages/login/login',
      '/pages/components/pages/login/logout',
      '/pages/components/pages/mine/userinfo',
      '/pages/components/pages/mine/content',
      '/pages/components/pages/orders/orders',
      '/pages/components/pages/orders/detail',
      '/pages/components/pages/balance/bill',
    ],
    menu: [
      { name: '余额', pages: '/pages/components/pages/balance/bill?cate=0' },
      { name: '订单', pages: '/pages/order/order' },
      { name: '个人资料', pages: '/pages/components/pages/mine/userinfo' },
    ],
  },
  [WORKSPACE_ROLE_MERCHANT]: {
    defaultPage: '/pages/index/index',
    allowedRoutes: [
      '/pages/index/index',
      '/pages/mine/mine',
      '/pages/components/pages/login/login',
      '/pages/components/pages/login/logout',
      '/pages/components/pages/merchant/customers',
      '/pages/components/pages/merchant/customer-detail',
      '/pages/components/pages/merchant/customer-assisted-order',
      '/pages/components/pages/merchant/customer-bills',
      '/pages/components/pages/merchant/customer-balance',
      '/pages/components/pages/merchant/customer-orders',
      '/pages/components/pages/merchant/customer-order-detail',
    ],
    menu: [
      { name: '商家首页', pages: '/pages/index/index' },
      { name: '客户管理', pages: '/pages/components/pages/merchant/customers' },
      { name: '我的账号', pages: '/pages/mine/mine' },
      { name: '退出登录', pages: '/pages/components/pages/login/logout' },
    ],
  },
}

export const customerReadonlyPage = workspaceConfig[WORKSPACE_ROLE_CUSTOMER].defaultPage
export const merchantHomePage = workspaceConfig[WORKSPACE_ROLE_MERCHANT].defaultPage

export function getCurrentRoutePath() {
  const pages = getCurrentPages()
  if (!pages.length) {
    return ''
  }
  return '/' + pages[pages.length - 1].route
}

export function redirectByRole(role) {
  const url = role === WORKSPACE_ROLE_MERCHANT ? merchantHomePage : customerReadonlyPage
  uni.switchTab({ url })
}

export function requireWorkspaceAccess(routePath, options = {}) {
  const main = useMainStore()
  const path = routePath || getCurrentRoutePath()
  const { silent = false } = options

  if (!main.hasWorkspaceSession) {
    uni.redirectTo({ url: '/pages/components/pages/login/login' })
    return false
  }

  const config = workspaceConfig[main.workspaceRole]
  if (!config) {
    uni.redirectTo({ url: '/pages/components/pages/login/login' })
    return false
  }

  if (!config.allowedRoutes.includes(path)) {
    if (!silent && main.workspaceRole === WORKSPACE_ROLE_MERCHANT) {
      uni.showToast({
        title: '商家工作台暂不开放订单页',
        icon: 'none',
        duration: 2000,
      })
    }
    redirectByRole(main.workspaceRole)
    return false
  }

  return true
}

export function isCustomerReadonlyRoute(routePath) {
  return workspaceConfig[WORKSPACE_ROLE_CUSTOMER].allowedRoutes.includes(routePath)
}
