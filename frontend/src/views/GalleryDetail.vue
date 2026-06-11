<template>
  <div class="min-h-screen bg-white">
    <NavBar />
    <!-- Loading -->
    <div v-if="loading" class="flex items-center justify-center py-40">
      <div class="w-8 h-8 border-2 border-black border-t-transparent rounded-full animate-spin"></div>
    </div>

    <!-- Mobile back button -->
    <div v-if="!loading && image.id" class="lg:hidden px-4 pt-2">
      <button @click="$router.back()" class="inline-flex items-center gap-1 text-sm text-[#666] hover:text-black transition-colors cursor-pointer">
        <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7" /></svg>
        返回
      </button>
    </div>

    <!-- Three columns -->
    <div v-if="!loading && image.id" class="flex flex-col lg:flex-row justify-center gap-6 px-4 md:px-6 py-6 min-h-[calc(100vh-56px)]">

      <!-- Left: whitespace + back button -->
      <div class="hidden lg:flex lg:w-48 shrink-0 flex-col items-end">
        <button @click="$router.back()" class="mt-4 inline-flex items-center gap-1 text-sm text-[#666] hover:text-black transition-colors cursor-pointer">
          <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7" /></svg>
          返回
        </button>
      </div>

      <!-- Center: Main image -->
      <div class="relative w-full lg:w-auto lg:flex-1 lg:max-w-2xl flex items-center justify-center">
        <img v-if="image.imageUrl" :src="image.imageUrl"
          class="w-full object-contain max-h-[75vh] rounded-lg cursor-pointer" @click="showLightbox = true" />

        <!-- Toolbar below image -->
        <div class="absolute bottom-4 left-1/2 -translate-x-1/2 flex items-center gap-1 p-1 bg-white rounded-full shadow-md border border-[#e5e5e5]">
          <button @click="handleDownload"
            class="w-8 h-8 flex items-center justify-center rounded-full hover:bg-[#f5f5f5] transition-colors cursor-pointer text-[#666] hover:text-black">
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5M16.5 12L12 16.5m0 0L7.5 12m4.5 4.5V3" /></svg>
          </button>
          <button @click="$router.back()"
            class="w-8 h-8 flex items-center justify-center rounded-full hover:bg-[#f5f5f5] transition-colors cursor-pointer text-[#666] hover:text-black">
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" /></svg>
          </button>
        </div>
      </div>

      <!-- Right: Info sidebar -->
      <div class="w-full lg:w-80 shrink-0 flex flex-col gap-4 lg:pt-4">

        <!-- User info -->
        <div class="bg-white rounded-2xl p-5">
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-3 min-w-0">
              <div class="w-10 h-10 rounded-full overflow-hidden shrink-0" v-html="getAvatar(image.nickname || image.username)"></div>
              <div class="min-w-0">
                <p class="text-sm font-medium text-black truncate">{{ image.nickname || image.username }}</p>
                <p v-if="image.username" class="text-[11px] text-[#999]">@{{ image.username }}</p>
              </div>
            </div>
            <span class="px-3 py-1 bg-black text-white text-[11px] font-medium rounded-full shrink-0">GPT Image</span>
          </div>
          <!-- Stats inline -->
          <div class="flex items-center gap-4 mt-3 pt-3 border-t border-[#f0f0f0]">
            <div class="flex items-center gap-1.5 text-[#999]">
              <svg class="w-3.5 h-3.5" fill="currentColor" viewBox="0 0 24 24"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/></svg>
              <span class="text-xs">{{ image.likeCount || 0 }}</span>
            </div>
            <div class="flex items-center gap-1.5 text-[#999]">
              <svg class="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"/><path stroke-linecap="round" stroke-linejoin="round" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"/></svg>
              <span class="text-xs">{{ image.viewCount || 0 }}</span>
            </div>
            <span v-if="image.createdAt" class="text-[11px] text-[#999] ml-auto">{{ image.createdAt }}</span>
          </div>
        </div>

        <!-- Prompt card -->
        <div class="bg-white rounded-2xl p-5">
          <div class="flex items-center justify-between mb-3">
            <p class="text-xs text-[#999] font-semibold uppercase tracking-wider">Prompt</p>
            <button @click="copyPrompt"
              class="text-[11px] text-[#666] hover:text-black transition-colors cursor-pointer px-3 py-1 rounded-full bg-[#f5f5f5] hover:bg-[#e5e5e5] font-medium">
              Copy
            </button>
          </div>
          <div class="max-h-96 overflow-y-auto scrollbar-hide">
            <p class="text-[13px] text-[#333] leading-relaxed break-words whitespace-pre-wrap">{{ image.prompt }}</p>
          </div>
        </div>

        <!-- Action buttons -->
        <div class="flex flex-col gap-2.5">
          <button @click="goToGenerate"
            class="w-full flex items-center justify-center gap-2 px-5 py-3 bg-black hover:bg-[#1a1a1a] text-white text-sm font-semibold rounded-full transition-colors cursor-pointer">
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M9.813 15.904L9 18.75l-.813-2.846a4.5 4.5 0 00-3.09-3.09L2.25 12l2.846-.813a4.5 4.5 0 003.09-3.09L9 5.25l.813 2.846a4.5 4.5 0 003.09 3.09L15.75 12l-2.846.813a4.5 4.5 0 00-3.09 3.09z" /></svg>
            使用 Prompt
          </button>
          <button @click="handleDownload"
            class="w-full flex items-center justify-center gap-2 px-5 py-3 bg-white hover:bg-[#fafafa] text-black text-sm font-semibold rounded-full transition-colors cursor-pointer border border-[#e5e5e5] hover:border-black">
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5M16.5 12L12 16.5m0 0L7.5 12m4.5 4.5V3" /></svg>
            下载图片
          </button>
        </div>

      </div>
    </div>

    <div v-else-if="!loading" class="text-center py-40 text-[#999] text-sm">图片不存在</div>

    <!-- Lightbox -->
    <div v-if="showLightbox && image.imageUrl"
      class="fixed inset-0 z-[9999] flex items-center justify-center bg-black/80 backdrop-blur-sm"
      @click.self="showLightbox = false">
      <div class="relative max-w-[90vw] max-h-[90vh]">
        <img :src="image.imageUrl" class="max-w-full max-h-[90vh] object-contain rounded-lg" />
        <div class="absolute bottom-4 left-1/2 -translate-x-1/2 flex gap-3">
          <button @click="handleDownload"
            class="px-5 py-2 rounded-full bg-white text-black text-sm font-medium hover:bg-[#f5f5f5] transition-colors cursor-pointer flex items-center gap-2">
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5M16.5 12L12 16.5m0 0L7.5 12m4.5 4.5V3" /></svg>
            下载
          </button>
          <button @click="showLightbox = false"
            class="px-5 py-2 rounded-full bg-white/20 text-white text-sm font-medium hover:bg-white/30 transition-colors cursor-pointer">
            关闭
          </button>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getGalleryDetail } from '@/api/gallery'
import { downloadImage } from '@/utils/download'
import { showToast } from '@/utils/request'
import multiavatar from '@multiavatar/multiavatar'
import NavBar from '@/components/NavBar.vue'

function getAvatar(name) {
  return multiavatar(name || 'user')
}

const route = useRoute()
const router = useRouter()
const image = ref({})
const loading = ref(false)
const showLightbox = ref(false)

async function loadDetail() {
  loading.value = true
  try {
    const res = await getGalleryDetail(route.params.id)
    image.value = res.data
  } catch (e) {} finally {
    loading.value = false
  }
}

function handleDownload() {
  if (image.value?.imageUrl) {
    downloadImage(image.value.imageUrl, 'freeimg2_' + image.value.id + '.png')
  }
}

function copyPrompt() {
  if (image.value?.prompt) {
    navigator.clipboard.writeText(image.value.prompt).then(() => {
      showToast('已复制提示词', 'success')
    })
  }
}

function goToGenerate() {
  if (image.value?.prompt) {
    sessionStorage.setItem('pending_prompt', image.value.prompt)
  }
  router.push('/generate')
}

onMounted(loadDetail)
</script>
