<template>
	<layout>
		<uv-navbar
		  :fixed="false"
		  :title="title"
		  left-arrow
		  @leftClick="$onClickLeft"
		/>
		<view class="container mine-page">
			<view class="mine-user">
				<image class="mine-user__avatar" :src="avatar"></image>
				<view class="mine-user__info">
					<view class="mine-user__name">{{ isLogin ? member.nickname || member.username : '游客' }}</view>
					<view class="mine-user__role">{{ isMerchantWorkspace ? '商家工作台' : '顾客工作台' }}</view>
				</view>
			</view>

			<template v-if="isMerchantWorkspace">
				<view class="mine-section">
					<view class="mine-section__title">商家信息</view>
					<view class="mine-cell">
						<text>当前门店</text>
						<text>{{ member.shopName || '未返回门店名称' }}</text>
					</view>
					<view class="mine-cell">
						<text>门店编号</text>
						<text>{{ shopId || '-' }}</text>
					</view>
					<view class="mine-cell">
						<text>后台账号</text>
						<text>{{ member.username || '-' }}</text>
					</view>
				</view>
				<view class="mine-section">
					<view class="mine-cell mine-cell--link" @tap="goCustomers">
						<text>客户管理</text>
						<text class="iconfont iconarrow-right"></text>
					</view>
					<view class="mine-cell mine-cell--link" @tap="logout">
						<text>退出登录</text>
						<text class="iconfont iconarrow-right"></text>
					</view>
				</view>
			</template>

			<template v-else>
				<view class="mine-section mine-assets">
					<view class="mine-asset" @tap="goBalance">
						<view class="mine-asset__value">￥{{ isLogin ? member.nowMoney || 0 : 0 }}</view>
						<view class="mine-asset__label">余额</view>
					</view>
					<view class="mine-asset" @tap="goOrders">
						<view class="mine-asset__value">订单</view>
						<view class="mine-asset__label">订单列表</view>
					</view>
				</view>
				<view class="mine-section">
					<view class="mine-cell mine-cell--link" @tap="goProfile">
						<text>个人资料</text>
						<text class="iconfont iconarrow-right"></text>
					</view>
					<view class="mine-cell mine-cell--link" @tap="goBalance">
						<text>余额变动记录</text>
						<text class="iconfont iconarrow-right"></text>
					</view>
					<view class="mine-cell mine-cell--link" @tap="goOrders">
						<text>我的订单</text>
						<text class="iconfont iconarrow-right"></text>
					</view>
					<view class="mine-cell mine-cell--link" @tap="logout">
						<text>退出登录</text>
						<text class="iconfont iconarrow-right"></text>
					</view>
				</view>
			</template>
		</view>
	</layout>
</template>

<script setup>
import {
  computed,
  ref
} from 'vue'
import { useMainStore } from '@/store/store'
import { storeToRefs } from 'pinia'
import { onShow } from '@dcloudio/uni-app'
import {
  userGetUserInfo
} from '@/api/user'
import { requireWorkspaceAccess } from '@/utils/workspace'
const main = useMainStore()
const { member, isLogin, isMerchantWorkspace, shopId } = storeToRefs(main)

const title = ref('我的')
const avatar = computed(() => {
	return isLogin.value && member.value.avatar ? member.value.avatar : '/static/images/mine/default.png'
})

onShow(() => {
	if (!requireWorkspaceAccess('/pages/mine/mine')) return
	getUserInfo()
})

const getUserInfo = async() => {
	if (isLogin.value && !isMerchantWorkspace.value) {
		let data = await userGetUserInfo();
		if (data) {
			main.SET_MEMBER(data);
		}
	}
}

const goBalance = () => {
	uni.navigateTo({ url: '/pages/components/pages/balance/bill?cate=0' })
}

const goOrders = () => {
	uni.switchTab({ url: '/pages/order/order' })
}

const goProfile = () => {
	uni.navigateTo({ url: '/pages/components/pages/mine/userinfo' })
}

const logout = () => {
	uni.navigateTo({ url: '/pages/components/pages/login/logout' })
}

const goCustomers = () => {
	uni.navigateTo({ url: '/pages/components/pages/merchant/customers' })
}
</script>

<style lang="scss" scoped>
.mine-page {
	padding: 24rpx;
}

.mine-user {
	display: flex;
	align-items: center;
	padding: 36rpx;
	margin-bottom: 24rpx;
	border-radius: 24rpx;
	background-color: $text-color-white;
	box-shadow: $box-shadow;

	&__avatar {
		width: 120rpx;
		height: 120rpx;
		margin-right: 28rpx;
		border-radius: $border-radius-circle;
	}

	&__name {
		margin-bottom: 12rpx;
		font-size: 36rpx;
		font-weight: 600;
		color: $text-color-base;
	}

	&__role {
		font-size: $font-size-sm;
		color: $text-color-assist;
	}
}

.mine-section {
	margin-bottom: 24rpx;
	padding: 28rpx;
	border-radius: 20rpx;
	background-color: $text-color-white;
	box-shadow: $box-shadow;

	&__title {
		margin-bottom: 20rpx;
		font-size: $font-size-lg;
		font-weight: 600;
		color: $text-color-base;
	}
}

.mine-assets {
	display: flex;
}

.mine-asset {
	flex: 1;
	padding: 24rpx;
	text-align: center;

	&__value {
		margin-bottom: 12rpx;
		font-size: 36rpx;
		font-weight: 600;
		color: $color-primary;
	}

	&__label {
		font-size: $font-size-sm;
		color: $text-color-assist;
	}
}

.mine-cell {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 24rpx 0;
	font-size: $font-size-base;
	color: $text-color-base;
	border-bottom: 1rpx solid $border-color;

	&:last-child {
		border-bottom: 0;
	}

	&--link {
		color: $text-color-base;
	}
}
</style>
