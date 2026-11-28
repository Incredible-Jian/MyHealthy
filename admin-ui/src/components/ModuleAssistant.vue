<template>
  <el-button class="module-help" type="primary" round @click="open=true">模块助手</el-button>
  <el-dialog v-model="open" :title="section + '助手'" width="min(92vw, 510px)" append-to-body>
    <p>{{ guide }}</p>
    <el-input v-model="question" type="textarea" maxlength="600" show-word-limit placeholder="输入你想了解的操作" />
    <p>可附教学截图（PNG，最大 1 MB）。发送后，问题与选中的图片将提交至模型平台。</p>
    <input type="file" accept="image/png" :disabled="busy" @change="selectFile" />
    <p><el-button :disabled="busy" @click="preview">查看本地示例</el-button>
    <el-button :disabled="busy || !!file || !question.trim()" @click="askCoze">问 Coze（文字）</el-button><el-button type="primary" :loading="busy" :disabled="!question.trim()" @click="ask">发送图文请求</el-button></p>
    <p><el-button :disabled="busy || !question.trim() || !!file" @click="generateImage">用文字生成配图</el-button></p><img v-if="generated" :src="generated" alt="模型生成的配图" referrerpolicy="no-referrer" style="max-width:100%" @error="result='图片地址已失效或暂时无法载入'" /><p aria-live="polite" style="white-space:pre-wrap">{{ busy ? '等待模型平台返回…' : result }}</p>
  </el-dialog>
</template>
<script setup>
import {ref, computed} from 'vue'
import {useRoute} from 'vue-router'
import request from '@/utils/request'
const route=useRoute(), open=ref(false), busy=ref(false), question=ref(''), result=ref(''), file=ref(null)
const topics=[
  [/shop|payment|secgoods|secorder|secpay/, '商城与支付','打开商品详情查看库存和价格。预留后进入本人订单，刷新订单状态核对结算结果。'],
  [/practitioner|records/, '档案与报告','选择本人或已绑定的患者，查看测量时间和随访记录。报告先保存为草稿，再由健康师审核。'],
  [/simulator|health-home/, '测量与趋势','选择血糖模拟并保存，回到首页选择血糖曲线，按时间和单位核对新记录。'],
  [/consultation|health-ai|knowledge/, '咨询服务','患者申请问询后进入队列。健康师在独立登录窗口接诊，双方即可发送消息。']
]
const topic=computed(()=>topics.find(([r])=>r.test(route.path)) || [null,'后台管理','在用户管理查看演示账号，在角色管理核对菜单权限，再用对应角色登录验证。'])
const section=computed(()=>topic.value[1]),guide=computed(()=>topic.value[2])
function preview(){result.value='本地操作示例\n'+guide.value}
function selectFile(event){
  const f=event.target.files[0]
  file.value=null
  if(!f)return
  if(f.type!=='image/png'||f.size>1048576){event.target.value='';result.value='请选择 1 MB 以内的 PNG 文件';return}
  file.value=f
}
function readFile(f){return new Promise((resolve,reject)=>{const reader=new FileReader();reader.onload=()=>resolve(reader.result);reader.onerror=reject;reader.readAsDataURL(f)})}
const generated=ref('')
async function generateImage(){
  busy.value=true
  generated.value=''
  try{
    const reply=await request({url:'/health/module-assistant/image',method:'post',timeout:165000,headers:{repeatSubmit:false},data:{question:question.value.trim()}})
    generated.value=reply.image
    result.value='生成模型 · qwen-image-3.0-pro'
  }catch{result.value='本次没有取得生成图片。'}
  finally{busy.value=false}
}
async function askCoze(){
  busy.value=true
  try{
    const reply=await request({url:'/health/ai/consult',method:'post',timeout:75000,headers:{repeatSubmit:false},data:{question:section.value+'。'+question.value.trim()}})
    result.value=reply.data?.source==='coze' && reply.data?.answer ? 'Coze 回复\n'+reply.data.answer : '本次没有取得 Coze 回答'
  }catch{result.value='Coze 未返回回答，可重试或查看本地示例。'}
  finally{busy.value=false}
}
async function ask(){
  busy.value=true
  try{
    const image=file.value?await readFile(file.value):''
    const data=await request({url:'/health/module-assistant',method:'post',timeout:55000,headers:{repeatSubmit:false},data:{module:section.value,question:question.value.trim(),image}})
    result.value='模型回复 · '+data.model+'\n'+data.answer
  }catch{result.value='本次请求没有取得模型回复。可以重试，或查看本地操作示例。'}
  finally{busy.value=false}
}
</script>
<style scoped>.module-help{position:fixed;right:18px;bottom:76px;z-index:1001}</style>


