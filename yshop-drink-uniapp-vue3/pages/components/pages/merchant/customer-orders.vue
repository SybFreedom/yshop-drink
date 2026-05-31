<template>
	<layout>
		<uv-navbar :fixed="false" title="客户订单" left-arrow @leftClick="$onClickLeft" />
		<view class="merchant-page">
			<view v-for="item in orders" :key="item.id" class="merchant-card" @tap="openDetail(item.id)">
				<view class="merchant-order">
					<view>
						<view class="merchant-order__title">订单号：{{ item.orderId }}</view>
						<view class="merchant-order__meta">门店：{{ item.shopName || '-' }}</view>
						<view class="merchant-order__meta">{{ formatDateTime(item.createTime) }}</view>
					</view>
					<view class="merchant-order__right">
						<view class="merchant-order__status">{{ item.statusStr }}</view>
						<view class="merchant-order__price">￥{{ item.payPrice }}</view>
					</view>
				</view>
			</view>
			<uv-empty v-if="!loading && orders.length === 0" mode="order"></uv-empty>
		</view>
	</layout>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onReachBottom, onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { merchantCustomerOrderPage } from '@/api/merchant'
import { formatDateTime } from '@/utils/util'
import { requireWorkspaceAccess } from '@/utils/workspace'

const customerId = ref('')
const orders = ref([])
const pageNo = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

onLoad((option) => {
	if (!requireWorkspaceAccess('/pages/components/pages/merchant/customer-orders')) return
	customerId.value = option.id
	refreshList()
})

onShow(() => {
	requireWorkspaceAccess('/pages/components/pages/merchant/customer-orders')
})

onPullDownRefresh(() => {
	refreshList()
})

onReachBottom(() => {
	if (orders.value.length >= total.value) return
	getList()
})

const refreshList = () => {
	pageNo.value = 1
	orders.value = []
	getList()
}

const getList = async() => {
	if (loading.value || !customerId.value) return
	loading.value = true
	try {
		const data = await merchantCustomerOrderPage({
			customerId: customerId.value,
			pageNo: pageNo.value,
			pageSize: pageSize.value
		})
		total.value = data.total || 0
		orders.value = orders.value.concat(data.list || [])
		pageNo.value += 1
	} finally {
		loading.value = false
		uni.stopPullDownRefresh()
	}
}

const openDetail = (id) => {
	uni.navigateTo({ url: `/pages/components/pages/merchant/customer-order-detail?id=${id}` })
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

.merchant-order {
	display: flex;
	justify-content: space-between;
	align-items: center;

	&__title {
		margin-bottom: 8rpx;
		font-size: 30rpx;
		font-weight: 600;
	}

	&__meta,
	&__status {
		margin-bottom: 6rpx;
		font-size: $font-size-sm;
		color: $text-color-assist;
	}

	&__right {
		text-align: right;
	}

	&__price {
		font-size: 32rpx;
		font-weight: 600;
		color: $color-primary;
	}
}
</style>
