<template>
  <div class="min-h-screen flex items-center justify-center bg-white px-4">
    <div class="w-full max-w-sm p-8 rounded-lg border border-[#e5e5e5] bg-white">
      <!-- Brand -->
      <div class="text-center mb-8">
        <h2 class="text-2xl font-bold text-black mb-1">FreeImg</h2>
        <p class="text-[#999] text-sm mt-1">AI 创作平台</p>
      </div>

      <!-- Title -->
      <h1 class="text-xl font-bold text-black text-center mb-6">注册</h1>

      <!-- Form -->
      <form @submit.prevent="handleRegister" class="space-y-4">
        <div>
          <input v-model="form.username" type="text" placeholder="用户名"
            class="w-full h-11 px-4 rounded-lg bg-white border border-[#e5e5e5] text-sm text-black placeholder-[#999] outline-none focus:border-black transition-colors" />
        </div>
        <div>
          <input v-model="form.password" type="password" placeholder="密码（至少6位）"
            class="w-full h-11 px-4 rounded-lg bg-white border border-[#e5e5e5] text-sm text-black placeholder-[#999] outline-none focus:border-black transition-colors" />
        </div>
        <div>
          <input v-model="form.confirmPassword" type="password" placeholder="确认密码"
            class="w-full h-11 px-4 rounded-lg bg-white border border-[#e5e5e5] text-sm text-black placeholder-[#999] outline-none focus:border-black transition-colors" />
        </div>
        <div>
          <input v-model="form.inviteCode" type="text" placeholder="邀请码（可选，可跳过审批）"
            :readonly="inviteFromQuery"
            class="w-full h-11 px-4 rounded-lg bg-white border border-[#e5e5e5] text-sm text-black placeholder-[#999] outline-none focus:border-black transition-colors"
            :class="inviteFromQuery ? 'opacity-70 cursor-not-allowed' : ''" />
        </div>
        <!-- Turnstile -->
        <div v-if="turnstileVisible" class="flex justify-center">
          <div v-if="!turnstileRendered" class="flex items-center gap-2 py-2 text-[#999] text-xs">
            <svg class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/></svg>
            加载验证组件...
          </div>
          <div ref="turnstileRef"></div>
        </div>
        <button type="submit" :disabled="loading || !canSubmit"
          class="w-full h-11 rounded-full bg-black text-white text-sm font-medium flex items-center justify-center gap-2 mt-2 hover:bg-[#1a1a1a] transition-colors disabled:opacity-30">
          <svg v-if="loading" class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/></svg>
          {{ loading ? '注册中...' : '创建账号' }}
        </button>
      </form>

      <!-- Link -->
      <p class="text-center mt-6 text-[#666] text-sm">
        已有账号？
        <router-link to="/login" class="text-black hover:text-[#333] font-medium underline">登录</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { showToast } from '@/utils/request'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const form = reactive({ username: '', password: '', confirmPassword: '', inviteCode: '' })
const turnstileToken = ref('')
const turnstileRef = ref(null)
const turnstileWidgetId = ref(null)
const turnstileReady = ref(false)
const turnstileRendered = ref(false)
const turnstileVisible = ref(false)

const SITE_KEY = ref('')
const inviteFromQuery = computed(() => !!route.query.invite)
const canSubmit = computed(() => {
  if (!form.username || !form.password || !form.confirmPassword) return false
  if (form.password.length < 6) return false
  if (form.password !== form.confirmPassword) return false
  if (turnstileVisible.value && !turnstileReady.value) return false
  return true
})

onMounted(async () => {
  if (route.query.invite) {
    form.inviteCode = String(route.query.invite)
  }
  try {
    const res = await (await import('@/api/auth')).getTurnstileSiteKey()
    SITE_KEY.value = res.data?.siteKey || ''
  } catch (e) {}
  if (SITE_KEY.value) {
    turnstileVisible.value = true
    loadTurnstile()
  }
})

function loadTurnstile() {
  if (window.turnstile) {
    renderTurnstile()
    return
  }
  const script = document.createElement('script')
  script.src = 'https://challenges.cloudflare.com/turnstile/v0/api.js'
  script.async = true
  script.defer = true
  script.onload = () => renderTurnstile()
  document.head.appendChild(script)
}

function renderTurnstile() {
  if (!turnstileRef.value || !window.turnstile) return
  turnstileWidgetId.value = window.turnstile.render(turnstileRef.value, {
    sitekey: SITE_KEY.value,
    callback: (token) => {
      turnstileToken.value = token
      turnstileReady.value = true
    }
  })
  turnstileRendered.value = true
}

function resetTurnstile() {
  if (window.turnstile && turnstileWidgetId.value) {
    turnstileToken.value = ''
    window.turnstile.reset(turnstileWidgetId.value)
  }
}

async function handleRegister() {
  if (!form.username) { showToast('请输入用户名', 'error'); return }
  if (!form.password || form.password.length < 6) { showToast('密码至少6位', 'error'); return }
  if (form.password !== form.confirmPassword) { showToast('两次密码不一致', 'error'); return }
  loading.value = true
  try {
    await userStore.register(form.username, form.password, form.inviteCode, turnstileToken.value)
    showToast('注册成功', 'success')
    router.push('/login')
  } catch (e) {
    resetTurnstile()
  } finally {
    loading.value = false
  }
}
</script>
