<template>
  <div class="min-h-screen bg-white">
    <NavBar />
    <div class="max-w-[1440px] mx-auto px-4 py-8">
      <!-- Title -->
      <h1 class="text-2xl font-bold text-[#1f1f1f] mb-6">我的作品</h1>

      <!-- Filter Tabs -->
      <div class="flex gap-2 mb-8">
        <button
          v-for="tab in filterTabs"
          :key="tab.value"
          @click="filter = tab.value; loadImages()"
          class="px-5 py-2 rounded-full text-sm font-medium transition-all duration-200 cursor-pointer"
          :class="filter === tab.value
            ? 'bg-gradient-to-r from-[#8b5cf6] to-[#06b6d4] text-white shadow-lg shadow-[#8b5cf6]/20'
            : 'bg-[#f1f3f4] text-[#5f6368] hover:bg-[#e8eaed]'">
          {{ tab.label }}
        </button>
      </div>

      <!-- Loading Spinner -->
      <div v-if="loading && images.length === 0" class="py-20">
        <div class="w-8 h-8 border-2 border-[#8b5cf6] border-t-transparent rounded-full animate-spin mx-auto"></div>
      </div>

      <!-- Masonry -->
      <div v-else class="masonry">
        <div
          v-for="item in images"
          :key="item.id"
          class="masonry-item"
        >
          <div class="img-card cursor-pointer group" @click="$router.push('/gallery/' + item.id)">
            <img :src="item.imageUrl" loading="lazy" />
          </div>
          <div class="mt-3 px-1">
            <p class="text-[#1f1f1f] text-sm leading-snug line-clamp-2 mb-3">{{ item.prompt }}</p>
            <!-- Footer: visibility toggle + delete -->
            <div class="flex items-center justify-between">
              <button @click.stop="toggleVis(item)"
                class="relative inline-flex h-5 w-9 items-center rounded-full transition-colors cursor-pointer"
                :class="item.visibility === 0 ? 'bg-gradient-to-r from-[#8b5cf6] to-[#06b6d4]' : 'bg-[#dadce0]'">
                <span class="inline-block h-3.5 w-3.5 rounded-full bg-white transition-transform shadow"
                  :class="item.visibility === 0 ? 'translate-x-[18px]' : 'translate-x-[3px]'"></span>
              </button>
              <button class="inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs text-[#ef4444] hover:bg-[#ef4444]/10 transition-all cursor-pointer" @click.stop="handleDelete(item.id)">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="3 6 5 6 21 6"></polyline>
                  <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                </svg>
                删除
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Empty State -->
      <div v-if="!loading && images.length === 0" class="text-center py-20">
        <svg class="mx-auto mb-4 text-[#e8eaed]" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
          <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
          <circle cx="8.5" cy="8.5" r="1.5"></circle>
          <polyline points="21 15 16 10 5 21"></polyline>
        </svg>
        <p class="text-[#5f6368] text-lg mb-2">还没有作品</p>
        <p class="text-[#80868b] text-sm">去 <router-link to="/generate" class="text-[#8b5cf6] hover:text-[#a78bfa] font-medium">生成图片</router-link> 吧</p>
      </div>

      <!-- Pagination -->
      <div v-if="total > pageSize" class="flex justify-center mt-8">
        <div class="flex items-center gap-2">
          <button @click="currentPage > 1 && (currentPage--, loadImages())" :disabled="currentPage <= 1"
            class="px-4 py-2 rounded-full text-sm text-[#5f6368] hover:bg-[#f1f3f4] transition-colors disabled:opacity-30 disabled:cursor-not-allowed">
            上一页
          </button>
          <button v-for="page in pageNumbers" :key="page" @click="currentPage = page; loadImages()"
            class="min-w-[36px] h-9 rounded-full text-sm font-medium transition-all"
            :class="page === currentPage ? 'bg-gradient-to-r from-[#8b5cf6] to-[#06b6d4] text-white' : 'text-[#5f6368] hover:bg-[#f1f3f4]'">
            {{ page }}
          </button>
          <button @click="currentPage < totalPages && (currentPage++, loadImages())" :disabled="currentPage >= totalPages"
            class="px-4 py-2 rounded-full text-sm text-[#5f6368] hover:bg-[#f1f3f4] transition-colors disabled:opacity-30 disabled:cursor-not-allowed">
            下一页
          </button>
        </div>
      </div>
    </div>

    <!-- Confirm Dialog -->
    <div v-if="showConfirm" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40" @click.self="showConfirm = false">
      <div class="p-8 w-full max-w-sm rounded-2xl shadow-[0_1px_3px_rgba(0,0,0,0.08)] bg-white">
        <h3 class="text-[#1f1f1f] font-bold text-lg mb-2">确认删除</h3>
        <p class="text-[#5f6368] text-sm mb-6">确定删除这张图片？此操作不可撤销。</p>
        <div class="flex justify-end gap-3">
          <button @click="showConfirm = false" class="px-5 py-2 rounded-full text-sm text-[#5f6368] hover:bg-[#f1f3f4] transition-colors">取消</button>
          <button @click="confirmDelete" class="px-5 py-2 rounded-full bg-[#ef4444] hover:bg-[#dc2626] text-sm text-white font-medium transition-colors">删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getMyImages, toggleVisibility, deleteImage } from '@/api/image'
import { showToast } from '@/utils/request'
import NavBar from '@/components/NavBar.vue'

const images = ref([])
const loading = ref(false)
const filter = ref('')
const currentPage = ref(1)
const pageSize = 12
const total = ref(0)
const showConfirm = ref(false)
const deleteId = ref(null)

const filterTabs = [
  { label: '全部', value: '' },
  { label: '公开', value: '0' },
  { label: '私有', value: '1' },
]

const totalPages = computed(() => Math.ceil(total.value / pageSize))
const pageNumbers = computed(() => {
  const pages = []
  for (let i = Math.max(1, currentPage.value - 2); i <= Math.min(totalPages.value, currentPage.value + 2); i++) pages.push(i)
  return pages
})

async function loadImages() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize }
    if (filter.value !== '') params.visibility = filter.value
    const res = await getMyImages(params)
    images.value = res.data.records
    total.value = res.data.total
  } catch (e) {} finally {
    loading.value = false
  }
}

async function toggleVis(item) {
  try {
    await toggleVisibility(item.id)
    showToast('已切换可见性', 'success')
    loadImages()
  } catch (e) {}
}

function handleDelete(id) {
  deleteId.value = id
  showConfirm.value = true
}

async function confirmDelete() {
  try {
    await deleteImage(deleteId.value)
    showToast('已删除', 'success')
    showConfirm.value = false
    loadImages()
  } catch (e) {}
}

onMounted(loadImages)
</script>
