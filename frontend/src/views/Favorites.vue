<template>
  <div class="min-h-screen bg-white">
    <NavBar />
    <div class="max-w-[1440px] mx-auto px-4 py-8">
      <!-- Title -->
      <h1 class="text-2xl font-bold text-[#1f1f1f] mb-8">我的收藏</h1>

      <!-- Loading Spinner -->
      <div v-if="loading && images.length === 0" class="py-20">
        <div class="w-8 h-8 border-2 border-[#8b5cf6] border-t-transparent rounded-full animate-spin mx-auto"></div>
      </div>

      <!-- Masonry -->
      <div v-else class="masonry">
        <div
          v-for="item in images"
          :key="item.id"
          class="masonry-item cursor-pointer group"
          @click="$router.push('/gallery/' + item.id)"
        >
          <div class="img-card">
            <img :src="item.imageUrl" loading="lazy" />
            <div class="card-meta">
              <p class="text-sm text-white line-clamp-1 font-medium">{{ item.prompt }}</p>
              <div class="flex items-center gap-1 mt-1">
                <span class="text-xs text-white/80 flex items-center gap-1">
                  <svg class="w-3 h-3" viewBox="0 0 24 24" fill="currentColor" stroke="none">
                    <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
                  </svg>
                  {{ item.likeCount || 0 }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Empty State -->
      <div v-if="!loading && images.length === 0" class="text-center py-20">
        <svg class="mx-auto mb-4 text-[#e8eaed]" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
          <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
        </svg>
        <p class="text-[#5f6368] text-lg mb-2">还没有收藏</p>
        <p class="text-[#80868b] text-sm">去 <router-link to="/gallery" class="text-[#8b5cf6] hover:text-[#a78bfa] font-medium">广场</router-link> 逛逛吧</p>
      </div>

      <!-- Pagination -->
      <div v-if="total > pageSize" class="flex justify-center mt-8">
        <div class="flex items-center gap-2">
          <button @click="currentPage > 1 && (currentPage--, loadFavorites())" :disabled="currentPage <= 1"
            class="px-4 py-2 rounded-full text-sm text-[#5f6368] hover:bg-[#f1f3f4] transition-colors disabled:opacity-30 disabled:cursor-not-allowed">
            上一页
          </button>
          <button v-for="page in pageNumbers" :key="page" @click="currentPage = page; loadFavorites()"
            class="min-w-[36px] h-9 rounded-full text-sm font-medium transition-all"
            :class="page === currentPage ? 'bg-gradient-to-r from-[#8b5cf6] to-[#06b6d4] text-white' : 'text-[#5f6368] hover:bg-[#f1f3f4]'">
            {{ page }}
          </button>
          <button @click="currentPage < totalPages && (currentPage++, loadFavorites())" :disabled="currentPage >= totalPages"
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
import { getMyFavorites } from '@/api/favorite'
import NavBar from '@/components/NavBar.vue'

const images = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = 12
const total = ref(0)

const totalPages = computed(() => Math.ceil(total.value / pageSize))
const pageNumbers = computed(() => {
  const pages = []
  for (let i = Math.max(1, currentPage.value - 2); i <= Math.min(totalPages.value, currentPage.value + 2); i++) pages.push(i)
  return pages
})

async function loadFavorites() {
  loading.value = true
  try {
    const res = await getMyFavorites({ page: currentPage.value, size: pageSize })
    images.value = res.data.records
    total.value = res.data.total
  } catch (e) {} finally {
    loading.value = false
  }
}

onMounted(loadFavorites)
</script>
