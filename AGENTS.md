# 仓库贡献指南

全局强约束：交互时全程使用中文。

## 项目结构与模块组织
本仓库是意象点餐系统的多项目工作区。

- `yshop-drink-boot3/`：Spring Boot 3 后端，按 Maven 多模块拆分，包含 `yshop-server`、`yshop-module-system`、`yshop-module-mall`，以及公共框架代码 `yshop-framework/`。
- `yshop-drink-vue3/`：Vue 3 + Vite 后台管理端。核心代码位于 `src/`，静态资源位于 `public/`，构建与规范配置集中在 `vite.config.ts`、`uno.config.ts` 及相关 lint 配置文件。
- `yshop-drink-uniapp-vue3/`：UniApp Vue 3 移动端。页面位于 `pages/`，通用组件位于 `components/`，公共工具位于 `utils/` 和 `config/`。
- `assets/`：README 截图和演示素材，不属于应用运行时资源。

## 构建、测试与开发命令
- 后端安装与打包：在 `yshop-drink-boot3/` 下执行 `mvn clean package -DskipTests`。
- 后端测试：在 `yshop-drink-boot3/` 下执行 `mvn test`。
- 后台依赖安装：在 `yshop-drink-vue3/` 下执行 `pnpm install`。
- 后台本地开发：执行 `pnpm dev`。
- 后台生产构建：执行 `pnpm build:prod`。
- 后台质量检查：执行 `pnpm ts:check`、`pnpm lint:eslint`、`pnpm lint:style`、`pnpm lint:format`。
- UniApp 客户端：先执行 `npm install` 安装依赖，再使用 HBuilderX 打开 `yshop-drink-uniapp-vue3/` 运行 H5 或微信小程序构建。

## 代码风格与命名规范
前端遵循 `.editorconfig` 与 Prettier 默认配置：2 空格缩进、LF 换行、100 列宽、单引号、无分号。提交前应执行仓库提供的 lint 命令。

Vue 单文件组件使用 `PascalCase`，例如 `UserForm.vue`；TS/JS 工具函数使用 `camelCase`；Pinia 模块统一放在 `src/store/modules/`。Java 代码遵循标准 Spring 命名，如 `*Controller`、`*Service`、`*ServiceImpl`、`*DO`、`*VO`。

## 测试规范
后端测试基于 Spring Boot Test、JUnit 和 Mockito。测试文件应放在各模块的 `src/test/java` 目录下，并使用 `*Test.java` 命名，例如 `AdminUserServiceImplTest.java`。

当前仓库未配置前端自动化测试运行器。涉及 UI 变更时，至少执行类型检查与 lint，并在提交说明中补充后台页面和 UniApp 流程的人工验证结果。

## 提交与合并请求规范
近期提交记录以简短、祈使句风格为主，且多使用中文，例如 `修复列表类型显示错误`、`coupon 优化`。每次提交应尽量只聚焦一个变更点，必要时在提交信息中点明影响模块。

PR 应包含简要说明、影响模块、配置或表结构变更、关联问题，以及 `yshop-drink-vue3` 或 `yshop-drink-uniapp-vue3` 的界面截图。若修改了 API、Redis 或 `application-*.yaml` 配置，需在描述中明确标注。
