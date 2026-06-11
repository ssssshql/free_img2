<template>
  <div class="min-h-screen bg-white">
    <NavBar />

    <div class="max-w-[1440px] mx-auto px-4 md:px-6 py-4 md:py-8">
      <h1 class="text-lg font-semibold text-black mb-6">我的资源</h1>

      <!-- Loading skeleton -->
      <div v-if="loading && images.length === 0" class="masonry">
        <div v-for="i in 10" :key="'sk-'+i" class="masonry-item">
          <div class="rounded-lg overflow-hidden border border-[#e5e5e5]">
            <div class="animate-pulse bg-[#f5f5f5]" :style="{ height: [180, 240, 160, 200, 220, 170, 250, 190, 210, 230][i-1] + 'px' }"></div>
            <div class="p-3 space-y-2">
              <div class="h-3 bg-[#f5f5f5] rounded animate-pulse w-3/4"></div>
              <div class="h-2 bg-[#f5f5f5] rounded animate-pulse w-1/2"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- Masonry grid -->
      <div v-else-if="images.length" ref="masonryContainer" class="relative" :style="{ height: masonryHeight + 'px' }">
        <div v-for="(item, idx) in images" :key="item.id" class="masonry-item">
          <div class="img-card group/card">
            <div class="relative cursor-pointer" @click="openLightbox(idx)">
              <div class="bg-[#f5f5f5] animate-pulse" v-show="!item._loaded" :style="{ paddingBottom: item._ratio + '%' }"></div>
              <img :src="item.imageUrl" :alt="item.prompt" loading="lazy" @load="onImgLoad(item, idx)"
                class="w-full" :class="item._loaded ? '' : 'absolute top-0 left-0 opacity-0'"
                :style="!item._loaded ? { aspectRatio: '1 / ' + (item._ratio / 100) } : {}" />
            </div>
            <div class="card-meta">
              <p class="text-sm text-white line-clamp-2 font-medium">{{ item.prompt }}</p>
              <div class="flex items-center justify-between mt-2">
                <span class="text-[10px] text-white/50">{{ item.createdAt }}</span>
                <button @click.stop="handleDelete(item, idx)"
                  class="w-6 h-6 rounded flex items-center justify-center text-white/60 hover:text-[#ef4444] hover:bg-white/10 opacity-0 group-hover/card:opacity-100 transition-all cursor-pointer">
                  <svg class="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" /></svg>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Infinite scroll sentinel -->
      <div ref="sentinel" class="h-10 flex items-center justify-center mt-4">
        <div v-if="loading && images.length > 0" class="w-5 h-5 border-2 border-black border-t-transparent rounded-full animate-spin"></div>
      </div>

      <div v-if="!loading && images.length === 0" class="text-center py-20 text-[#999] text-sm">暂无生成记录</div>
    </div>

    <!-- Lightbox -->
    <div v-if="lightboxIdx !== null"
      class="fixed inset-0 z-[9999] flex items-center justify-center bg-black/80 backdrop-blur-sm"
      @click.self="lightboxIdx = null"
      @keydown.left="prevImg" @keydown.right="nextImg" @keydown.escape="lightboxIdx = null">
      <div class="relative max-w-[90vw] max-h-[90vh]">
        <img :src="images[lightboxIdx]?.imageUrl" class="max-w-full max-h-[90vh] object-contain rounded-lg" />
        <div class="absolute bottom-4 left-1/2 -translate-x-1/2 flex items-center gap-3 whitespace-nowrap">
          <button v-if="lightboxIdx > 0" @click.stop="prevImg"
            class="px-4 py-2 rounded-full bg-white/20 text-white text-sm font-medium hover:bg-white/30 transition-colors cursor-pointer shrink-0">&larr;</button>
          <span class="px-3 py-2 text-white text-sm shrink-0">{{ lightboxIdx + 1 }} / {{ images.length }}</span>
          <button v-if="lightboxIdx < images.length - 1" @click.stop="nextImg"
            class="px-4 py-2 rounded-full bg-white/20 text-white text-sm font-medium hover:bg-white/30 transition-colors cursor-pointer shrink-0">&rarr;</button>
          <button @click="handleDownload(images[lightboxIdx]?.imageUrl)"
            class="px-5 py-2 rounded-full bg-white text-black text-sm font-medium hover:bg-[#f5f5f5] transition-colors cursor-pointer flex items-center gap-2 shrink-0">
            <svg class="w-4 h-4 shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5M16.5 12L12 16.5m0 0L7.5 12m4.5 4.5V3" /></svg>
            下载
          </button>
          <button @click="lightboxIdx = null"
            class="px-5 py-2 rounded-full bg-white/20 text-white text-sm font-medium hover:bg-white/30 transition-colors cursor-pointer shrink-0">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { getMyImages, deleteImage } from '@/api/image'
import { downloadImage } from '@/utils/download'
import { showToast } from '@/utils/request'
import { useMasonry } from '@/composables/useMasonry'
import NavBar from '@/components/NavBar.vue'

const images = ref([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)
const sentinel = ref(null)
const masonryContainer = ref(null)
const lightboxIdx = ref(null)
let observer = null

const { masonryHeight, relayout } = useMasonry(masonryContainer, images, { minColWidth: 240 })

async function loadImages() {
  loading.value = true
  try {
    const res = await getMyImages({ page: page.value, size: 20 })
    const records = res.data?.records || []
    total.value = res.data?.total || 0
    const ratios = [75, 100, 133, 80, 120, 90, 110, 150, 85, 125]
    records.forEach((item, i) => {
      item._loaded = false
      item._ratio = ratios[(page.value * 20 + i) % ratios.length]
    })
    images.value.push(...records)
    page.value++
  } catch {} finally {
    loading.value = false
  }
}

function onImgLoad(item, idx) {
  item._loaded = true
  const img = new Image()
  img.onload = () => {
    item._ratio = (img.naturalHeight / img.naturalWidth) * 100
    relayout()
  }
  img.src = item.imageUrl
}

function openLightbox(idx) {
  lightboxIdx.value = idx
}
function prevImg() { if (lightboxIdx.value > 0) lightboxIdx.value-- }
function nextImg() { if (lightboxIdx.value < images.value.length - 1) lightboxIdx.value++ }

function handleDownload(url) {
  if (url) downloadImage(url, 'freeimg_' + Date.now() + '.png')
}

async function handleDelete(item, idx) {
  if (!confirm('确定删除这张图片？')) return
  try {
    await deleteImage(item.id)
    images.value.splice(idx, 1)
    if (lightboxIdx.value !== null) {
      if (lightboxIdx.value >= images.value.length) lightboxIdx.value = images.value.length - 1
      if (images.value.length === 0) lightboxIdx.value = null
    }
    showToast('已删除', 'success')
    nextTick(() => relayout())
  } catch {}
}

onMounted(() => {
  loadImages()
  observer = new IntersectionObserver(entries => {
    if (entries[0].isIntersecting && !loading.value && images.value.length < total.value) {
      loadImages()
    }
  }, { rootMargin: '200px' })
  if (sentinel.value) observer.observe(sentinel.value)
})

onUnmounted(() => { if (observer) observer.disconnect() })
</script>

<style scoped>
.masonry {
  position: relative;
  width: 100%;
}
.masonry-item {
  break-inside: avoid;
  padding-bottom: 16px;
}
.img-card {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #e5e5e5;
  cursor: pointer;
  transition: border-color 0.2s ease;
}
.img-card:hover {
  border-color: #000;
}
.card-meta {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 32px 12px 10px;
  background: linear-gradient(transparent, rgba(0,0,0,0.7));
  opacity: 0;
  transition: opacity 0.2s ease;
}
.img-card:hover .card-meta {
  opacity: 1;
}
</style>
