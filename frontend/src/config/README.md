# 前端配置说明

## 1. 环境变量配置

### 文件说明
- `.env` - 默认配置（所有环境共享）
- `.env.development` - 开发环境配置
- `.env.test` - 测试环境配置
- `.env.production` - 生产环境配置

### 使用方法
1. 复制 `env.example` 为对应的 `.env` 文件
2. 根据实际环境修改配置值
3. 在代码中使用：`import.meta.env.VITE_XXX`

### 环境变量列表
- `VITE_API_BASE_URL` - API基础URL
- `VITE_WS_URL` - WebSocket URL
- `VITE_APP_TITLE` - 应用标题
- `VITE_APP_VERSION` - 应用版本
- `VITE_USE_MOCK` - 是否启用Mock数据
- `VITE_DEBUG` - 是否启用调试模式
- `VITE_SOURCE_MAP` - 是否启用Source Map
- `VITE_PORT` - 开发服务器端口
- `VITE_HOST` - 开发服务器主机

## 2. Vite配置

### 主要配置项
- **别名配置** - 路径别名（@, @components, @views等）
- **代理配置** - API和WebSocket代理
- **打包配置** - 代码分割、压缩、Source Map
- **插件配置** - Vue插件、其他插件

### 使用示例
```typescript
// 使用别名
import { useAuthStore } from '@/stores/auth'
import Component from '@components/MyComponent.vue'
```

## 3. Axios配置

### 功能特性
- **请求拦截器** - 自动添加Token、请求ID、时间戳
- **响应拦截器** - 统一错误处理、401自动跳转
- **请求取消** - 支持取消单个或所有请求
- **请求重试** - 自动重试失败的请求（网络错误、5xx错误）

### 使用示例
```typescript
import request, { cancelRequest, cancelAllRequests } from '@/api/request'

// 发送请求
const response = await request.get('/api/users')

// 取消请求
cancelRequest('/api/users', { id: 1 })

// 取消所有请求
cancelAllRequests()
```

## 4. 国际化配置

### 功能特性
- **中英文语言包** - 完整的中英文翻译
- **语言切换** - 支持动态切换语言
- **日期时间本地化** - 自动根据语言设置日期格式

### 使用示例
```vue
<template>
  <div>{{ $t('common.confirm') }}</div>
</template>

<script setup>
import { useI18n } from 'vue-i18n'
import { setLocale, toggleLocale } from '@/utils/i18n'

const { t } = useI18n()

// 切换语言
toggleLocale()

// 设置语言
setLocale('en')
</script>
```

### 日期时间本地化
```typescript
import dayjs, { formatDateTime, fromNow } from '@/utils/date'

// 格式化日期时间
formatDateTime(new Date(), 'YYYY-MM-DD HH:mm:ss')

// 相对时间
fromNow(new Date())
```

## 5. 主题配置

### 功能特性
- **Element Plus主题定制** - 自定义主题颜色
- **暗色模式** - 支持亮色/暗色主题切换
- **用户主题偏好** - 自动保存用户主题选择，支持系统主题跟随

### 使用示例
```typescript
import { setTheme, toggleTheme, initTheme } from '@/utils/theme'

// 初始化主题（在main.ts中调用）
initTheme()

// 切换主题
toggleTheme()

// 设置主题
setTheme('dark')

// 自定义主题颜色
setThemeColors({
  primaryColor: '#409eff',
  successColor: '#67c23a'
})
```

### 主题变量
在 `styles/variables.scss` 中定义主题变量，在 `styles/theme.scss` 中定义CSS变量。

## 配置最佳实践

1. **环境变量**
   - 敏感信息不要提交到版本控制
   - 使用 `.env.example` 作为模板
   - 生产环境使用环境变量而非配置文件

2. **Axios配置**
   - 统一错误处理
   - 合理使用请求取消避免内存泄漏
   - 根据实际需求调整重试策略

3. **国际化**
   - 所有用户可见文本使用i18n
   - 保持语言包结构一致
   - 日期时间格式跟随语言设置

4. **主题配置**
   - 提供亮色和暗色两种主题
   - 支持用户自定义主题颜色
   - 保存用户主题偏好

