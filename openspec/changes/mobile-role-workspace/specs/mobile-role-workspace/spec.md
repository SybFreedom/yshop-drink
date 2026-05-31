## ADDED Requirements

### Requirement: 用户必须选择登录身份
系统 SHALL 在未登录且没有可恢复工作台会话时，要求用户选择顾客登录或商家登录，并且 SHALL 仅执行用户所选身份对应的登录链路。

#### Scenario: 未登录用户选择顾客登录
- **GIVEN** 用户本地不存在有效 token 和 `workspaceRole`
- **WHEN** 用户选择顾客登录
- **THEN** 系统 SHALL 执行会员登录链路
- **AND** 登录成功后 SHALL 返回并保存 `workspaceRole=customer`

#### Scenario: 未登录用户选择商家登录
- **GIVEN** 用户本地不存在有效 token 和 `workspaceRole`
- **WHEN** 用户选择商家登录
- **THEN** 系统 SHALL 执行商家登录链路
- **AND** 登录成功后 SHALL 返回并保存 `workspaceRole=merchant`

#### Scenario: 启动时不得自动猜测身份
- **GIVEN** 用户本地不存在有效 token 和 `workspaceRole`
- **WHEN** 用户打开小程序
- **THEN** 系统 MUST NOT 自动进入顾客登录链路
- **AND** 系统 SHALL 展示身份选择入口

### Requirement: 工作台必须按身份恢复
系统 SHALL 在存在有效 token 和 `workspaceRole` 时恢复上次登录身份，并进入对应工作台。

#### Scenario: 恢复顾客工作台
- **GIVEN** 本地存在有效 token
- **AND** 本地保存的 `workspaceRole` 为 `customer`
- **WHEN** 用户打开小程序
- **THEN** 系统 SHALL 恢复顾客登录态
- **AND** 系统 SHALL 展示顾客工作台

#### Scenario: 恢复商家工作台
- **GIVEN** 本地存在有效 token
- **AND** 本地保存的 `workspaceRole` 为 `merchant`
- **WHEN** 用户打开小程序
- **THEN** 系统 SHALL 恢复商家登录态
- **AND** 系统 SHALL 展示商家工作台

### Requirement: 商家身份必须来自后台管理员身份
系统 SHALL 基于后台 `ADMIN` 用户及其门店范围生成商家工作台身份，并在登录结果中返回 `workspaceRole`、`userType` 和 `shopId`。

#### Scenario: 商家登录成功
- **GIVEN** 用户通过商家登录入口提交有效后台管理员凭证
- **WHEN** 后端完成身份校验
- **THEN** 登录结果 SHALL 包含 `workspaceRole=merchant`
- **AND** 登录结果 SHALL 包含 `userType=2`
- **AND** 登录结果 SHALL 包含该管理员可操作的 `shopId`

#### Scenario: 顾客字段不得推断商家身份
- **GIVEN** 用户仅具备会员登录信息
- **WHEN** 系统判断工作台身份
- **THEN** 系统 MUST NOT 使用 `loginType`、`checkStatus` 或前端本地配置推断商家身份

### Requirement: 顾客和商家登录态必须隔离
系统 SHALL 将顾客和商家作为独立登录态处理，并要求用户通过退出登录和重新登录切换身份。

#### Scenario: 商家查看顾客功能前必须重新登录
- **GIVEN** 用户当前以商家身份登录
- **WHEN** 用户需要访问顾客工作台功能
- **THEN** 系统 SHALL 要求用户退出当前登录态
- **AND** 系统 SHALL 要求用户重新选择顾客登录

#### Scenario: 退出登录清理身份缓存
- **WHEN** 用户退出登录
- **THEN** 系统 SHALL 清理 token、用户信息、工作台角色、购物车、门店和角色缓存
- **AND** 下次进入时 SHALL 重新展示身份选择入口

### Requirement: 工作台入口必须按身份隔离
系统 SHALL 根据 `workspaceRole` 展示不同首页、导航和菜单入口。

#### Scenario: 顾客进入顾客工作台
- **GIVEN** 用户以顾客身份登录
- **WHEN** 用户进入首页或我的页面
- **THEN** 系统 SHALL 仅展示顾客可用的只读入口
- **AND** 系统 MUST NOT 展示点餐、购物车、下单、优惠券、积分商城或充值入口

#### Scenario: 商家进入商家工作台
- **GIVEN** 用户以商家身份登录
- **WHEN** 用户进入首页或我的页面
- **THEN** 系统 SHALL 展示商家工作台首页、当前门店信息、我的账号和退出登录入口
- **AND** 系统 MUST NOT 展示顾客余额、顾客订单或顾客营销入口

### Requirement: 非授权页面必须轻量重定向
系统 SHALL 保留静态 TabBar 页面声明，并在用户访问当前身份不允许的页面时执行轻量重定向。

#### Scenario: 顾客访问交易页面
- **GIVEN** 用户以顾客身份登录
- **WHEN** 用户访问点餐、购物车、支付、优惠券、积分商城或充值页面
- **THEN** 系统 SHALL 重定向到顾客允许访问的只读页面

#### Scenario: 商家访问顾客页面
- **GIVEN** 用户以商家身份登录
- **WHEN** 用户访问顾客专用页面
- **THEN** 系统 SHALL 重定向到商家工作台首页
