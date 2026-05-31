## 1. 数据库与数据模型

- [x] 1.1 `yshop_store_order_cart_info` 新增 `vip_price` — 已执行：`ALTER TABLE yshop_store_order_cart_info ADD COLUMN vip_price decimal(8,2) DEFAULT NULL COMMENT '会员价';`
- [x] 1.2 `yshop_store_order_cart_info` 新增 `original_price` — 已执行：`ALTER TABLE yshop_store_order_cart_info ADD COLUMN original_price decimal(8,2) DEFAULT NULL COMMENT 'SKU原价';`
- [x] 1.3 `StoreOrderCartInfoDO` 新增 `vipPrice` + `originalPrice` 字段
- [x] 1.4 `StoreOrderDO` 新增 `vipDiscountPrice` 字段（订单级会员优惠总额）— 已执行 SQL
- [x] 1.5 商品和 SKU 表零改动，复用现有 `StoreProductDO.vipPrice`

## 2. 下单结算逻辑

- [x] 2.1 `createOrder()` 中根据 `MemberUserDO.level > 0` 判断会员身份
- [x] 2.2 会员+商品 vipPrice>0 时使用 vipPrice 计算 sumPrice，并累计 vipDiscountPrice
- [x] 2.3 `saveCartInfo()` 会员价商品设置 price=vipPrice、vipPrice=原价
- [x] 2.4 非会员或无 vipPrice 时保持现逻辑

## 3. 订单详情展示

- [x] 3.1 后台 `OrderDetail.vue`：vipPrice 不为空时展示划线原价 + 红字会员价
- [x] 3.2 移动端 `detail.vue`：vipPrice 不为空时展示划线原价 + 红字会员价

## 4. 验证

- [x] 4.1 验证会员用户购买有会员价商品时订单按会员价结算
- [x] 4.2 验证会员用户购买无会员价商品时订单按普通售价结算
- [x] 4.3 验证非会员用户购买有会员价商品时订单按普通售价结算
- [x] 4.4 验证订单详情中会员价商品正确展示原价与成交价对比
