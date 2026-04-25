/// <reference types="vite/client" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}

interface ImportMetaEnv {
  readonly VITE_API_BASE_URL: string
  readonly VITE_APP_TITLE: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}

// 临时类型声明，解决依赖未安装时的类型检查问题
// 安装依赖后（npm install），这些声明将不再需要
declare module 'element-plus' {
  export const ElMessage: any
}

