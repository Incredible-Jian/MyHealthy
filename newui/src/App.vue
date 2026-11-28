<template>
  <div :class="{'health-application': /^\/(health-|simulator)/.test(route.path)}"><nav v-if="showAssistant && staff.roles.includes('healthyperson')" class="staff-nav" aria-label="健康师导航">
    <router-link to="/health-practitioner">健康师工作台</router-link>
    <router-link to="/health-consultation">排队接诊</router-link>
    <router-link to="/health-ai">AI 咨询</router-link>
  </nav><router-view /><ModuleAssistant v-if="showAssistant" :key="route.path" /></div>
</template>

<script setup>
import ModuleAssistant from '@/components/ModuleAssistant.vue'
import { getToken } from '@/utils/auth'
import {useRoute} from 'vue-router'
import '@/assets/styles/health-design.scss'
const route=useRoute()
import useSettingsStore from '@/store/modules/settings'
import { handleThemeStyle } from '@/utils/theme'

import useUserStore from '@/store/modules/user'
const staff=useUserStore()
const showAssistant=computed(()=>!['/login','/register'].includes(route.path) && Boolean(getToken()))
onMounted(() => {
  nextTick(() => {
    // 初始化主题样式
    handleThemeStyle(useSettingsStore().theme)
  })
})
</script>



<style scoped>
.staff-nav{display:flex;gap:20px;align-items:center;padding:12px 20px;background:white;border-bottom:1px solid #d4e5df;flex-wrap:wrap}
.staff-nav a{color:#29584d;font-weight:500}
.staff-nav .router-link-active{text-decoration:underline;text-underline-offset:5px}
</style>
