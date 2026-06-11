<template>
  <div class="min-h-screen bg-white">
    <NavBar />
    <div class="max-w-[1440px] mx-auto px-4 py-8">
      <!-- Title -->
      <h1 class="text-2xl font-bold text-[#1f1f1f] mb-6">排行榜</h1>

      <!-- Sort Toggle -->
      <div class="flex gap-2 mb-8">
        <button
          class="px-5 py-2 rounded-full text-sm font-medium transition-all duration-200 cursor-pointer"
          :class="rankType === 'likes'
            ? 'bg-gradient-to-r from-[#8b5cf6] to-[#06b6d4] text-white shadow-lg shadow-[#8b5cf6]/20'
            : 'bg-[#f1f3f4] text-[#5f6368] hover:bg-[#e8eaed]'"
          @click="rankType = 'likes'; loadRanking()">
          最热
        </button>
        <button
          class="px-5 py-2 rounded-full text-sm font-medium transition-all duration-200 cursor-pointer"
          :class="rankType === 'views'
            ? 'bg-gradient-to-r from-[#8b5cf6] to-[#06b6d4] text-white shadow-lg shadow-[#8b5cf6]/20'
            : 'bg-[#f1f3f4] text-[#5f6368] hover:bg-[#e8eaed]'"
          @click="rankType = 'views'; loadRanking()">
          最多浏览
        </button>
      </div>

      <!-- Loading Spinner -->
      <div v-if="loading && images.length === 0" class="py-20">
        <div class="w-8 h-8 border-2 border-[#8b5cf6] border-t-transparent rounded-full animate-spin mx-auto"></div>
      </div>

      <!-- Masonry -->
      <div v-else class="masonry">
        <div
          v-for="(item, index) in images"
          :key="item.id"
          class="masonry-item cursor-pointer group"
          @click="$router.push('/gallery/' + item.id)"
        >
          <div class="relative">
            <div class="img-card">
              <img :src="item.imageUrl" loading="lazy" />
              <!-- Top 3 Badge -->
              <div v-if="index < 3"
                class="absolute top-3 left-3 z-10 w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold shadow-md"
                :class="index === 0 ? 'bg-[#fbbf24] text-[#0a0a0f]' : index === 1 ? 'bg-[#9ca3af] text-[#0a0a0f]' : 'bg-gradient-to-r from-[#8b5cf6] to-[#06b6d4] text-white'">
                {{ index + 1 }}
              </div>
            </div>
          </div>
          <div class="mt-3 px-1">
            <p class="text-[#1f1f1f] text-sm leading-snug line-clamp-2 mb-2">{{ item.prompt }}</p>
            <div class="flex items-center justify-between">
              <span class="text-[#80868b] text-xs">{{ item.nickname || item.username }}</span>
              <span class="text-xs text-[#80868b] flex items-center gap-1">
                <template v-if="rankType === 'likes'">
                  <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
                  </svg>
                  {{ item.likeCount || 0 }}
                </template>
                <template v-else>
                  <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                    <circle cx="12" cy="12" r="3"/>
                  </svg>
                  {{ item.viewCount || 0 }}
                </template>
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- Empty State -->
      <div v-if="!loading && images.length === 0" class="text-center py-20">
        <svg class="w-12 h-12 mx-auto mb-4 text-[#e8eaed]" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
          <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
          <circle cx="8.5" cy="8.5" r="1.5"/>
          <polyline points="21 15 16 10 5 21"/>
        </svg>
        <p class="text-[#5f6368] text-base">暂无排行数据</p>
      </div>

      <!-- Pagination -->
      <div v-if="total > pageSize" class="flex justify-center mt-8">
        <div class="flex items-center gap-2">
          <button @click="currentPage > 1 && (currentPage--, loadRanking())" :disabled="currentPage <= 1"
            class="px-4 py-2 rounded-full text-sm text-[#5f6368] hover:bg-[#f1f3f4] transition-colors disabled:opacity-30 disabled:cursor-not-allowed">
            上一页
          </button>
          <button v-for="page in pageNumbers" :key="page" @click="currentPage = page; loadRanking()"
            class="min-w-[36px] h-9 rounded-full text-sm font-medium transition-all"
            :class="page === currentPage ? 'bg-gradient-to-r from-[#8b5cf6] to-[#06b6d4] text-white' : 'text-[#5f6368] hover:bg-[#f1f3f4]'">
            {{ page }}
          </button>
          <button @click="currentPage < totalPages && (currentPage++, loadRanking())" :disabled="currentPage >= totalPages"
            class="px-4 py-2 rounded-full text-sm text-[#5f6368] hover:bg-[#f1f3f4] transition-colors disabled:opacity-30 disabled:cursor-not-allowed">
            下一页
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getRanking } from '@/api/ranking'
import NavBar from '@/components/NavBar.vue'

const images = ref([])
const loading = ref(false)
const rankType = ref('likes')
const currentPage = ref(1)
const pageSize = 20
const total = ref(0)

const totalPages = computed(() => Math.ceil(total.value / pageSize))
const pageNumbers = computed(() => {
  const pages = []
  for (let i = Math.max(1, currentPage.value - 2); i <= Math.min(totalPages.value, currentPage.value + 2); i++) pages.push(i)
  return pages
})

async function loadRanking() {
  loading.value = true
  try {
    const res = await getRanking({ type: rankType.value, page: currentPage.value, size: pageSize })
    images.value = res.data.records
    total.value = res.data.total
  } catch (e) {} finally {
    loading.value = false
  }
}

onMounted(loadRanking)
</script>
