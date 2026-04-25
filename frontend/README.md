# 实验室预约系统 - 前端

基于 Vue 3 + TypeScript + Vite 的前端项目

## 技术栈

- **Vue 3.4** - 渐进式JavaScript框架
- **TypeScript** - 类型安全的JavaScript超集
- **Vite 5.0** - 下一代前端构建工具
- **Vue Router 4.x** - 官方路由管理器
- **Pinia 2.x** - 新一代状态管理库
- **Element Plus** - 基于Vue 3的组件库
- **Axios** - HTTP客户端
- **ECharts 5.x** - 数据可视化图表库
- **Day.js** - 轻量级日期处理库
- **Vue-i18n** - 国际化插件
- **Sass/SCSS** - CSS预处理器
- **ESLint + Prettier** - 代码规范和格式化

## 项目结构

```
frontend/
├── src/
│   ├── api/              # API接口定义
│   ├── assets/           # 静态资源
│   ├── components/       # 公共组件
│   ├── router/           # 路由配置
│   ├── stores/           # Pinia状态管理
│   ├── types/            # TypeScript类型定义
│   ├── utils/            # 工具函数
│   ├── views/            # 页面组件
│   ├── styles/           # 全局样式
│   ├── App.vue           # 根组件
│   └── main.ts           # 入口文件
├── public/               # 公共静态资源
├── index.html            # HTML模板
├── vite.config.ts        # Vite配置
├── tsconfig.json         # TypeScript配置
├── .eslintrc.cjs         # ESLint配置
├── .prettierrc           # Prettier配置
└── package.json          # 项目依赖
```

## 环境要求

- Node.js >= 18.0.0
- npm >= 9.0.0 或 yarn >= 1.22.0 或 pnpm >= 8.0.0

## 安装依赖

```bash
npm install
# 或
yarn install
# 或
pnpm install
```

## 开发

```bash
npm run dev
# 或
yarn dev
# 或
pnpm dev
```

启动后访问: http://localhost:3000

## 构建

```bash
npm run build
# 或
yarn build
# 或
pnpm build
```

## 代码检查

```bash
npm run lint
# 或
yarn lint
# 或
pnpm lint
```

## 代码格式化

```bash
npm run format
# 或
yarn format
# 或
pnpm format
```

## 预览构建结果

```bash
npm run preview
# 或
yarn preview
# 或
pnpm preview
```

## 代理配置

开发环境已配置代理，API请求会自动转发到后端服务器（http://localhost:8080）

如需修改，请编辑 `vite.config.ts` 中的 `server.proxy` 配置

## 主要功能

- ✅ 用户登录/登出
- ✅ 路由守卫
- ✅ 状态管理（Pinia）
- ✅ HTTP请求拦截
- ✅ 国际化支持（中英文）
- ✅ 代码规范和格式化
- ✅ TypeScript类型支持

## 开发规范

1. 组件使用 `<script setup lang="ts">` 语法
2. 使用 TypeScript 进行类型定义
3. 遵循 ESLint 和 Prettier 规范
4. 组件命名使用 PascalCase
5. 文件命名使用 kebab-case
6. API 接口统一在 `src/api/` 目录管理
7. 公共组件放在 `src/components/` 目录
8. 页面组件放在 `src/views/` 目录

## 浏览器支持

- Chrome >= 87
- Firefox >= 78
- Safari >= 14
- Edge >= 88

## 许可证

Apache 2.0

