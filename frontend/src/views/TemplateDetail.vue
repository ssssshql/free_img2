<template>
  <div class="min-h-screen bg-white">
    <NavBar />

    <!-- Loading -->
    <div v-if="loading" class="flex items-center justify-center py-40">
      <div class="w-8 h-8 border-2 border-black border-t-transparent rounded-full animate-spin"></div>
    </div>

    <!-- Mobile back button -->
    <div v-if="!loading && tpl.id" class="lg:hidden px-4 pt-2">
      <button @click="$router.back()" class="inline-flex items-center gap-1 text-sm text-[#666] hover:text-black transition-colors cursor-pointer">
        <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7" /></svg>
        返回
      </button>
    </div>

    <!-- Three columns -->
    <div v-if="!loading && tpl.id" class="flex flex-col lg:flex-row justify-center gap-6 px-4 md:px-6 py-6 min-h-[calc(100vh-56px)]">

      <!-- Left: whitespace + back button -->
      <div class="hidden lg:flex lg:w-48 shrink-0 flex-col items-end">
        <button @click="$router.back()" class="mt-4 inline-flex items-center gap-1 text-sm text-[#666] hover:text-black transition-colors cursor-pointer">
          <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7" /></svg>
          返回
        </button>
      </div>

      <!-- Center: Main image -->
      <div class="relative w-full lg:w-auto lg:flex-1 lg:max-w-2xl flex items-center justify-center">
        <div class="flex items-center gap-3 w-full justify-center">

          <!-- Image -->
          <div class="relative flex-1 max-w-xl">
            <img v-if="currentImage" :src="currentImage"
              class="w-full object-contain max-h-[75vh] rounded-lg" />

            <!-- Left arrow -->
            <button v-if="allImages.length > 1 && imgIdx > 0" @click="imgIdx--"
              class="absolute left-2 top-1/2 -translate-y-1/2 w-9 h-9 flex items-center justify-center rounded-full bg-white/90 text-black shadow-md hover:bg-white transition-colors cursor-pointer">
              <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2.5"><path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7" /></svg>
            </button>
            <!-- Right arrow -->
            <button v-if="allImages.length > 1 && imgIdx < allImages.length - 1" @click="imgIdx++"
              class="absolute right-2 top-1/2 -translate-y-1/2 w-9 h-9 flex items-center justify-center rounded-full bg-white/90 text-black shadow-md hover:bg-white transition-colors cursor-pointer">
              <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2.5"><path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7" /></svg>
            </button>

            <!-- Counter badge (bottom center) -->
            <div v-if="allImages.length > 1"
              class="absolute bottom-3 left-1/2 -translate-x-1/2 px-3 py-1 bg-black/60 text-white text-[11px] font-medium rounded-full backdrop-blur-sm">
              {{ imgIdx + 1 }} / {{ allImages.length }}
            </div>
          </div>

          <!-- Thumbnail strip (right of image) -->
          <div v-if="allImages.length > 1" class="hidden md:flex flex-col gap-2 items-center shrink-0">
            <button v-for="(url, i) in allImages" :key="i"
              @click="imgIdx = i"
              class="w-16 h-16 rounded-lg overflow-hidden cursor-pointer transition-all border-2"
              :class="i === imgIdx ? 'border-black' : 'border-transparent opacity-50 hover:opacity-100'">
              <img :src="url" class="w-full h-full object-cover" />
            </button>
          </div>
        </div>

        <!-- Toolbar below image -->
        <div class="absolute bottom-4 left-1/2 -translate-x-1/2 flex items-center gap-1 p-1 bg-white rounded-full shadow-md border border-[#e5e5e5]">
          <button @click="handleDownload" class="w-8 h-8 flex items-center justify-center rounded-full hover:bg-[#f5f5f5] transition-colors cursor-pointer text-[#666] hover:text-black">
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5M16.5 12L12 16.5m0 0L7.5 12m4.5 4.5V3" /></svg>
          </button>
          <button @click="$router.back()" class="w-8 h-8 flex items-center justify-center rounded-full hover:bg-[#f5f5f5] transition-colors cursor-pointer text-[#666] hover:text-black">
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
              <div class="w-10 h-10 rounded-full overflow-hidden shrink-0" v-html="avatarSvg"></div>
              <div class="min-w-0">
                <p class="text-sm font-medium text-black truncate">{{ tpl.username || 'Anonymous' }}</p>
                <p v-if="tpl.username" class="text-[11px] text-[#999]">@{{ tpl.username }}</p>
              </div>
            </div>
            <span class="px-3 py-1 bg-black text-white text-[11px] font-medium rounded-full shrink-0">GPT Image</span>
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
            <p class="text-[13px] text-[#333] leading-relaxed break-words whitespace-pre-wrap">{{ tpl.content }}</p>
          </div>
        </div>

        <!-- Action buttons -->
        <div class="flex flex-col gap-2.5">
          <button @click="goToGenerate"
            class="w-full flex items-center justify-center gap-2 px-5 py-3 bg-black hover:bg-[#1a1a1a] text-white text-sm font-semibold rounded-full transition-colors cursor-pointer">
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M9.813 15.904L9 18.75l-.813-2.846a4.5 4.5 0 00-3.09-3.09L2.25 12l2.846-.813a4.5 4.5 0 003.09-3.09L9 5.25l.813 2.846a4.5 4.5 0 003.09 3.09L15.75 12l-2.846.813a4.5 4.5 0 00-3.09 3.09z" /></svg>
            使用 Prompt
          </button>
          <button @click="useAsReference"
            class="w-full flex items-center justify-center gap-2 px-5 py-3 bg-white hover:bg-[#fafafa] text-black text-sm font-semibold rounded-full transition-colors cursor-pointer border border-[#e5e5e5] hover:border-black">
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M2.25 15.75l5.159-5.159a2.25 2.25 0 013.182 0l5.159 5.159m-1.5-1.5l1.409-1.409a2.25 2.25 0 013.182 0l2.909 2.909M3.75 21h16.5" /></svg>
            用作参考图
          </button>
        </div>

      </div>
    </div>

    <div v-else-if="!loading" class="text-center py-40 text-[#999] text-sm">模板不存在</div>

  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPromptTemplateDetail } from '@/api/ranking'
import { downloadImage } from '@/utils/download'
import { showToast } from '@/utils/request'
import multiavatar from '@multiavatar/multiavatar'
import NavBar from '@/components/NavBar.vue'

const route = useRoute()
const router = useRouter()
const tpl = ref({})
const loading = ref(false)
const imgIdx = ref(0)

const allImages = computed(() => {
  const t = tpl.value
  if (!t) return []
  let urls = []
  if (t.imageUrls) {
    try { urls = typeof t.imageUrls === 'string' ? JSON.parse(t.imageUrls) : t.imageUrls } catch {}
  }
  if (urls.length === 0 && t.imageUrl) urls = [t.imageUrl]
  return urls
})

const currentImage = computed(() => allImages.value[imgIdx.value] || '')

const avatarSvg = computed(() => multiavatar(tpl.value?.username || 'user'))

async function loadDetail() {
  loading.value = true
  try {
    const res = await getPromptTemplateDetail(route.params.id)
    tpl.value = res.data
  } catch (e) {} finally {
    loading.value = false
  }
}

function copyPrompt() {
  if (tpl.value?.content) {
    navigator.clipboard.writeText(tpl.value.content).then(() => {
      showToast('已复制提示词', 'success')
    })
  }
}

function handleDownload() {
  if (currentImage.value) {
    downloadImage(currentImage.value, 'template_' + (tpl.value?.id || '') + '_' + (imgIdx.value + 1) + '.png')
  }
}

function goToGenerate() {
  if (tpl.value?.content) {
    sessionStorage.setItem('pending_prompt', tpl.value.content)
  }
  router.push('/generate')
}

function useAsReference() {
  if (tpl.value?.content) {
    sessionStorage.setItem('pending_prompt', tpl.value.content)
  }
  if (currentImage.value) {
    sessionStorage.setItem('reference_image_url', currentImage.value)
  }
  router.push('/generate')
}

onMounted(loadDetail)
</script>
