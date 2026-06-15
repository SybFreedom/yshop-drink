<template>
	<layout>
		<uv-navbar :fixed="false" title="客户详情" left-arrow @leftClick="$onClickLeft" />
		<view class="merchant-page" v-if="customer.id">
			<view class="merchant-card merchant-user">
				<image class="merchant-user__avatar" :src="customer.avatar || '/static/images/mine/default.png'" mode="aspectFill"></image>
				<view class="merchant-user__info">
					<view class="merchant-user__name">{{ customer.nickname || customer.realName || '未命名顾客' }}</view>
					<view class="merchant-user__meta">手机号：{{ customer.mobile || '-' }}</view>
					<view class="merchant-user__meta">余额：￥{{ customer.nowMoney || 0 }}</view>
				</view>
			</view>

			<view class="merchant-card">
				<view class="merchant-cell">
					<text>会员等级</text>
					<text>{{ customer.level || 0 }}</text>
				</view>
				<view class="merchant-cell">
					<text>购买次数</text>
					<text>{{ customer.payCount || 0 }}</text>
				</view>
				<view class="merchant-cell">
					<text>创建时间</text>
					<text>{{ formatDateTime(customer.createTime) }}</text>
				</view>
			</view>

			<view class="merchant-card">
				<view class="merchant-action merchant-action--primary" @tap="openAssistedOrder">代客下单</view>
				<view class="merchant-action" @tap="openBills">余额流水</view>
				<view class="merchant-action" @tap="openBalance">调整余额</view>
				<view class="merchant-action" @tap="openOrders">客户订单</view>
			</view>
		</view>
	</layout>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { merchantCustomerDetail } from '@/api/merchant'
import { formatDateTime } from '@/utils/util'
import { requireWorkspaceAccess } from '@/utils/workspace'

const customer = ref({})
const customerId = ref('')

onLoad(async(option) => {
	if (!requireWorkspaceAccess('/pages/components/pages/merchant/customer-detail')) return
	customerId.value = option.id
	await getDetail()
})

onShow(() => {
	requireWorkspaceAccess('/pages/components/pages/merchant/customer-detail')
})

const getDetail = async() => {
	if (!customerId.value) return
	customer.value = await merchantCustomerDetail(customerId.value)
}

const openBills = () => {
	uni.navigateTo({ url: `/pages/components/pages/merchant/customer-bills?id=${customerId.value}` })
}

const openAssistedOrder = () => {
	uni.navigateTo({
		url: `/pages/components/pages/merchant/customer-assisted-order?id=${customerId.value}&nickname=${encodeURIComponent(customer.value.nickname || customer.value.realName || '')}`
	})
}

const openBalance = () => {
	uni.navigateTo({ url: `/pages/components/pages/merchant/customer-balance?id=${customerId.value}&nickname=${encodeURIComponent(customer.value.nickname || '')}` })
}

const openOrders = () => {
	uni.navigateTo({ url: `/pages/components/pages/merchant/customer-orders?id=${customerId.value}` })
}
</script>

<style lang="scss" scoped>
.merchant-page {
	padding: 24rpx;
}

.merchant-card {
	margin-bottom: 24rpx;
	padding: 28rpx;
	border-radius: 20rpx;
	background-color: $text-color-white;
	box-shadow: $box-shadow;
}

.merchant-user {
	display: flex;
	align-items: center;

	&__avatar {
		width: 120rpx;
		height: 120rpx;
		margin-right: 24rpx;
		border-radius: 50%;
	}

	&__info {
		flex: 1;
	}

	&__name {
		margin-bottom: 12rpx;
		font-size: 36rpx;
		font-weight: 600;
	}

	&__meta {
		margin-bottom: 8rpx;
		font-size: $font-size-sm;
		color: $text-color-assist;
	}
}

.merchant-cell, .merchant-action {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 24rpx 0;
	border-bottom: 1rpx solid $border-color;
}

.merchant-action {
	color: $text-color-base;

	&--primary {
		color: $color-primary;
		font-weight: 600;
	}
}

.merchant-cell:last-child,
.merchant-action:last-child {
	border-bottom: 0;
}
</style>
