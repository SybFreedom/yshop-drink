## Why

当前订单详情在部分端上对订单备注和支付方式展示不完整，影响顾客确认订单信息，也增加门店和客服排查成本。该信息已经是下单与支付过程中的核心业务上下文，应在订单详情中稳定展示。

## What Changes

- 在订单详情场景中补充订单备注展示能力
- 在订单详情场景中补充支付方式展示能力
- 对缺省值进行兼容处理，避免未填写备注或未完成支付时出现错误展示

## Capabilities

### New Capabilities

### Modified Capabilities
- `ordering`：订单详情需要展示备注与支付方式，并保证状态相关展示一致

## Impact

- 后端订单详情接口及其返回字段
- `yshop-drink-vue3` 订单详情相关页面
- `yshop-drink-uniapp-vue3` 订单详情相关页面
