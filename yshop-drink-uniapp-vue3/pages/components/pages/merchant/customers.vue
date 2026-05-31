<template>
	<layout>
		<uv-navbar :fixed="false" title="客户管理" left-arrow @leftClick="$onClickLeft" />
		<view class="merchant-page">
			<view class="merchant-card merchant-search">
				<input v-model="keyword" class="merchant-search__input" placeholder="搜索昵称/姓名/手机号" @confirm="refreshList" />
				<button class="merchant-search__btn" size="mini" @tap="refreshList">搜索</button>
			</view>

			<view v-for="item in customers" :key="item.id" class="merchant-card merchant-customer" @tap="openDetail(item.id)">
				<image class="merchant-customer__avatar" :src="item.avatar || '/static/images/mine/default.png'" mode="aspectFill"></image>
				<view class="merchant-customer__info">
					<view class="merchant-customer__name">{{ item.nickname || item.realName || '未命名顾客' }}</view>
					<view class="merchant-customer__meta">{{ item.mobile || '-' }}</view>
					<view class="merchant-customer__meta">余额：￥{{ item.nowMoney || 0 }}</view>
				</view>
				<view class="merchant-customer__arrow">查看</view>
			</view>

			<uv-empty v-if="!loading && customers.length === 0" mode="list"></uv-empty>
		</view>
	</layout>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onReachBottom, onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { merchantCustomerPage } from '@/api/merchant'
import { requireWorkspaceAccess } from '@/utils/workspace'

const customers = ref([])
const keyword = ref('')
const pageNo = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

onLoad(() => {
	if (!requireWorkspaceAccess('/pages/components/pages/merchant/customers')) return
	refreshList()
})

onShow(() => {
	requireWorkspaceAccess('/pages/components/pages/merchant/customers')
})

onPullDownRefresh(() => {
	refreshList()
})

onReachBottom(() => {
	if (customers.value.length >= total.value) return
	getList()
})

const refreshList = () => {
	pageNo.value = 1
	customers.value = []
	getList()
}

const getList = async() => {
	if (loading.value) return
	loading.value = true
	try {
		const data = await merchantCustomerPage({
			pageNo: pageNo.value,
			pageSize: pageSize.value,
			keyword: keyword.value
		})
		total.value = data.total || 0
		customers.value = customers.value.concat(data.list || [])
		pageNo.value += 1
	} finally {
		loading.value = false
		uni.stopPullDownRefresh()
	}
}

const openDetail = (id) => {
	uni.navigateTo({ url: `/pages/components/pages/merchant/customer-detail?id=${id}` })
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

.merchant-search {
	display: flex;
	align-items: center;
	gap: 20rpx;

	&__input {
		flex: 1;
		height: 72rpx;
		padding: 0 24rpx;
		border-radius: 14rpx;
		background-color: $bg-color;
	}
}

.merchant-customer {
	display: flex;
	align-items: center;

	&__avatar {
		width: 96rpx;
		height: 96rpx;
		margin-right: 24rpx;
		border-radius: 50%;
	}

	&__info {
		flex: 1;
	}

	&__name {
		margin-bottom: 10rpx;
		font-size: 32rpx;
		font-weight: 600;
		color: $text-color-base;
	}

	&__meta {
		margin-bottom: 6rpx;
		font-size: $font-size-sm;
		color: $text-color-assist;
	}

	&__arrow {
		font-size: $font-size-sm;
		color: $color-primary;
	}
}
</style>
