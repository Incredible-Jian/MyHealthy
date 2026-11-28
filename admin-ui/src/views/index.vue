<template>
  <main class="console-home">
    <section class="welcome">
      <span>MyHealthy</span>
      <h1>健康管理控制台</h1>
      <p>从左侧菜单进入当前账号可用的管理页面。</p>
    </section>
    <section class="areas" aria-label="后台功能">
      <article v-for="area in areas" :key="area.title">
        <h2>{{ area.title }}</h2>
        <p>{{ area.detail }}</p>
      </article>
    </section>
  </main>
</template>

<script setup>
import { computed } from 'vue'
import useUserStore from '@/store/modules/user'
const user = useUserStore()
const areas = computed(() => [
  { title: '健康档案', detail: '查看患者档案、随访记录与健康报告。' },
  { title: '教学测量', detail: '查看测量记录与异常预警。' },
  { title: '商城管理', detail: '核对商品、订单和支付记录。' },
  ...(user.roles.includes('admin') ? [{ title: '系统管理', detail: '维护用户、角色及菜单权限。' }] : [])
])
</script>

<style scoped>
.console-home{padding:clamp(16px,4vw,48px);min-height:calc(100vh - 90px);background:#f3f8f6;color:#183b32}
.welcome{padding:clamp(24px,5vw,56px);background:#155548;color:white;border-radius:18px}
.welcome h1{font-size:clamp(26px,4vw,42px);margin:12px 0}
.areas{display:grid;grid-template-columns:repeat(auto-fit,minmax(210px,1fr));gap:16px;margin-top:24px}
article{background:white;border:1px solid #dbeae4;border-radius:14px;padding:20px}
article h2{font-size:18px;margin:0 0 8px}
</style>
