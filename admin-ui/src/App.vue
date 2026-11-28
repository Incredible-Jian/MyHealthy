<template>
  <router-view /><ModuleAssistant v-if="showAssistant" :key="route.path" />
</template>

<script setup>
import ModuleAssistant from '@/components/ModuleAssistant.vue'
import { getToken } from '@/utils/auth'
import { useRoute } from 'vue-router'
const route=useRoute()
import useSettingsStore from '@/store/modules/settings'
import { handleThemeStyle } from '@/utils/theme'

const showAssistant=computed(()=>!['/login','/register'].includes(route.path) && Boolean(getToken()))
onMounted(() => {
  nextTick(() => {
    // 初始化主题样式
    handleThemeStyle(useSettingsStore().theme)
  })
})
</script>


