<template>
	<layout>
		<uv-navbar :fixed="false" title="调整余额" left-arrow @leftClick="$onClickLeft" />
		<view class="merchant-page">
			<view class="merchant-card">
				<view class="merchant-title">顾客：{{ nickname || '未命名顾客' }}</view>
				<view class="merchant-type">
					<view class="merchant-type__item" :class="{ 'merchant-type__item--active': ptype === 1 }" @tap="ptype = 1">增加余额</view>
					<view class="merchant-type__item" :class="{ 'merchant-type__item--active': ptype === 0 }" @tap="ptype = 0">扣减余额</view>
				</view>
				<input v-model="money" class="merchant-input" type="digit" placeholder="请输入金额" />
				<textarea v-model="reason" class="merchant-textarea" maxlength="100" placeholder="请输入调整原因"></textarea>
				<button type="primary" class="merchant-submit" @tap="submit">提交</button>
			</view>
		</view>
	</layout>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { merchantCustomerBalanceUpdate } from '@/api/merchant'
import { requireWorkspaceAccess } from '@/utils/workspace'

const customerId = ref('')
const nickname = ref('')
const ptype = ref(1)
const money = ref('')
const reason = ref('')

onLoad((option) => {
	if (!requireWorkspaceAccess('/pages/components/pages/merchant/customer-balance')) return
	customerId.value = option.id
	nickname.value = option.nickname ? decodeURIComponent(option.nickname) : ''
})

onShow(() => {
	requireWorkspaceAccess('/pages/components/pages/merchant/customer-balance')
})

const submit = async() => {
	await merchantCustomerBalanceUpdate({
		customerId: customerId.value,
		ptype: ptype.value,
		money: money.value,
		reason: reason.value
	})
	uni.showToast({ title: '调整成功', icon: 'success' })
	setTimeout(() => {
		uni.navigateBack()
	}, 500)
}
</script>

<style lang="scss" scoped>
.merchant-page {
	padding: 24rpx;
}

.merchant-card {
	padding: 28rpx;
	border-radius: 20rpx;
	background-color: $text-color-white;
	box-shadow: $box-shadow;
}

.merchant-title {
	margin-bottom: 24rpx;
	font-size: 32rpx;
	font-weight: 600;
}

.merchant-type {
	display: flex;
	gap: 20rpx;
	margin-bottom: 24rpx;

	&__item {
		flex: 1;
		padding: 20rpx 0;
		text-align: center;
		border-radius: 14rpx;
		background-color: $bg-color;
		color: $text-color-assist;

		&--active {
			background-color: rgba(9, 180, 241, 0.12);
			color: $color-primary;
			font-weight: 600;
		}
	}
}

.merchant-input,
.merchant-textarea {
	width: 100%;
	margin-bottom: 24rpx;
	padding: 24rpx;
	border-radius: 16rpx;
	background-color: $bg-color;
}

.merchant-textarea {
	height: 220rpx;
}

.merchant-submit {
	border-radius: 40rpx;
}
</style>
