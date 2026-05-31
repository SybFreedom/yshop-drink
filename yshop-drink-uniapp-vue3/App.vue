<script setup>
import { onHide,onLaunch,onShow } from '@dcloudio/uni-app'
import { useMainStore } from '@/store/store'
import cookie from '@/utils/cookie'

const main = useMainStore()

onLaunch(() => {
	console.log('App Launch')
})

onShow(() => {
    console.log('App Show')

	const accessToken = cookie.get('accessToken')
	const workspaceRole = cookie.get('workspaceRole')
	if (!accessToken || !workspaceRole) {
		redirectToLoginSelect()
		return
	}

	main.SET_TOKEN(accessToken)
	main.SET_WORKSPACE({
		workspaceRole,
		userType: cookie.get('userType'),
		shopId: cookie.get('shopId')
	})
	const userinfo = cookie.get('userinfo')
	if (userinfo) {
		main.SET_MEMBER(userinfo)
	}

	// 已有 token 与 workspaceRole 时只恢复身份，不再自动发起任一登录链路。
})

onHide(() => {
   console.log('App Hide')
})



const redirectToLoginSelect = () => {
	const pages = getCurrentPages()
	const current = pages.length ? '/' + pages[pages.length - 1].route : ''
	if (current === '/pages/components/pages/login/login') {
		return
	}
	uni.redirectTo({
		url: '/pages/components/pages/login/login'
	})
}
</script>

<style lang="scss">
@import '~@/static/style/app.scss';
</style>
