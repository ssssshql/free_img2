<template>
  <div class="min-h-screen bg-white">
    <NavBar />

    <div class="max-w-[1440px] mx-auto px-4 md:px-6 py-4 md:py-8">

      <!-- Sort pills -->
      <div class="flex items-center justify-end mb-4 md:mb-6">
        <div class="flex items-center gap-1 p-1 bg-[#f5f5f5] rounded-full">
          <button v-for="opt in sortOptions" :key="opt.value"
            @click="sortBy = opt.value; galleryImages = []; galleryPage = 1; loadGallery()"
            class="px-4 py-1.5 rounded-full text-xs font-medium transition-all duration-200"
            :class="sortBy === opt.value ? 'bg-black text-white' : 'text-[#666] hover:text-black'">
            {{ opt.label }}
          </button>
        </div>
      </div>

      <!-- Gallery masonry -->
      <div v-if="galleryLoading && galleryImages.length === 0" class="masonry">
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
      <div v-else-if="galleryImages.length" ref="masonryContainer" class="relative" :style="{ height: masonryHeight + 'px' }">
        <div v-for="item in galleryImages" :key="item.id" class="masonry-item">
          <div class="img-card" @click="$router.push('/gallery/' + item.id)">
            <div class="relative">
              <div class="bg-[#f5f5f5] animate-pulse" v-show="!item._loaded" :style="{ paddingBottom: item._ratio + '%' }"></div>
              <img :src="item.imageUrl" :alt="item.prompt" loading="lazy" @load="item._loaded = true"
                class="w-full" :class="item._loaded ? '' : 'absolute top-0 left-0 opacity-0'"
                :style="!item._loaded ? { aspectRatio: '1 / ' + (item._ratio / 100) } : {}" />
            </div>
            <div class="card-meta">
              <p class="text-sm text-white line-clamp-1 font-medium">{{ item.prompt }}</p>
              <p class="text-[10px] text-white/50 mt-1">{{ item.createdAt }}</p>
              <div class="flex items-center justify-between mt-1">
                <div class="flex items-center gap-1.5">
                  <div class="w-5 h-5 rounded-full overflow-hidden shrink-0" v-html="getAvatar(item.nickname || item.username)"></div>
                  <span class="text-xs text-white/70">{{ item.nickname || item.username }}</span>
                </div>
                <div class="flex items-center gap-1 cursor-pointer" @click="toggleLike(item, $event)">
                  <svg class="w-3.5 h-3.5 transition-colors" :fill="item._liked ? '#ef4444' : 'currentColor'" :class="item._liked ? 'text-[#ef4444]' : 'text-white/80'" viewBox="0 0 24 24"><path d="M11.645 20.91l-.007-.003-.022-.012a15.247 15.247 0 01-.383-.218 25.18 25.18 0 01-4.244-3.17C4.688 15.36 2.25 12.174 2.25 8.25 2.25 5.322 4.714 3 7.688 3A5.5 5.5 0 0112 5.052 5.5 5.5 0 0116.313 3c2.973 0 5.437 2.322 5.437 5.25 0 3.925-2.438 7.111-4.739 9.256a25.175 25.175 0 01-4.244 3.17 15.247 15.247 0 01-.383.219l-.022.012-.007.004-.003.001a.752.752 0 01-.704 0l-.003-.001z" /></svg>
                  <span class="text-xs text-white/80">{{ item.likeCount || 0 }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Infinite scroll sentinel -->
      <div ref="sentinel" class="h-10 flex items-center justify-center mt-4">
        <div v-if="galleryLoading && galleryImages.length > 0" class="w-5 h-5 border-2 border-black border-t-transparent rounded-full animate-spin"></div>
      </div>

      <div v-if="!galleryLoading && galleryImages.length === 0" class="text-center py-20 text-[#999] text-sm">暂无图片</div>

    </div>
  </div>
</template>

<script setup>
defineOptions({ name: 'Home' })
import { ref, watch, onMounted, onUnmounted, onActivated, nextTick } from 'vue'
import { onBeforeRouteLeave } from 'vue-router'
import { getGallery } from '@/api/gallery'
import { likeImage, unlikeImage } from '@/api/favorite'
import { useMasonry } from '@/composables/useMasonry'
import multiavatar from '@multiavatar/multiavatar'
import NavBar from '@/components/NavBar.vue'

function getAvatar(name) {
  return multiavatar(name || 'user')
}

async function toggleLike(item, e) {
  e.stopPropagation()
  if (item._liked) {
    item._liked = false
    item.likeCount = Math.max(0, (item.likeCount || 1) - 1)
    try { await unlikeImage(item.id) } catch { item._liked = true; item.likeCount++ }
  } else {
    item._liked = true
    item.likeCount = (item.likeCount || 0) + 1
    try { await likeImage(item.id) } catch { item._liked = false; item.likeCount-- }
  }
}

const galleryImages = ref([])
const galleryLoading = ref(false)
const galleryPage = ref(1)
const galleryTotal = ref(0)
const sortBy = ref('newest')
const sentinel = ref(null)
const masonryContainer = ref(null)
let observer = null
const { masonryHeight, relayout } = useMasonry(masonryContainer, galleryImages, { minColWidth: 240 })

watch(galleryImages, () => relayout(), { deep: true })

const sortOptions = [
  { value: 'newest', label: '最新' },
  { value: 'likes', label: '最热' }
]

async function loadGallery() {
  galleryLoading.value = true
  try {
    const res = await getGallery({ page: galleryPage.value, size: 20, sortBy: sortBy.value })
    const records = res.data?.records || []
    galleryTotal.value = res.data?.total || 0
    const skRatios = [75, 100, 133, 80, 120, 90, 110, 150, 85, 125]
    records.forEach((item, i) => {
      item._loaded = false
      item._ratio = skRatios[(galleryPage.value * 20 + i) % skRatios.length]
      item._liked = item.liked || false
    })
    galleryImages.value.push(...records)
    records.forEach(item => {
      if (!item.imageUrl) return
      const img = new Image()
      img.onload = () => {
        item._ratio = (img.naturalHeight / img.naturalWidth) * 100
        relayout()
      }
      img.src = item.imageUrl
    })
    galleryPage.value++
  } catch (e) {} finally {
    galleryLoading.value = false
  }
}

let isFirstMount = true

onBeforeRouteLeave(() => {
  sessionStorage.setItem('home_scroll', String(window.scrollY))
})

onMounted(() => {
  loadGallery()
  observer = new IntersectionObserver(entries => {
    if (entries[0].isIntersecting && !galleryLoading.value && galleryImages.value.length < galleryTotal.value) {
      loadGallery()
    }
  }, { rootMargin: '200px' })
  if (sentinel.value) observer.observe(sentinel.value)
})

onActivated(() => {
  if (isFirstMount) { isFirstMount = false; return }
  const saved = parseInt(sessionStorage.getItem('home_scroll') || '0', 10)
  if (saved > 0) {
    nextTick(() => {
      let tries = 0
      const tryRestore = () => {
        window.scrollTo(0, saved)
        tries++
        if (tries < 10 && Math.abs(window.scrollY - saved) > 10) {
          requestAnimationFrame(tryRestore)
        }
      }
      tryRestore()
    })
  }
})

onUnmounted(() => { if (observer) observer.disconnect() })
</script>
