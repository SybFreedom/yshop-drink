## MODIFIED Requirements

### Requirement: 会员资产必须可查询
系统 SHALL 允许顾客在角色化小程序工作台中查看自己的余额、余额变动记录、订单列表和订单详情，并且 MUST NOT 在顾客工作台展示优惠券、积分商城或充值等营销型入口。

#### Scenario: 顾客查看余额资产
- **GIVEN** 用户以顾客身份登录
- **WHEN** 用户进入顾客工作台或我的页面
- **THEN** 系统 SHALL 展示当前余额
- **AND** 顾客 SHALL 可以查看余额变动记录

#### Scenario: 顾客工作台隐藏营销资产
- **GIVEN** 用户以顾客身份登录
- **WHEN** 用户进入顾客工作台或我的页面
- **THEN** 系统 MUST NOT 展示优惠券入口
- **AND** 系统 MUST NOT 展示积分商城入口
- **AND** 系统 MUST NOT 展示充值入口

### Requirement: 优惠券使用必须满足条件
系统 SHALL 保留优惠券数据和校验能力，但在角色化小程序顾客工作台中 MUST NOT 暴露优惠券领取、优惠券列表或下单使用优惠券入口。

#### Scenario: 顾客工作台隐藏优惠券入口
- **GIVEN** 用户以顾客身份登录
- **WHEN** 用户进入首页、我的页面或服务菜单
- **THEN** 系统 MUST NOT 展示优惠券领取入口
- **AND** 系统 MUST NOT 展示我的优惠券入口

#### Scenario: 历史优惠券路径被拦截
- **GIVEN** 用户以顾客身份登录
- **WHEN** 用户通过历史路径访问优惠券页面
- **THEN** 系统 SHALL 重定向到顾客允许访问的只读页面

### Requirement: 积分兑换和充值结果必须留痕
系统 SHALL 保留历史积分兑换和充值记录的数据一致性，但在角色化小程序顾客工作台中 MUST NOT 暴露积分兑换或充值发起入口。

#### Scenario: 顾客工作台隐藏积分商城
- **GIVEN** 用户以顾客身份登录
- **WHEN** 用户进入小程序首页或我的页面
- **THEN** 系统 MUST NOT 展示积分商城入口
- **AND** 系统 MUST NOT 展示积分兑换入口

#### Scenario: 顾客工作台隐藏充值入口
- **GIVEN** 用户以顾客身份登录
- **WHEN** 用户进入小程序首页或我的页面
- **THEN** 系统 MUST NOT 展示充值入口
- **AND** 系统 MUST NOT 发起新的顾客端充值流程
