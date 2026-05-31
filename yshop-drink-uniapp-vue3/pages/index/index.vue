<template>
  <layout>
    <uv-sticky bg-color="#F5F5F5" offset-top="0" customNavHeight="0">
      <uv-navbar :fixed="false" :safeAreaInsetTop="true" height="0" bgColor="transparent" leftIcon="" />
      <blank size="5"></blank>
    </uv-sticky>

    <view class="container index-page">
			<view v-if="isMerchantWorkspace" class="workspace-card workspace-card--merchant">
				<view class="workspace-card__label">商家工作台</view>
				<view class="workspace-card__title">{{ member.shopName || '当前门店' }}</view>
				<view class="workspace-card__desc">账号：{{ member.nickname || member.username || '商家账号' }}</view>
			</view>

			<view v-else class="workspace-card">
				<view class="workspace-card__label">顾客工作台</view>
				<view class="workspace-card__title">您好，{{ isLogin ? member.nickname : '游客' }}</view>
				<view class="workspace-card__desc">仅提供余额、账单和订单查询</view>
			</view>

			<view v-if="isMerchantWorkspace" class="index-content">
				<view class="index-section">
					<view class="index-section__title">门店信息</view>
					<view class="index-cell">
						<text>门店编号</text>
						<text>{{ shopId || '-' }}</text>
					</view>
					<view class="index-cell">
						<text>门店名称</text>
						<text>{{ member.shopName || '未返回门店名称' }}</text>
					</view>
				</view>
				<view class="index-section">
					<view class="index-section__title">可用功能</view>
					<view class="index-grid">
						<view class="index-grid__item" @tap="goCustomers">
							<view class="index-grid__name">客户管理</view>
							<view class="index-grid__desc">查看顾客余额、订单和流水</view>
						</view>
						<view class="index-grid__item" @tap="goMine">
							<view class="index-grid__name">我的账号</view>
							<view class="index-grid__desc">查看账号与退出登录</view>
						</view>
					</view>
				</view>
			</view>

			<view v-else class="index-content">
				<view class="index-section">
					<view class="index-section__title">我的资产</view>
					<view class="index-grid">
						<view class="index-grid__item" @tap="goBalance">
							<view class="index-grid__value">￥{{ isLogin ? member.nowMoney || 0 : 0 }}</view>
							<view class="index-grid__name">余额</view>
							<view class="index-grid__desc">查看余额变动记录</view>
						</view>
						<view class="index-grid__item" @tap="goOrders">
							<view class="index-grid__value">订单</view>
							<view class="index-grid__name">订单列表</view>
							<view class="index-grid__desc">查看历史订单详情</view>
						</view>
					</view>
				</view>
				<view class="index-section">
					<view class="index-cell" @tap="goProfile">
						<text>个人资料</text>
						<text class="iconfont iconarrow-right"></text>
					</view>
				</view>
			</view>
		</view>
  </layout>
</template>

<script setup>
import { onShow } from '@dcloudio/uni-app'
import { storeToRefs } from 'pinia'
import { useMainStore } from '@/store/store'
import { requireWorkspaceAccess } from '@/utils/workspace'

const main = useMainStore()
const { member, isLogin, isMerchantWorkspace, shopId } = storeToRefs(main)

onShow(() => {
  requireWorkspaceAccess('/pages/index/index')
})

const goBalance = () => {
	uni.navigateTo({ url: '/pages/components/pages/balance/bill?cate=0' })
}

const goOrders = () => {
	uni.switchTab({ url: '/pages/order/order' })
}

const goProfile = () => {
	uni.navigateTo({ url: '/pages/components/pages/mine/userinfo' })
}

const goMine = () => {
	uni.switchTab({ url: '/pages/mine/mine' })
}

const goCustomers = () => {
	uni.navigateTo({ url: '/pages/components/pages/merchant/customers' })
}
</script>

<style lang="scss">
/* #ifdef H5 */
page {
	height: auto;
	min-height: 100%;
}
/* #endif */

.index-page {
	padding: 24rpx;
}

.workspace-card {
	padding: 44rpx;
	border-radius: 28rpx;
	color: $text-color-white;
	background: linear-gradient(135deg, #1d6f5f 0%, #50b17e 100%);
	box-shadow: $box-shadow;

	&--merchant {
		background: linear-gradient(135deg, #253247 0%, #6a7f95 100%);
	}

	&__label {
		font-size: $font-size-sm;
		opacity: 0.85;
		margin-bottom: 18rpx;
	}

	&__title {
		font-size: 42rpx;
		font-weight: 600;
		margin-bottom: 16rpx;
	}

	&__desc {
		font-size: $font-size-base;
		opacity: 0.9;
	}
}

.index-content {
	margin-top: 24rpx;
}

.index-section {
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

.index-grid {
	display: flex;
	gap: 20rpx;

	&__item {
		flex: 1;
		padding: 28rpx;
		border-radius: 18rpx;
		background-color: $bg-color;
	}

	&__value {
		margin-bottom: 14rpx;
		font-size: 36rpx;
		font-weight: 600;
		color: $color-primary;
	}

	&__name {
		margin-bottom: 8rpx;
		font-size: $font-size-base;
		color: $text-color-base;
	}

	&__desc {
		font-size: $font-size-sm;
		color: $text-color-assist;
	}
}

.index-cell {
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
}
</style>
