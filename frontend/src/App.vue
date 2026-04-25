<template>
  <Layout v-if="showLayout" />
  <router-view v-else />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Layout from '@/components/Layout.vue'

const route = useRoute()

// 登录和注册页面不显示布局
const showLayout = computed(() => {
  return route.path !== '/login' && route.path !== '/register'
})
</script>

<style lang="scss">
#app {
  width: 100%;
  height: 100vh;
  margin: 0;
  padding: 0;
}
</style>

