<template>
  <header class="fixed top-0 left-0 right-0 z-50 h-14 bg-white/80 backdrop-blur-md">
    <div class="max-w-[1440px] mx-auto px-4 md:px-6">
      <div class="flex items-center justify-between h-14">

        <!-- Logo -->
        <router-link to="/" class="flex items-center shrink-0">
          <span class="text-base font-extrabold tracking-tight text-black">FreeImg</span>
        </router-link>

        <!-- Center: Nav Links (hidden on mobile) -->
        <nav class="hidden md:flex items-center gap-6 flex-1 justify-center">
          <router-link
            v-for="link in visibleLinks" :key="link.to" :to="link.to"
            class="text-[14px] font-medium text-[#666] hover:text-black transition-colors duration-200 whitespace-nowrap"
            active-class="!text-black"
          >
            {{ link.label }}
          </router-link>
        </nav>

        <!-- Right: Actions -->
        <div class="flex items-center gap-3 shrink-0">
          <template v-if="userStore.isLoggedIn">
            <div class="relative" ref="dropdownRef">
              <button class="flex items-center cursor-pointer" @click="dropdownOpen = !dropdownOpen">
                <div class="w-8 h-8 rounded-full overflow-hidden" v-html="avatarSvg"></div>
              </button>
              <Transition enter-active-class="transition ease-out duration-150" enter-from-class="opacity-0 scale-95 -translate-y-1" enter-to-class="opacity-100 scale-100 translate-y-0" leave-active-class="transition ease-in duration-100" leave-from-class="opacity-100 scale-100" leave-to-class="opacity-0 scale-95">
                <div v-if="dropdownOpen"
                  class="absolute right-0 mt-2 w-56 bg-white border border-[#e5e5e5] rounded-lg shadow-md py-2 z-50"
                  @click="dropdownOpen = false">
                  <div class="px-4 py-3 mb-1 border-b border-[#e5e5e5]">
                    <p class="text-[14px] font-medium text-black truncate">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</p>
                    <p class="text-[12px] text-[#999] mt-0.5">{{ userStore.isAdmin ? '管理员' : '创作者' }}</p>
                  </div>
                  <!-- Mobile nav links in dropdown -->
                  <router-link v-for="link in visibleLinks" :key="link.to" :to="link.to" class="dd-item md:hidden">
                    <span v-if="link.icon" class="text-[#666]" v-html="link.icon"></span>
                    <span v-else class="w-4 h-4"></span>
                    {{ link.label }}
                  </router-link>
                  <div class="md:hidden my-1.5 h-px bg-[#e5e5e5]"></div>
                  <button v-if="userStore.isAdmin" @click="$router.push('/admin')" class="dd-item">
                    <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M10.343 3.94c.09-.542.56-.94 1.11-.94h1.093c.55 0 1.02.398 1.11.94l.149.894c.07.424.384.764.78.93.398.164.855.142 1.205-.108l.737-.527a1.125 1.125 0 011.45.12l.773.774c.39.389.44 1.002.12 1.45l-.527.737c-.25.35-.272.806-.107 1.204.165.397.505.71.93.78l.893.15c.543.09.94.56.94 1.109v1.094c0 .55-.397 1.02-.94 1.11l-.893.149c-.425.07-.765.383-.93.78-.165.398-.143.854.107 1.204l.527.738c.32.447.269 1.06-.12 1.45l-.774.773a1.125 1.125 0 01-1.449.12l-.738-.527c-.35-.25-.806-.272-1.203-.107-.397.165-.71.505-.781.929l-.149.894c-.09.542-.56.94-1.11.94h-1.094c-.55 0-1.019-.398-1.11-.94l-.148-.894c-.071-.424-.384-.764-.781-.93-.398-.164-.854-.142-1.204.108l-.738.527c-.447.32-1.06.269-1.45-.12l-.773-.774a1.125 1.125 0 01-.12-1.45l.527-.737c.25-.35.273-.806.108-1.204-.165-.397-.505-.71-.93-.78l-.894-.15c-.542-.09-.94-.56-.94-1.109v-1.094c0-.55.398-1.02.94-1.11l.894-.149c.424-.07.765-.383.93-.78.165-.398.143-.854-.108-1.204l-.526-.738a1.125 1.125 0 01.12-1.45l.773-.773a1.125 1.125 0 011.45-.12l.737.527c.35.25.807.272 1.204.107.397-.165.71-.505.78-.929l.15-.894z" /><path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /></svg>
                    管理后台
                  </button>
                  <div class="my-1.5 h-px bg-[#e5e5e5]"></div>
                  <button @click="handleLogout" class="dd-item !text-[#dc2626] hover:!text-[#dc2626] hover:!bg-[#fef2f2]">
                    <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M15.75 9V5.25A2.25 2.25 0 0013.5 3h-6a2.25 2.25 0 00-2.25 2.25v13.5A2.25 2.25 0 007.5 21h6a2.25 2.25 0 002.25-2.25V15m3 0l3-3m0 0l-3-3m3 3H9" /></svg>
                    退出登录
                  </button>
                </div>
              </Transition>
            </div>
          </template>
          <template v-else>
            <router-link to="/login" class="text-[14px] text-[#666] hover:text-black font-medium transition-colors">登录</router-link>
            <router-link to="/register" class="px-5 py-1.5 bg-black text-white text-[13px] font-semibold rounded-full transition-all duration-200 hover:bg-[#1a1a1a]">注册</router-link>
          </template>
        </div>
      </div>
    </div>
  </header>
  <div class="h-14"></div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import multiavatar from '@multiavatar/multiavatar'

const userStore = useUserStore()
const router = useRouter()
const dropdownOpen = ref(false)
const dropdownRef = ref(null)

const navLinks = [
  { to: '/', label: '广场', icon: '<svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M4 6h16M4 12h16M4 18h16" /></svg>' },
  { to: '/templates', label: 'Prompt', icon: '<svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M7 8h10M7 12h6M5 4h14a2 2 0 012 2v14a2 2 0 01-2 2H5a2 2 0 01-2-2V6a2 2 0 012-2z" /></svg>' },
  { to: '/generate', label: '创作', icon: '<svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M12 6v12m-6-6h12" /></svg>' },
  { to: '/chat', label: '聊天', auth: true, icon: '<svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" /></svg>' },
  { to: '/resources', label: '我的资源', auth: true, icon: '<svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M3 7h18M3 12h18M3 17h12" /></svg>' }
]

const visibleLinks = computed(() =>
  navLinks.filter(l => !l.auth || userStore.isLoggedIn)
)

const avatarSvg = computed(() => {
  const name = userStore.userInfo?.nickname || userStore.userInfo?.username || 'user'
  return multiavatar(name)
})

function handleClickOutside(e) {
  if (dropdownRef.value && !dropdownRef.value.contains(e.target)) {
    dropdownOpen.value = false
  }
}

onMounted(() => document.addEventListener('click', handleClickOutside))
onUnmounted(() => document.removeEventListener('click', handleClickOutside))

async function handleLogout() {
  await userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.dd-item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 13px;
  color: #333;
  background: transparent;
  border: none;
  cursor: pointer;
  transition: all 0.15s ease;
  font-family: 'Inter', sans-serif;
  text-align: left;
}

.dd-item:hover {
  background: #f5f5f5;
  color: #000;
}
</style>
