<template>
	<layout>
		<uv-navbar :fixed="false" title="余额流水" left-arrow @leftClick="$onClickLeft" />
		<view class="merchant-page">
			<view v-for="item in bills" :key="item.id" class="merchant-card">
				<view class="merchant-bill">
					<view>
						<view class="merchant-bill__title">{{ item.title }}</view>
						<view class="merchant-bill__mark">{{ item.mark || '-' }}</view>
					</view>
					<view class="merchant-bill__amount" :class="item.pm === 1 ? 'merchant-bill__amount--plus' : 'merchant-bill__amount--minus'">
						{{ item.pm === 1 ? '+' : '-' }}￥{{ item.number }}
					</view>
				</view>
				<view class="merchant-bill__time">{{ formatDateTime(item.createTime) }} · 余额 {{ item.balance }}</view>
			</view>
			<uv-empty v-if="!loading && bills.length === 0" mode="list"></uv-empty>
		</view>
	</layout>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onReachBottom, onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { merchantCustomerBillPage } from '@/api/merchant'
import { formatDateTime } from '@/utils/util'
import { requireWorkspaceAccess } from '@/utils/workspace'

const customerId = ref('')
const bills = ref([])
const pageNo = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

onLoad((option) => {
	if (!requireWorkspaceAccess('/pages/components/pages/merchant/customer-bills')) return
	customerId.value = option.id
	refreshList()
})

onShow(() => {
	requireWorkspaceAccess('/pages/components/pages/merchant/customer-bills')
})

onPullDownRefresh(() => {
	refreshList()
})

onReachBottom(() => {
	if (bills.value.length >= total.value) return
	getList()
})

const refreshList = () => {
	pageNo.value = 1
	bills.value = []
	getList()
}

const getList = async() => {
	if (loading.value || !customerId.value) return
	loading.value = true
	try {
		const data = await merchantCustomerBillPage({
			customerId: customerId.value,
			pageNo: pageNo.value,
			pageSize: pageSize.value
		})
		total.value = data.total || 0
		bills.value = bills.value.concat(data.list || [])
		pageNo.value += 1
	} finally {
		loading.value = false
		uni.stopPullDownRefresh()
	}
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

.merchant-bill {
	display: flex;
	justify-content: space-between;
	align-items: flex-start;

	&__title {
		margin-bottom: 8rpx;
		font-size: 30rpx;
		font-weight: 600;
	}

	&__mark,
	&__time {
		font-size: $font-size-sm;
		color: $text-color-assist;
	}

	&__amount {
		font-size: 30rpx;
		font-weight: 600;

		&--plus {
			color: #1d9f63;
		}

		&--minus {
			color: #d5544f;
		}
	}
}
</style>
