<template>
	<layout>
		<uv-navbar :fixed="false" title="代客下单" left-arrow @leftClick="$onClickLeft" />
		<view class="merchant-order-page">
			<view class="merchant-card merchant-order-user" v-if="customer.id">
				<view class="merchant-order-user__name">{{ customer.nickname || customer.realName || customerName || '顾客' }}</view>
				<view class="merchant-order-user__meta">当前余额：￥{{ customer.nowMoney || 0 }}</view>
				<view class="merchant-order-user__meta">会员等级：{{ customer.level || 0 }}</view>
			</view>

			<view class="merchant-card merchant-order-search">
				<uv-search
					v-model="keyword"
					placeholder="搜索商品"
					:showAction="true"
					actionText="搜索"
					@custom="searchGoods"
					@search="searchGoods"
				/>
			</view>

			<uv-empty v-if="!goods.length" mode="search"></uv-empty>

			<view v-for="category in goods" :key="category.id" class="merchant-card">
				<view class="merchant-order-section__title">{{ category.name }}</view>
				<view
					v-for="item in category.goodsList || []"
					:key="item.id"
					class="merchant-good"
					@tap="openGood(item)"
				>
					<image :src="item.image" class="merchant-good__thumb" mode="aspectFill"></image>
					<view class="merchant-good__info">
						<view class="merchant-good__name">{{ item.storeName }}</view>
						<view class="merchant-good__desc">{{ item.storeInfo || '暂无简介' }}</view>
						<view class="merchant-good__price">
							<text v-if="isMemberCustomer && item.vipPrice" class="merchant-good__price-original">￥{{ item.price }}</text>
							<text :class="{ 'merchant-good__price-member': isMemberCustomer && item.vipPrice }">
								￥{{ getDisplayPrice(item) }}
							</text>
						</view>
					</view>
					<view class="merchant-good__action">选规格</view>
				</view>
			</view>

			<view class="merchant-card" v-if="cart.length">
				<view class="merchant-order-section__title">已选商品</view>
				<view v-for="item in cart" :key="item.cartKey" class="merchant-cart">
					<view class="merchant-cart__info">
						<view class="merchant-cart__name">{{ item.name }}</view>
						<view class="merchant-cart__meta">{{ item.valueStr }}</view>
						<view class="merchant-cart__meta">￥{{ item.price }} / 份</view>
					</view>
					<view class="merchant-cart__right">
						<view class="merchant-cart__step">
							<button class="merchant-step-btn" size="mini" @tap.stop="changeCartNumber(item, -1)">-</button>
							<text class="merchant-cart__count">{{ item.number }}</text>
							<button class="merchant-step-btn merchant-step-btn--primary" size="mini" @tap.stop="changeCartNumber(item, 1)">+</button>
						</view>
						<view class="merchant-cart__subtotal">￥{{ formatPrice(item.price * item.number) }}</view>
					</view>
				</view>
			</view>

			<view class="merchant-card">
				<view class="merchant-order-section__title">订单备注</view>
				<textarea
					v-model="remark"
					class="merchant-order-remark"
					placeholder="可填写口味、少冰等备注"
					maxlength="200"
				></textarea>
			</view>

			<view class="merchant-order-footer">
				<view>
					<view class="merchant-order-footer__label">合计</view>
					<view class="merchant-order-footer__price">￥{{ formatPrice(totalPrice) }}</view>
				</view>
				<button class="merchant-order-footer__btn" :disabled="submitting || !cart.length" @tap="submitOrder">
					{{ submitting ? '提交中...' : '余额代客下单' }}
				</button>
			</view>
		</view>

		<uv-popup ref="popup" mode="bottom">
			<view class="merchant-spec">
				<view class="merchant-spec__header">
					<text class="merchant-spec__title">{{ good.storeName || '选择规格' }}</text>
					<text class="merchant-spec__close" @tap="closeGood">关闭</text>
				</view>
				<view class="merchant-spec__body" v-if="good.id">
					<image :src="good.image" class="merchant-spec__thumb" mode="aspectFill"></image>
					<view class="merchant-spec__price">
						<text v-if="isMemberCustomer && good.vipPrice" class="merchant-spec__price-original">￥{{ good.price }}</text>
						<text :class="{ 'merchant-spec__price-member': isMemberCustomer && good.vipPrice }">
							￥{{ getDisplayPrice(good) }}
						</text>
					</view>
					<view v-if="good.valueStr" class="merchant-spec__value">{{ good.valueStr }}</view>
					<view class="merchant-spec__stock">库存：{{ good.stock || 0 }}</view>
					<view v-for="(item, index) in good.productAttr || []" :key="index" class="merchant-spec__group">
						<view class="merchant-spec__group-title">{{ item.attrName }}</view>
						<view class="merchant-spec__group-values">
							<view
								v-for="(value, key) in item.attrValueArr"
								:key="key"
								class="merchant-spec__tag"
								:class="{ 'merchant-spec__tag--active': value === newValue[index] }"
								@tap="changePropertyDefault(index, key, false)"
							>
								{{ value }}
							</view>
						</view>
					</view>
					<view class="merchant-spec__step">
						<text>数量</text>
						<uv-number-box v-model="good.number" :min="1" :max="good.stock || 1"></uv-number-box>
					</view>
				</view>
				<view class="merchant-spec__footer">
					<button class="merchant-spec__btn" :disabled="!good.id || (good.stock || 0) <= 0" @tap="confirmGood">
						加入订单
					</button>
				</view>
			</view>
		</uv-popup>
	</layout>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import {
	merchantCustomerCreateOrder,
	merchantCustomerDetail,
	merchantCustomerGoodsList
} from '@/api/merchant'
import { requireWorkspaceAccess } from '@/utils/workspace'

const popup = ref(null)
const customerId = ref('')
const customerName = ref('')
const customer = ref({})
const goods = ref([])
const keyword = ref('')
const remark = ref('')
const submitting = ref(false)
const good = ref({})
const newValue = ref([])
const cart = ref([])

const isMemberCustomer = computed(() => Number(customer.value.level || 0) > 0)
const totalPrice = computed(() => cart.value.reduce((sum, item) => sum + Number(item.price) * Number(item.number), 0))

onLoad(async(option) => {
	if (!requireWorkspaceAccess('/pages/components/pages/merchant/customer-assisted-order')) return
	customerId.value = option.id || ''
	customerName.value = decodeURIComponent(option.nickname || '')
	await init()
})

onShow(() => {
	requireWorkspaceAccess('/pages/components/pages/merchant/customer-assisted-order')
})

const init = async() => {
	await Promise.all([getCustomer(), getGoodsList()])
}

const getCustomer = async() => {
	if (!customerId.value) return
	customer.value = await merchantCustomerDetail(customerId.value)
}

const getGoodsList = async() => {
	if (!customerId.value) return
	goods.value = await merchantCustomerGoodsList({
		customerId: customerId.value,
		keyword: keyword.value
	}) || []
}

const searchGoods = async() => {
	await getGoodsList()
}

const getDisplayPrice = (item) => {
	if (isMemberCustomer.value && item.vipPrice) {
		return formatPrice(item.vipPrice)
	}
	return formatPrice(item.price || 0)
}

const openGood = (item) => {
	good.value = JSON.parse(JSON.stringify({
		...item,
		number: 1
	}))
	initSingleSkuGood()
	changePropertyDefault(0, 0, true)
	if (popup.value) {
		popup.value.open()
	}
}

const closeGood = () => {
	if (popup.value) {
		popup.value.close()
	}
	good.value = {}
	newValue.value = []
}

const changePropertyDefault = (index, key, isDefault) => {
	if (!good.value.productAttr || !good.value.productAttr.length) {
		initSingleSkuGood()
		return
	}
	if (isDefault) {
		newValue.value = good.value.productAttr.map(item => item.attrValueArr[0])
	} else {
		newValue.value[index] = good.value.productAttr[index].attrValueArr[key]
	}

	let valueStr = newValue.value.join(',')
	let productValue = good.value.productValue[valueStr]
	if (!productValue) {
		const skuKey = [...newValue.value].sort((a, b) => a.localeCompare(b))
		valueStr = skuKey.join(',')
		productValue = good.value.productValue[valueStr]
	}
	if (!productValue) {
		return
	}

	good.value.number = 1
	good.value.price = parseFloat(productValue.price).toFixed(2)
	good.value.stock = productValue.stock
	good.value.image = productValue.image || good.value.image
	good.value.valueStr = valueStr
}

const initSingleSkuGood = () => {
	const productValueMap = good.value.productValue || {}
	const firstKey = Object.keys(productValueMap)[0]
	if (!firstKey) {
		return
	}
	const firstValue = productValueMap[firstKey]
	if (!firstValue) {
		return
	}
	good.value.price = parseFloat(firstValue.price).toFixed(2)
	good.value.stock = firstValue.stock
	good.value.image = firstValue.image || good.value.image
	good.value.valueStr = firstKey
}

const confirmGood = () => {
	if (!good.value.id) return
	if ((good.value.stock || 0) <= 0) {
		uni.showToast({ title: '商品库存不足', icon: 'none' })
		return
	}
	const cartKey = `${good.value.id}_${good.value.valueStr || 'default'}`
	const price = isMemberCustomer.value && good.value.vipPrice ? Number(good.value.vipPrice) : Number(good.value.price || 0)
	const existing = cart.value.find(item => item.cartKey === cartKey)
	if (existing) {
		existing.number += Number(good.value.number || 1)
	} else {
		cart.value.push({
			cartKey,
			id: good.value.id,
			name: good.value.storeName,
			image: good.value.image,
			valueStr: good.value.valueStr || '',
			number: Number(good.value.number || 1),
			price,
			originalPrice: Number(good.value.price || 0),
			vipPrice: isMemberCustomer.value ? good.value.vipPrice : null
		})
	}
	closeGood()
}

const changeCartNumber = (item, delta) => {
	const target = cart.value.find(cartItem => cartItem.cartKey === item.cartKey)
	if (!target) return
	target.number += delta
	if (target.number <= 0) {
		cart.value = cart.value.filter(cartItem => cartItem.cartKey !== item.cartKey)
	}
}

const submitOrder = async() => {
	if (!cart.value.length || submitting.value) return
	submitting.value = true
	try {
		const order = await merchantCustomerCreateOrder({
			customerId: customerId.value,
			productId: cart.value.map(item => String(item.id)),
			spec: cart.value.map(item => (item.valueStr || '').replace(/,/g, '|')),
			number: cart.value.map(item => String(item.number)),
			gettime: 0,
			remark: remark.value
		})
		uni.showToast({ title: '下单成功', icon: 'success' })
		uni.navigateTo({
			url: `/pages/components/pages/merchant/customer-order-detail?id=${order.id}`
		})
	} finally {
		submitting.value = false
	}
}

const formatPrice = (value) => {
	return Number(value || 0).toFixed(2)
}
</script>

<style lang="scss" scoped>
.merchant-order-page {
	padding: 24rpx 24rpx 200rpx;
}

.merchant-card {
	margin-bottom: 24rpx;
	padding: 28rpx;
	border-radius: 20rpx;
	background: #fff;
	box-shadow: $box-shadow;
}

.merchant-order-user {
	&__name {
		margin-bottom: 10rpx;
		font-size: 34rpx;
		font-weight: 600;
		color: $text-color-base;
	}

	&__meta {
		margin-bottom: 6rpx;
		font-size: $font-size-sm;
		color: $text-color-assist;
	}
}

.merchant-order-section__title {
	margin-bottom: 20rpx;
	font-size: 30rpx;
	font-weight: 600;
	color: $text-color-base;
}

.merchant-good,
.merchant-cart {
	display: flex;
	align-items: center;
	padding: 20rpx 0;
	border-bottom: 1rpx solid $border-color;
}

.merchant-good:last-child,
.merchant-cart:last-child {
	border-bottom: 0;
	padding-bottom: 0;
}

.merchant-good__thumb {
	width: 120rpx;
	height: 120rpx;
	margin-right: 20rpx;
	border-radius: 16rpx;
}

.merchant-good__info,
.merchant-cart__info {
	flex: 1;
	overflow: hidden;
}

.merchant-good__name,
.merchant-cart__name {
	margin-bottom: 8rpx;
	font-size: 30rpx;
	font-weight: 600;
	color: $text-color-base;
}

.merchant-good__desc,
.merchant-good__action,
.merchant-cart__meta {
	font-size: $font-size-sm;
	color: $text-color-assist;
}

.merchant-good__action {
	color: $color-primary;
}

.merchant-good__price,
.merchant-cart__subtotal {
	margin-top: 10rpx;
	font-size: 28rpx;
	font-weight: 600;
	color: $text-color-base;
}

.merchant-good__price-original,
.merchant-spec__price-original {
	margin-right: 10rpx;
	font-size: $font-size-sm;
	color: $text-color-assist;
	text-decoration: line-through;
}

.merchant-good__price-member,
.merchant-spec__price-member {
	color: #e4393c;
}

.merchant-cart__right {
	margin-left: 20rpx;
	text-align: right;
}

.merchant-cart__step {
	display: flex;
	align-items: center;
	justify-content: flex-end;
	margin-bottom: 12rpx;
}

.merchant-cart__count {
	min-width: 40rpx;
	margin: 0 16rpx;
	text-align: center;
}

.merchant-step-btn {
	min-width: 56rpx;
	height: 56rpx;
	line-height: 56rpx;
	padding: 0;
	border-radius: 12rpx;
	background: #f3f4f6;
	color: $text-color-base;

	&--primary {
		background: $color-primary;
		color: #fff;
	}
}

.merchant-order-remark {
	width: 100%;
	min-height: 140rpx;
	padding: 20rpx;
	border-radius: 16rpx;
	background: $bg-color;
	font-size: $font-size-base;
}

.merchant-order-footer {
	position: fixed;
	left: 24rpx;
	right: 24rpx;
	bottom: 24rpx;
	z-index: 20;
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 24rpx 28rpx;
	border-radius: 24rpx;
	background: #111827;
	box-shadow: 0 12rpx 40rpx rgba(17, 24, 39, 0.18);

	&__label {
		margin-bottom: 8rpx;
		font-size: $font-size-sm;
		color: rgba(255, 255, 255, 0.7);
	}

	&__price {
		font-size: 36rpx;
		font-weight: 700;
		color: #fff;
	}

	&__btn {
		margin: 0;
		padding: 0 36rpx;
		border-radius: 999rpx;
		background: $color-primary;
		color: #fff;
	}
}

.merchant-spec {
	padding: 32rpx 24rpx calc(24rpx + env(safe-area-inset-bottom));
	background: #fff;
	border-radius: 28rpx 28rpx 0 0;

	&__header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 24rpx;
	}

	&__title {
		font-size: 32rpx;
		font-weight: 600;
		color: $text-color-base;
	}

	&__close {
		font-size: $font-size-sm;
		color: $text-color-assist;
	}

	&__thumb {
		width: 180rpx;
		height: 180rpx;
		border-radius: 20rpx;
		margin-bottom: 20rpx;
	}

	&__price {
		margin-bottom: 10rpx;
		font-size: 32rpx;
		font-weight: 700;
		color: $text-color-base;
	}

	&__value,
	&__stock {
		margin-bottom: 12rpx;
		font-size: $font-size-sm;
		color: $text-color-assist;
	}

	&__group {
		margin-top: 24rpx;
	}

	&__group-title {
		margin-bottom: 16rpx;
		font-size: 28rpx;
		font-weight: 600;
		color: $text-color-base;
	}

	&__group-values {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
	}

	&__tag {
		padding: 14rpx 24rpx;
		border-radius: 999rpx;
		background: #f3f4f6;
		font-size: $font-size-sm;
		color: $text-color-base;

		&--active {
			background: rgba(9, 180, 241, 0.12);
			color: $color-primary;
		}
	}

	&__step {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-top: 32rpx;
	}

	&__footer {
		margin-top: 32rpx;
	}

	&__btn {
		border-radius: 999rpx;
		background: $color-primary;
		color: #fff;
	}
}
</style>
