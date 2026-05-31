## MODIFIED Requirements

### Requirement: 顾客可以创建订单
系统 SHALL 在角色化小程序工作台中移除顾客移动端直接创建订单的入口，并且 MUST 阻止顾客工作台通过隐藏路径继续创建订单。订单创建能力后续 SHALL 由独立的商家代客下单变更定义。

#### Scenario: 顾客工作台隐藏下单入口
- **GIVEN** 用户以顾客身份登录
- **WHEN** 用户进入小程序工作台
- **THEN** 系统 MUST NOT 展示点餐、购物车或提交订单入口

#### Scenario: 顾客访问历史下单路径
- **GIVEN** 用户以顾客身份登录
- **WHEN** 用户通过历史链接、分享路径或手工跳转访问下单页面
- **THEN** 系统 SHALL 重定向到顾客允许访问的只读页面
- **AND** 系统 MUST NOT 创建新订单

#### Scenario: 商品不可售时阻止提交
- **GIVEN** 非顾客工作台的订单创建能力在后续变更中被允许使用
- **WHEN** 商品已下架、库存不足或不属于当前门店可售范围
- **THEN** 系统 SHALL 拒绝创建订单
- **AND** 返回明确的失败原因

## ADDED Requirements

### Requirement: 顾客必须可以查询自己的订单
系统 SHALL 允许顾客在只读工作台中查看自己的订单列表和订单详情。

#### Scenario: 顾客查看订单列表
- **GIVEN** 用户以顾客身份登录
- **WHEN** 用户进入订单页面
- **THEN** 系统 SHALL 展示该顾客自己的订单列表
- **AND** 系统 MUST NOT 展示创建订单或支付入口

#### Scenario: 顾客查看订单详情
- **GIVEN** 用户以顾客身份登录
- **WHEN** 用户打开自己的订单详情
- **THEN** 系统 SHALL 展示订单明细、金额、状态和门店信息
- **AND** 系统 MUST NOT 展示再次下单或继续支付入口
