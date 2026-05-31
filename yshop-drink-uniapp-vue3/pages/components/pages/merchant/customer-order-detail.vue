<template>
	<layout>
		<uv-navbar :fixed="false" title="订单详情" left-arrow @leftClick="$onClickLeft" />
		<view class="merchant-page" v-if="order.id">
			<view class="merchant-card">
				<view class="merchant-section__title">顾客信息</view>
				<view class="merchant-cell"><text>昵称</text><text>{{ order.userRespVO?.nickname || '-' }}</text></view>
				<view class="merchant-cell"><text>手机号</text><text>{{ order.userRespVO?.mobile || '-' }}</text></view>
				<view class="merchant-cell"><text>订单状态</text><text>{{ order.statusStr || '-' }}</text></view>
			</view>

			<view class="merchant-card">
				<view class="merchant-section__title">商品信息</view>
				<view v-for="good in order.storeOrderCartInfoDOList || []" :key="good.id" class="merchant-good">
					<image :src="good.image" class="merchant-good__thumb" mode="aspectFill"></image>
					<view class="merchant-good__info">
						<view class="merchant-good__title">{{ good.title }}</view>
						<view class="merchant-good__meta">{{ good.spec }} · x{{ good.number }}</view>
					</view>
					<view class="merchant-good__price">
						<view v-if="good.vipPrice" class="merchant-good__origin">￥{{ good.originalPrice }}</view>
						<view :class="good.vipPrice ? 'merchant-good__deal merchant-good__deal--vip' : 'merchant-good__deal'">￥{{ good.price }}</view>
					</view>
				</view>
			</view>

			<view class="merchant-card">
				<view class="merchant-section__title">订单信息</view>
				<view class="merchant-cell"><text>订单号</text><text>{{ order.orderId }}</text></view>
				<view class="merchant-cell"><text>门店</text><text>{{ order.shopName || '-' }}</text></view>
				<view class="merchant-cell"><text>支付方式</text><text>{{ payTypeText(order.payType) }}</text></view>
				<view class="merchant-cell"><text>订单备注</text><text>{{ order.mark || '-' }}</text></view>
				<view class="merchant-cell"><text>商品总价</text><text>￥{{ order.totalPrice }}</text></view>
				<view class="merchant-cell"><text>实际支付</text><text>￥{{ order.payPrice }}</text></view>
				<view class="merchant-cell"><text>创建时间</text><text>{{ formatDateTime(order.createTime) }}</text></view>
			</view>
		</view>
	</layout>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { merchantCustomerOrderDetail } from '@/api/merchant'
import { formatDateTime } from '@/utils/util'
import { requireWorkspaceAccess } from '@/utils/workspace'

const order = ref({})

onLoad(async(option) => {
	if (!requireWorkspaceAccess('/pages/components/pages/merchant/customer-order-detail')) return
	order.value = await merchantCustomerOrderDetail(option.id)
})

onShow(() => {
	requireWorkspaceAccess('/pages/components/pages/merchant/customer-order-detail')
})

const payTypeText = (payType) => {
	if (payType === 'yue') return '余额支付'
	if (payType === 'weixin') return '微信支付'
	if (payType === 'alipay') return '支付宝支付'
	if (payType === 'cash') return '现金支付'
	return '--'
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

.merchant-section__title {
	margin-bottom: 20rpx;
	font-size: 30rpx;
	font-weight: 600;
}

.merchant-cell {
	display: flex;
	justify-content: space-between;
	align-items: flex-start;
	padding: 20rpx 0;
	border-bottom: 1rpx solid $border-color;
	font-size: $font-size-base;

	&:last-child {
		border-bottom: 0;
	}
}

.merchant-good {
	display: flex;
	align-items: center;
	padding: 20rpx 0;
	border-bottom: 1rpx solid $border-color;

	&:last-child {
		border-bottom: 0;
	}

	&__thumb {
		width: 96rpx;
		height: 96rpx;
		margin-right: 20rpx;
		border-radius: 12rpx;
	}

	&__info {
		flex: 1;
	}

	&__title {
		margin-bottom: 8rpx;
		font-size: 30rpx;
		font-weight: 600;
	}

	&__meta {
		font-size: $font-size-sm;
		color: $text-color-assist;
	}

	&__price {
		text-align: right;
	}

	&__origin {
		font-size: $font-size-sm;
		text-decoration: line-through;
		color: $text-color-assist;
	}

	&__deal {
		font-size: 30rpx;
		font-weight: 600;

		&--vip {
			color: #e4393c;
		}
	}
}
</style>
