## Context

当前项目商品模型（`StoreProductDO`）已预留 `vipPrice` 会员价字段，后台商品表单也支持配置会员价。但顾客下单时，`AppStoreOrderServiceImpl.createOrder()` 始终按 SKU 的普通售价（`StoreProductAttrValueDO.price`）计算订单金额，会员身份不会带来任何价格优惠。同时，用户 `MemberUserDO.level` 字段存在但从未被定价逻辑使用，订单明细（`StoreOrderCartInfoDO`）和订单（`StoreOrderDO`）也缺少会员价相关字段。

这导致"配置了会员价但订单侧无感知"——商家无法通过会员价形成稳定复购激励，顾客也无法在下单和查单时确认自己是否真正享受了会员优惠。

## Goals / Non-Goals

**Goals:**
- 下单时自动判断用户会员身份，若商品配置了会员价则按会员价结算
- 订单明细快照记录会员折后价与商品原价，支持展示对比
- 订单层面新增 `vipDiscountPrice` 字段记录会员优惠总额，与 `couponPrice`、`deductionPrice` 并列
- 订单详情接口返回会员价相关信息，前后端一致展示
- 未配置会员价或非会员用户保持现有按普通售价结算的逻辑不变
- 商品和 SKU 表不做任何字段变更，复用现有 `StoreProductDO.vipPrice`

**Non-Goals:**
- 不新增会员等级配置表或等级体系
- 不改动后台商品管理表单（已有 vipPrice 输入）
- 不涉及优惠券、积分抵扣等其他优惠逻辑的组合重构
- 不改动商家代客下单（后续独立 change 覆盖）

## Decisions

### Decision 1: 商品级 vipPrice 实时计算，SKU/商品表不加字段

商品表（`StoreProductDO`）已有 `vipPrice` 字段。下单时实时读取即可，SKU 表（`StoreProductAttrValueDO`）不做任何改动。

- **理由**：会员价是商品级别的营销配置，与 SKU 无关。订单快照（明细 + order）负责留存当时的定价结果。

### Decision 2: 会员身份判断规则

使用 `MemberUserDO.level > 0` 作为会员判定条件。

- **理由**：`level` 字段已存在且含义明确（`tinyint NOT NULL DEFAULT '0' COMMENT '等级'`），无需新增表或字段。

### Decision 3: 订单明细快照（三字段）

在 `StoreOrderCartInfoDO` 中新增 `vipPrice` 和 `originalPrice` 两个字段，配合现有 `price` 完整记录定价快照。

| 字段 | 含义 | 会员订单（有会员价） | 会员订单（无会员价） | 非会员订单 |
|------|------|---------------------|---------------------|-----------|
| `price` | 成交价 | 会员价 | SKU售价 | SKU售价 |
| `vipPrice` | 会员价 | 商品 vipPrice | null | null |
| `originalPrice` | SKU 原价 | SKU售价 | null | null |

前端展示：`originalPrice` 划线 + `price`（= vipPrice）红色。

### Decision 4: 订单层面新增会员优惠总额字段

在 `StoreOrderDO` 中新增 `vipDiscountPrice` 字段，记录本单会员优惠总金额（原价总额 - 会员价总额），与 `couponPrice`、`deductionPrice` 并列。

- **理由**：`couponPrice` 记录优惠券折扣、`deductionPrice` 记录积分抵扣，会员优惠作为独立维度应有对应字段，便于对账、报表和退款处理。

### Decision 5: 商品无会员价时仍用普通售价

当 `StoreProductDO.vipPrice` 为 null 或 0 时，即使当前用户是会员，也按 SKU 普通售价结算。

- **理由**：vipPrice 是可选配置，商家可能只对部分商品设置会员价。不应因为用户是会员就强制打折。

## Risks / Trade-offs

- [Risk] `MemberUserDO.level` 判断过于简单，无法支持不同会员等级不同折扣。→ Mitigation: 当前阶段先满足"会员价"核心闭环，后续可扩展 level 阈值或独立的等级折扣表。
- [Risk] `vipDiscountPrice` 是明细聚合的冗余字段。→ Mitigation: 接受这份冗余，换取报表直读和退款直接引用。明细数据是源头，order 字段是缓存。
- [Risk] 会员价基于下单时刻的商品数据实时读取，商品改价后历史订单不受影响（快照机制天然保证）。

## Migration Plan

1. **数据库迁移**：
   - `yshop_store_order_cart_info` 新增 `vip_price decimal(8,2) DEFAULT NULL COMMENT '会员价'`
   - `yshop_store_order_cart_info` 新增 `original_price decimal(8,2) DEFAULT NULL COMMENT 'SKU原价，会员价订单记录原价用于展示划线对比'`
   - `yshop_store_order` 新增 `vip_discount_price decimal(8,2) DEFAULT NULL COMMENT '会员优惠总金额'`
2. **代码部署**：后端部署后会员价结算逻辑自动生效
3. **前端更新**：移动端和后台订单详情展示会员折后价对比

**Rollback 策略**：移除新增的两列，回滚代码到上一版本。历史订单数据不受影响。

## Open Questions

- 会员等级阈值是否需要可配置？（当前暂定 `level > 0`）
