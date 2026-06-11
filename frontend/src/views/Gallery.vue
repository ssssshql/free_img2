<template>
  <div class="min-h-screen bg-white">
    <NavBar />
    <div class="max-w-[1440px] mx-auto px-6 py-8">

      <!-- Header -->
      <div class="flex items-center justify-between mb-8">
        <h1 class="text-2xl font-bold text-[#1f1f1f]">广场</h1>
        <div class="flex items-center gap-1 p-1 bg-[#f1f3f4] rounded-full">
          <button v-for="opt in sortOptions" :key="opt.value"
            @click="sortBy = opt.value; currentPage = 1; loadGallery()"
            class="px-4 py-1.5 rounded-full text-xs font-medium transition-all duration-200"
            :class="sortBy === opt.value ? 'bg-white text-[#1f1f1f] shadow-sm' : 'text-[#5f6368] hover:text-[#1f1f1f]'">
            {{ opt.label }}
          </button>
        </div>
      </div>

      <!-- Loading Spinner -->
      <div v-if="loading && images.length === 0" class="py-20">
        <div class="w-8 h-8 border-2 border-[#8b5cf6] border-t-transparent rounded-full animate-spin mx-auto"></div>
      </div>

      <!-- Masonry -->
      <div v-else-if="images.length" class="masonry">
        <div v-for="item in images" :key="item.id" class="masonry-item">
          <div class="img-card" @click="$router.push('/gallery/' + item.id)">
            <img :src="item.imageUrl" :alt="item.prompt" loading="lazy" />
            <div class="card-meta">
              <p class="text-sm text-white line-clamp-1 font-medium">{{ item.prompt }}</p>
              <div class="flex items-center justify-between mt-1">
                <span class="text-xs text-white/70">{{ item.nickname || item.username }}</span>
                <span class="inline-flex items-center gap-1 text-xs text-white/80">
                  <svg class="w-3 h-3" fill="currentColor" viewBox="0 0 24 24"><path d="M11.645 20.91l-.007-.003-.022-.012a15.247 15.247 0 01-.383-.218 25.18 25.18 0 01-4.244-3.17C4.688 15.36 2.25 12.174 2.25 8.25 2.25 5.322 4.714 3 7.688 3A5.5 5.5 0 0112 5.052 5.5 5.5 0 0116.313 3c2.973 0 5.437 2.322 5.437 5.25 0 3.925-2.438 7.111-4.739 9.256a25.175 25.175 0 01-4.244 3.17 15.247 15.247 0 01-.383.219l-.022.012-.007.004-.003.001a.752.752 0 01-.704 0l-.003-.001z" /></svg>
                  {{ item.likeCount || 0 }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Empty State -->
      <div v-else class="text-center py-28">
        <div class="w-16 h-16 rounded-2xl bg-[#f8f9fa] border border-[#e8eaed] flex items-center justify-center mx-auto mb-5">
          <svg class="w-8 h-8 text-[#8b5cf6]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1"><path stroke-linecap="round" stroke-linejoin="round" d="M2.25 15.75l5.159-5.159a2.25 2.25 0 013.182 0l5.159 5.159m-1.5-1.5l1.409-1.409a2.25 2.25 0 013.182 0l2.909 2.909M3.75 21h16.5A2.25 2.25 0 0022.5 18.75V5.25A2.25 2.25 0 0020.25 3H3.75A2.25 2.25 0 001.5 5.25v13.5A2.25 2.25 0 003.75 21z" /></svg>
        </div>
        <p class="text-[#1f1f1f] text-lg mb-1.5 font-medium">暂无公开图片</p>
        <p class="text-[#80868b] text-sm">成为第一个分享作品的创作者</p>
      </div>

      <!-- Pagination -->
      <div v-if="total > pageSize" class="flex justify-center mt-10">
        <div class="flex items-center gap-1.5">
          <button @click="currentPage > 1 && (currentPage--, loadGallery())" :disabled="currentPage <= 1"
            class="px-4 py-2 bg-white border border-[#e8eaed] rounded-full text-xs text-[#5f6368] hover:text-[#1f1f1f] hover:bg-[#f8f9fa] disabled:opacity-30 disabled:cursor-not-allowed transition-all">
            上一页
          </button>
          <button v-for="page in pageNumbers" :key="page" @click="currentPage = page; loadGallery()"
            class="min-w-[32px] h-8 rounded-full text-xs font-medium transition-all"
            :class="page === currentPage ? 'bg-gradient-to-r from-[#8b5cf6] to-[#06b6d4] text-white shadow-sm' : 'bg-white border border-[#e8eaed] text-[#5f6368] hover:text-[#1f1f1f] hover:bg-[#f8f9fa]'">
            {{ page }}
          </button>
          <button @click="currentPage < totalPages && (currentPage++, loadGallery())" :disabled="currentPage >= totalPages"
            class="px-4 py-2 bg-white border border-[#e8eaed] rounded-full text-xs text-[#5f6368] hover:text-[#1f1f1f] hover:bg-[#f8f9fa] disabled:opacity-30 disabled:cursor-not-allowed transition-all">
            下一页
          </button>
        </div>
      </div>

      <!-- Loading overlay for page changes -->
      <div v-if="loading && images.length > 0" class="fixed bottom-6 right-6 z-30">
        <div class="w-8 h-8 border-2 border-[#8b5cf6] border-t-transparent rounded-full animate-spin bg-white/80 backdrop-blur-sm"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getGallery } from '@/api/gallery'
import NavBar from '@/components/NavBar.vue'

const images = ref([])
const loading = ref(false)
const sortBy = ref('newest')
const currentPage = ref(1)
const pageSize = 20
const total = ref(0)
const sortOptions = [
  { value: 'newest', label: '最新' },
  { value: 'likes', label: '最热' }
]

const totalPages = computed(() => Math.ceil(total.value / pageSize))
const pageNumbers = computed(() => {
  const pages = []
  const p = totalPages.value
  const c = currentPage.value
  for (let i = Math.max(1, c - 2); i <= Math.min(p, c + 2); i++) pages.push(i)
  return pages
})

async function loadGallery() {
  loading.value = true
  try {
    const res = await getGallery({ page: currentPage.value, size: pageSize, sortBy: sortBy.value })
    images.value = res.data.records
    total.value = res.data.total
  } catch (e) {} finally {
    loading.value = false
  }
}

onMounted(loadGallery)
</script>
