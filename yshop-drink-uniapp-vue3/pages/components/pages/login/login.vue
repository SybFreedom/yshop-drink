<template>
	<layout>
		<uv-navbar
		  :fixed="false"
		  :title="title"
		  left-arrow
		  @leftClick="$onClickLeft"
		/>
		<view class="login-page">
			<view v-if="!selectedRole" class="login-page__chooser">
				<view class="login-page__title">选择登录身份</view>
				<view class="login-role" @tap="selectRole('customer')">
					<view class="login-role__title">顾客登录</view>
					<view class="login-role__desc">查看余额、余额变动记录和自己的订单</view>
				</view>
				<view class="login-role login-role--merchant" @tap="selectRole('merchant')">
					<view class="login-role__title">商家登录</view>
					<view class="login-role__desc">进入商家移动工作台，查看门店与账号信息</view>
				</view>
			</view>

			<view v-else class="login-page__form">
				<view class="login-page__switch" @tap="selectedRole = ''">重新选择身份</view>
				<view class="login-page__title">{{ selectedRole === 'customer' ? '顾客登录' : '商家登录' }}</view>

				<template v-if="selectedRole === 'customer'">
					<input class="login-page__input u-border-bottom" type="number" v-model="mobile" placeholder="请输入手机号" />
					<view class="login-page__tips">未注册的手机号验证后自动创建顾客账号</view>

					<view class="login-page__captcha-row">
						<view class="login-page__captcha-col">
							<input class="login-page__input login-page__input--captcha u-border-bottom" type="number" v-model="captcha" placeholder="请输入验证码" />
						</view>
						<view class="login-page__captcha-col">
							<button
								class="login-page__btn login-page__btn--captcha"
								:class="{ 'login-page__btn--active': isCaptchaBtnActive }"
								@tap="getCaptcha"
							>
								{{captchaText}}
								<uv-code :seconds="seconds" @end="endCaptcha" @start="startCaptcha" ref="uCode" @change="changeCapcha"></uv-code>
							</button>
						</view>
					</view>
					<button @tap="submitCustomer" type="primary" class="login-page__btn login-page__btn--submit login-page__btn--active">顾客登录</button>

					<view class="login-page__oauth">
						<!-- #ifdef MP-WEIXIN -->
						<button type="primary" size="default" class="login-page__wechat-btn" open-type="getPhoneNumber" @getphonenumber="loginForWechatMini">
							手机号快捷登录
						</button>
						<!-- #endif -->
					</view>
				</template>

				<template v-else>
					<input class="login-page__input u-border-bottom" v-model="username" placeholder="请输入商家后台账号" />
					<input class="login-page__input u-border-bottom" password v-model="merchantPassword" placeholder="请输入密码" />
					<view class="login-page__tips">商家身份基于后台管理员账号及其绑定门店校验</view>
					<button @tap="submitMerchant" type="primary" class="login-page__btn login-page__btn--submit login-page__btn--active">商家登录</button>
				</template>

				<view class="login-page__agreement">
					<radio value="isChecked" :checked="isChecked" @tap.stop="onChange" />
					我已经阅读并遵守
					<text class="login-page__link" @tap="serv(29,'用户协议')">《用户协议》</text>与
					<text class="login-page__link" @tap="serv(30,'隐私政策')">《隐私政策》</text>
				</view>
			</view>
			<uv-toast ref="uToast"></uv-toast>
		</view>
	</layout>
</template>

<script setup>
import {
  ref,
  computed
} from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useMainStore } from '@/store/store'
import {
  userAuthSession,
  userLoginForWechatMini,
  smsSend,
  userLogin,
  merchantLogin
} from '@/api/auth'
import * as util from '@/utils/util'
import { mobile as testMobible } from '@/uni_modules/uv-ui-tools/libs/function/test'
const main = useMainStore()
const title = ref('登录')
const selectedRole = ref('')
const mobile = ref('')
const captcha = ref('')
const captchaText = ref('获取验证码')
const username = ref('')
const merchantPassword = ref('')
const seconds = ref(60)
const isChecked = ref(false)
const openid = ref(main.openid)
const uToast = ref()
const uCode = ref()

const isCaptchaBtnActive = computed(() => {
	return Boolean(mobile.value) && captchaText.value === '获取验证码';
});

onShow(() => {
	// #ifdef MP-WEIXIN
	if (selectedRole.value === 'customer' && !openid.value) {
		wechatMiniLogin();
	}
	// #endif
})

const selectRole = (role) => {
	selectedRole.value = role
	// #ifdef MP-WEIXIN
	if (role === 'customer' && !openid.value) {
		wechatMiniLogin()
	}
	// #endif
}

const wechatMiniLogin = () => {
	uni.login({
		provider: 'weixin'
	}).then(async (res) => {
		let data = await userAuthSession({
			code: res.code
		});
		if (data) {
			main.SET_OPENID(data.openId)
			openid.value = data.openId
		}
	});
}

const loginForWechatMini = async (e) => {
	if (!ensureAgreement()) return
	if (e.detail.encryptedData && e.detail.iv) {
		let data = await userLoginForWechatMini({
			encryptedData: e.detail.encryptedData,
			iv: e.detail.iv,
			openid: openid.value
		});
		if (data) {
			main.SET_LOGIN_SESSION(data, 'customer');
			loginSuccess('customer')
		}
	}
}

const getCaptcha = async () => {
	if (testMobible(mobile.value) == false) {
		uToast.value.show({
			message: '手机号码格式不对',
			type: 'error'
		});
		return
	}

	let data = await smsSend({
		mobile: mobile.value,
		scene: 1
	});
	if (data) {
		uCode.value.start();
	}
}

const startCaptcha = () => {
	console.log('start')
}
const endCaptcha = () => {
	captchaText.value = '获取验证码';
}
const changeCapcha = (text)  => {
	captchaText.value = text;
}

const submitCustomer = () => {
	if (testMobible(mobile.value) == false) {
		uToast.value.show({
			message: '手机号码格式不对',
			type: 'error'
		});
		return
	}
	if (!ensureAgreement()) return
	login()
}

const submitMerchant = async () => {
	if (!ensureAgreement()) return
	if (!username.value || !merchantPassword.value) {
		uToast.value.show({
			message: '请输入商家账号和密码',
			type: 'error'
		})
		return
	}
	let data = await merchantLogin({
		username: username.value,
		password: merchantPassword.value
	})
	if (data) {
		main.SET_LOGIN_SESSION(data, 'merchant')
		loginSuccess('merchant')
	}
}

const login = async () => {
	let from = 'routine'
	// #ifdef H5
	from = 'h5'
	if (util.isWeixin()) {
		from = 'wechat'
	}
	// #endif
	let data = await userLogin({
		mobile: mobile.value,
		code: captcha.value,
		from: from,
		openid: openid.value
	})
	if (data) {
		main.SET_LOGIN_SESSION(data, 'customer');
		loginSuccess('customer')
	}
}

const loginSuccess = (role) => {
	uToast.value.show({
		message: '登录成功',
		type: 'success'
	});
	setTimeout(function() {
		uni.reLaunch({
			url: role === 'merchant' ? '/pages/index/index' : '/pages/order/order'
		})
	}, 800);
}

const ensureAgreement = () => {
	if (!isChecked.value) {
		uToast.value.show({
			message: '请勾选下面协议',
			type: 'error'
		});
		return false
	}
	return true
}

const serv = (id,name) => {
	uni.navigateTo({
			url: '/pages/components/pages/mine/content?id=' + id + '&name=' + name
	})
}

const onChange = () => {
	isChecked.value = !isChecked.value
}
</script>

<style lang="scss" scoped>
$login-content-width: 600rpx;
$login-title-size: 52rpx;
$login-input-height: 100rpx;
$login-btn-font-size: 30rpx;
$login-btn-padding-y: 12rpx;
$login-submit-margin-top: 40rpx;
$login-oauth-padding: 60rpx 0;
$login-wechat-btn-bg: #1aad19;
$login-agreement-font-size: 20rpx;
$login-agreement-padding-y: 30rpx;
$login-agreement-padding-x: 0;

.login-page {
	--login-content-width: #{$login-content-width};
	--login-input-height: #{$login-input-height};
	--login-btn-font-size: #{$login-btn-font-size};

	min-height: 100%;
	padding: 80rpx 0;
	background-color: $text-color-white;
	font-size: $font-size-base;

	&__chooser,
	&__form {
		width: var(--login-content-width);
		margin: 0 auto;
	}

	&__title {
		text-align: left;
		font-size: $login-title-size;
		font-weight: 600;
		margin-bottom: 60rpx;
	}

	&__switch {
		margin-bottom: 30rpx;
		color: $color-primary;
	}

	&__input {
		text-align: left;
		margin-bottom: 30rpx;
		padding-bottom: 10rpx;

		&--captcha {
			height: var(--login-input-height);
		}
	}

	&__tips {
		color: $uv-info;
		margin: 8rpx 0 50rpx;
	}

	&__captcha-row {
		display: flex;
	}

	&__captcha-col {
		width: 50%;
	}

	&__btn {
		height: var(--login-input-height);
		border: none;
		font-size: var(--login-btn-font-size);
		padding: $login-btn-padding-y 0;
		background-color: $uv-warning-light;
		color: $uv-tips-color;

		&::after {
			border: none;
		}

		&--active {
			background-color: $uv-warning;
			color: $text-color-white;
		}

		&--submit {
			margin-top: $login-submit-margin-top;
		}
	}

	&__oauth {
		padding: $login-oauth-padding;
	}

	&__wechat-btn {
		width: 100%;
		border-radius: 50rem;
		background-color: $login-wechat-btn-bg !important;
	}

	&__agreement {
		display: flex;
		align-items: center;
		justify-content: center;
		padding: $login-agreement-padding-y $login-agreement-padding-x;
		font-size: $login-agreement-font-size;
		color: $uv-tips-color;
	}

	&__link {
		color: $uv-warning;
	}
}

.login-role {
	padding: 40rpx;
	margin-bottom: 30rpx;
	border-radius: 24rpx;
	color: $text-color-white;
	background: linear-gradient(135deg, #1d6f5f 0%, #50b17e 100%);

	&--merchant {
		background: linear-gradient(135deg, #253247 0%, #6a7f95 100%);
	}

	&__title {
		font-size: 36rpx;
		font-weight: 600;
		margin-bottom: 16rpx;
	}

	&__desc {
		font-size: $font-size-sm;
		opacity: 0.9;
	}
}
</style>
