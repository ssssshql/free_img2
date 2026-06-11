<template>
  <div class="h-screen bg-white flex flex-col overflow-hidden">
    <NavBar />

    <div class="flex-1 max-w-[1440px] w-full mx-auto px-4 md:px-6 py-4 md:py-6 flex gap-4 md:gap-6 overflow-hidden">

      <!-- Left: Masonry grid (scrollable) -->
      <div ref="scrollRef" class="flex-1 min-w-0 overflow-y-auto custom-scrollbar">
        <div class="mb-4 py-3 px-4 rounded-lg bg-[#f9f9f9] border border-[#e5e5e5]">
          <p class="text-[12px] text-[#666] leading-relaxed">
            Prompt 内容来源于社区贡献，特别感谢：
            <a href="https://weiyyin.github.io/linux-do-gpt-image/prompt_gallery.html" target="_blank" class="text-black font-medium hover:underline underline-offset-2">Linux-Do GPT Image Gallery</a>
            与
            <a href="https://gpt-image2.canghe.ai/" target="_blank" class="text-black font-medium hover:underline underline-offset-2">GPT-Image2 Prompt Collection</a>
          </p>
        </div>
        <div v-if="loading && templates.length === 0" class="masonry">
          <div v-for="i in 9" :key="'sk-'+i" class="masonry-item">
            <div class="rounded-lg overflow-hidden border border-[#e5e5e5]">
              <div class="animate-pulse bg-[#f5f5f5]" :style="{ height: [140, 180, 120, 160, 200, 130, 170, 150, 190][i-1] + 'px' }"></div>
              <div class="p-4 space-y-2">
                <div class="h-3 bg-[#f5f5f5] rounded animate-pulse w-2/3"></div>
                <div class="h-2 bg-[#f5f5f5] rounded animate-pulse w-full"></div>
                <div class="h-2 bg-[#f5f5f5] rounded animate-pulse w-4/5"></div>
              </div>
            </div>
          </div>
        </div>
        <div v-else-if="templates.length" ref="masonryContainer" class="relative" :style="{ height: masonryHeight + 'px' }">
          <div v-for="tpl in templates" :key="tpl.id" class="masonry-item">
            <div class="group rounded-lg overflow-hidden bg-white border border-[#e5e5e5] hover:border-black transition-all duration-200 cursor-pointer"
              @click="$router.push('/templates/' + tpl.id)">
              <div v-if="tpl.imageUrl" class="relative overflow-hidden">
                <div class="bg-[#f5f5f5] animate-pulse" v-show="!tpl._loaded" :style="{ paddingBottom: tpl._ratio + '%' }"></div>
                <img :src="tpl.imageUrl" loading="lazy" @load="tpl._loaded = true"
                  class="w-full object-cover group-hover:scale-105 transition-transform duration-500"
                  :class="tpl._loaded ? '' : 'absolute top-0 left-0 opacity-0'"
                  :style="!tpl._loaded ? { aspectRatio: '1 / ' + (tpl._ratio / 100) } : {}" />
              </div>
              <div class="p-4">
                <span v-if="tpl.category"
                  class="inline-block px-2.5 py-0.5 rounded-full bg-[#f5f5f5] text-[11px] font-medium text-[#333] mb-2">
                  {{ tpl.category }}
                </span>
                <h3 class="text-[14px] font-semibold text-black mb-1">{{ tpl.title }}</h3>
                <p class="text-[12px] text-[#666] line-clamp-3 leading-relaxed">{{ tpl.content }}</p>
                <p v-if="tpl.username" class="text-[11px] text-[#999] mt-2">@{{ tpl.username }}</p>
              </div>
            </div>
          </div>
        </div>

        <div ref="sentinel" class="h-10 flex items-center justify-center mt-4">
          <div v-if="loading && templates.length > 0" class="w-5 h-5 border-2 border-black border-t-transparent rounded-full animate-spin"></div>
        </div>

        <div v-if="!loading && templates.length === 0" class="text-center py-20 text-[#999] text-sm">暂无模板</div>
      </div>

      <!-- Right: Category sidebar (hidden on mobile) -->
      <div class="hidden md:block w-44 shrink-0 overflow-y-auto">
        <h3 class="text-xs font-semibold text-[#999] uppercase tracking-wider mb-4">分类</h3>
        <div class="flex flex-wrap gap-2">
          <button
            class="px-3 py-1 rounded-full text-[11px] font-medium transition-all duration-200 cursor-pointer border"
            :class="activeCategory === null ? 'bg-black text-white border-black' : 'bg-white text-[#666] border-[#e5e5e5] hover:border-black hover:text-black'"
            @click="activeCategory = null; templates = []; tplPage = 1; loadTemplates()">
            全部
          </button>
          <button v-for="cat in categories" :key="cat"
            class="px-3 py-1 rounded-full text-[11px] font-medium transition-all duration-200 cursor-pointer border"
            :class="activeCategory === cat ? 'bg-black text-white border-black' : 'bg-white text-[#666] border-[#e5e5e5] hover:border-black hover:text-black'"
            @click="activeCategory = cat; templates = []; tplPage = 1; loadTemplates()">
            {{ cat }}
          </button>
        </div>
      </div>

    </div>

  </div>
</template>

<script setup>
defineOptions({ name: 'PromptTemplates' })
import { ref, watch, onMounted, onUnmounted, onDeactivated, onActivated, nextTick } from 'vue'
import { onBeforeRouteLeave } from 'vue-router'
import { getPublicPromptTemplates, getPromptCategories } from '@/api/ranking'
import { useMasonry } from '@/composables/useMasonry'
import NavBar from '@/components/NavBar.vue'

const templates = ref([])
const categories = ref([])
const activeCategory = ref(null)
const loading = ref(false)
const tplPage = ref(1)
const tplTotal = ref(0)
const sentinel = ref(null)
const masonryContainer = ref(null)
const scrollRef = ref(null)
const seed = Math.floor(Math.random() * 1000000000)
let observer = null
const { masonryHeight, relayout, pause, resume } = useMasonry(masonryContainer, templates, { minColWidth: 240 })

watch(templates, () => relayout(), { deep: true })

async function loadTemplates() {
  loading.value = true
  try {
    const params = { page: tplPage.value, size: 18, seed }
    if (activeCategory.value) params.category = activeCategory.value
    const res = await getPublicPromptTemplates(params)
    const records = res.data?.records || []
    tplTotal.value = res.data?.total || 0
    const skRatios = [80, 120, 100, 133, 90, 110, 75, 150, 85, 125]
    records.forEach((item, i) => { item._loaded = false; item._ratio = skRatios[(tplPage.value * 18 + i) % skRatios.length] })
    templates.value.push(...records)
    records.forEach(item => {
      if (!item.imageUrl) return
      const img = new Image()
      img.onload = () => { item._ratio = (img.naturalHeight / img.naturalWidth) * 100; relayout() }
      img.src = item.imageUrl
    })
    tplPage.value++
  } catch (e) {} finally {
    loading.value = false
  }
}

async function loadCategories() {
  try {
    const res = await getPromptCategories()
    categories.value = res.data || []
  } catch {}
}

let isFirstMount = true

onBeforeRouteLeave(() => {
  if (scrollRef.value) sessionStorage.setItem('tpl_scroll', String(scrollRef.value.scrollTop))
})

onMounted(() => {
  loadTemplates()
  loadCategories()
  observer = new IntersectionObserver(entries => {
    if (entries[0].isIntersecting && !loading.value && templates.value.length < tplTotal.value) {
      loadTemplates()
    }
  }, { rootMargin: '200px' })
  if (sentinel.value) observer.observe(sentinel.value)
})

onUnmounted(() => { if (observer) observer.disconnect() })

onDeactivated(() => { pause() })

onActivated(() => {
  resume()
  if (isFirstMount) { isFirstMount = false; return }
  const saved = parseInt(sessionStorage.getItem('tpl_scroll') || '0', 10)
  if (saved > 0) {
    let tries = 0
    const tryRestore = () => {
      if (!scrollRef.value) return
      scrollRef.value.scrollTop = saved
      tries++
      if (tries < 10 && scrollRef.value.scrollTop < saved - 10) {
        requestAnimationFrame(tryRestore)
      }
    }
    nextTick(() => tryRestore())
  }
})
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.04);
  border-radius: 3px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.08);
}
</style>
