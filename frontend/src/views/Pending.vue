<template>
  <div class="min-h-screen flex items-center justify-center bg-white px-4">
    <div class="w-full max-w-sm p-8 rounded-2xl shadow-[0_1px_3px_rgba(0,0,0,0.08)] bg-white text-center">
      <!-- Icon -->
      <div class="w-16 h-16 rounded-2xl bg-[#f8f9fa] border border-[#e8eaed] flex items-center justify-center mx-auto mb-6">
        <svg class="w-8 h-8 text-[#f59e0b]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5">
          <path stroke-linecap="round" stroke-linejoin="round" d="M12 6v6h4.5m4.5 0a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
      </div>

      <!-- Title -->
      <h1 class="text-xl font-bold text-[#1f1f1f] mb-3">审核中</h1>

      <!-- Description -->
      <p class="text-[#5f6368] text-sm leading-relaxed mb-8">
        您的注册申请已提交，请等待管理员审批通过后即可开始使用。
      </p>

      <!-- Logout Button -->
      <button @click="handleLogout"
        class="px-6 py-2.5 rounded-full text-sm text-[#5f6368] hover:bg-[#f1f3f4] transition-colors cursor-pointer">
        退出登录
      </button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

async function handleLogout() {
  await userStore.logout()
  router.push('/login')
}
</script>
