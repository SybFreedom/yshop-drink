import { defineStore } from 'pinia'

import cookie from '@/utils/cookie'

export const useMainStore = defineStore('main', {
  state: () => ({
	store: cookie.get('store') || {},
	cart: cookie.get('cart') || [],
	orderType: 'takein',
	address: {},
	addresses: {},
	member: cookie.get('userinfo') || {},
	openid:"",
	token: cookie.get('accessToken') || "",
	workspaceRole: cookie.get('workspaceRole') || '',
	userType: cookie.get('userType') || '',
	shopId: cookie.get('shopId') || '',
	lang: 'zh-cn',
	cookieKey:'YSESSID=yshop-e4dk4o2utr3c0n95tp42p745ai',
	// 默认地为你为北京地址
	location: {},
	mycoupon: {}
  }),
  getters: {
	  
    isLogin(state) {//是否登录
      return Boolean(state.token || cookie.get('accessToken')) && Object.keys(state.member).length > 0
	  //return cookie.get('accessToken') ? true : false
    },
	isCustomerWorkspace(state) {
	  return state.workspaceRole === 'customer'
	},
	isMerchantWorkspace(state) {
	  return state.workspaceRole === 'merchant'
	},
	hasWorkspaceSession(state) {
	  return Boolean(state.token || cookie.get('accessToken')) && Boolean(state.workspaceRole)
	}
	//isLogin: state => Object.keys(state.member).length > 0	//是否登录
  },
  actions: {
	DEL_COUPON() {
	    	this.mycoupon = {}
	},
	SET_COUPON(coupon) {
	  	this.mycoupon = coupon
	},
	SET_ORDER_TYPE(type) {
	  	this.orderType = type
	},
	SET_MEMBER(member) {
		this.member = member
		cookie.set('userinfo', member)
	},
	SET_WORKSPACE(payload = {}) {
		this.workspaceRole = payload.workspaceRole || ''
		this.userType = payload.userType || ''
		this.shopId = payload.shopId || ''
		cookie.set('workspaceRole', this.workspaceRole)
		cookie.set('userType', this.userType)
		cookie.set('shopId', this.shopId)
	},
	SET_LOGIN_SESSION(data = {}, defaultRole = 'customer') {
		const role = data.workspaceRole || defaultRole
		const userType = data.userType || (role === 'merchant' ? 2 : 1)
		const shopId = data.shopId || ''
		const userInfo = data.userInfo || {
			id: data.userId,
			userId: data.userId,
			username: data.username,
			nickname: data.nickname || data.username || '商家账号',
			avatar: data.avatar,
			shopId,
			shopName: data.shopName
		}
		this.SET_MEMBER(userInfo)
		this.SET_TOKEN(data.accessToken || '')
		this.SET_WORKSPACE({ workspaceRole: role, userType, shopId })
	},
	SET_ADDRESS(address) {
		this.address = address
	},
	SET_ADDRESSES(addresses) {
		this.addresses = addresses
	},
	SET_STORE(store) {
		this.store = store
		cookie.set('store', store)
	},
	SET_CART(cart) {
		this.cart = cart
		cookie.set('cart', cart)
	},
	REMOVE_CART(state) {
		this.cart = []
		cookie.remove('cart')
	},
	setCookie(state, provider) {
		state.cookie = provider;
		uni.setStorage({
			key: 'cookieKey',
			data: provider
		});
	},
	SET_LOCATION(location) {
		this.location = location;
	},
	SET_OPENID(openid) {
		this.openid = openid;
	},
	SET_TOKEN(token) {
		this.token = token;
		cookie.set('accessToken', token)
	},
	  
    setAccessToken(user) {
      cookie.set('accessToken', user)
      // return getUserInfo()
    },
    setSelectAddress(id) {
      console.log('--> % setSelectAddress % id:\n', id)
      this.selectAddress = this.address.filter(item => item.id == id)[0]
    },
    init() {
      let accessToken = cookie.get('accessToken')
      if (accessToken) {
        //return getUserInfo()
      }
      return null
    },
    logout() {
      this.member = {}
      this.token = ''
      this.workspaceRole = ''
      this.userType = ''
      this.shopId = ''
      this.cart = []
      this.store = {}
      this.address = {}
      this.addresses = {}
      this.mycoupon = {}
      cookie.remove('userinfo')
      cookie.remove('accessToken')
      cookie.remove('workspaceRole')
      cookie.remove('userType')
      cookie.remove('shopId')
      cookie.remove('cart')
      cookie.remove('store')
      cookie.remove('mycoupon')
      cookie.remove('wx_auth')
    },
  },
})
