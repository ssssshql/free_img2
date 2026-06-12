<template>
  <div class="min-h-screen bg-white">
    <NavBar />
    <div class="max-w-[1440px] mx-auto px-4 md:px-6 py-6 md:py-8">
      <!-- Title -->
      <h1 class="text-xl md:text-2xl font-bold text-black mb-6 md:mb-8">管理后台</h1>

      <!-- Stat Cards -->
      <div class="grid grid-cols-2 md:grid-cols-4 gap-3 md:gap-4 mb-6 md:mb-8">
        <div class="p-4 md:p-6 rounded-xl md:rounded-2xl border border-[#e5e5e5] bg-white text-center">
          <p class="text-2xl md:text-3xl font-bold text-black leading-tight">{{ stats.totalUsers || 0 }}</p>
          <p class="text-[#999] text-xs md:text-sm mt-1.5 md:mt-2">总用户数</p>
        </div>
        <div class="p-4 md:p-6 rounded-xl md:rounded-2xl border border-[#e5e5e5] bg-white text-center">
          <p class="text-2xl md:text-3xl font-bold text-black leading-tight">{{ stats.pendingUsers || 0 }}</p>
          <p class="text-[#999] text-xs md:text-sm mt-1.5 md:mt-2">待审批</p>
        </div>
        <div class="p-4 md:p-6 rounded-xl md:rounded-2xl border border-[#e5e5e5] bg-white text-center">
          <p class="text-2xl md:text-3xl font-bold text-black leading-tight">{{ stats.totalImages || 0 }}</p>
          <p class="text-[#999] text-xs md:text-sm mt-1.5 md:mt-2">总图片数</p>
        </div>
        <div class="p-4 md:p-6 rounded-xl md:rounded-2xl border border-[#e5e5e5] bg-white text-center">
          <p class="text-2xl md:text-3xl font-bold text-black leading-tight">{{ inviteCodes.length || 0 }}</p>
          <p class="text-[#999] text-xs md:text-sm mt-1.5 md:mt-2">邀请码</p>
        </div>
      </div>

      <!-- Tab Switch -->
      <div class="flex gap-2 mb-5 md:mb-6 overflow-x-auto scrollbar-hide -mx-1 px-1">
        <button v-for="tab in tabs" :key="tab.name" @click="activeTab = tab.name"
          class="px-4 md:px-5 py-2 rounded-full text-xs md:text-sm font-medium transition-all duration-200 cursor-pointer shrink-0"
          :class="activeTab === tab.name
            ? 'bg-black text-white'
            : 'bg-[#f5f5f5] text-[#666] hover:bg-[#e8eaed]'">
          {{ tab.label }}
        </button>
      </div>

      <!-- Users Tab -->
      <div v-if="activeTab === 'users'">
        <div class="flex gap-2 flex-wrap mb-4 md:mb-5">
          <button v-for="f in userFilters" :key="f.value"
            class="px-3 md:px-4 py-1.5 rounded-full text-[11px] md:text-xs font-medium transition-all duration-200 cursor-pointer"
            :class="userFilter === f.value ? 'bg-black text-white' : 'bg-[#f5f5f5] text-[#666] hover:bg-[#e8eaed]'"
            @click="userFilter = f.value; userPage = 1; loadUsers()">{{ f.label }}</button>
        </div>

        <!-- Loading -->
        <div v-if="loadingUsers" class="flex items-center justify-center py-12">
          <div class="w-7 h-7 border-2 border-black border-t-transparent rounded-full animate-spin"></div>
        </div>

        <template v-else>
        <!-- Mobile: user cards -->
        <div v-if="users.length" class="md:hidden flex flex-col gap-2">
          <div v-for="row in users" :key="row.id"
            class="rounded-xl border border-[#e5e5e5] bg-white p-4">
            <div class="flex items-start justify-between mb-2">
              <div class="flex items-center gap-3 min-w-0">
                <div class="w-9 h-9 rounded-full overflow-hidden shrink-0" v-html="avatarSvg(row.username)"></div>
                <div class="min-w-0">
                  <p class="text-sm font-medium text-black truncate">{{ row.username }}</p>
                  <p v-if="row.nickname" class="text-xs text-[#999] truncate">{{ row.nickname }}</p>
                </div>
              </div>
              <span class="inline-block px-2 py-0.5 rounded-full text-[11px] font-medium shrink-0 ml-2"
                :class="statusClass(row.status)">
                {{ statusText(row.status) }}
              </span>
            </div>
            <div class="flex items-center gap-3 text-[11px] text-[#999] mb-3">
              <span>{{ row.role }}</span>
              <span v-if="row.lastLoginIp" class="font-mono">{{ row.lastLoginIp }}</span>
              <span>{{ row.createdAt }}</span>
            </div>
            <div class="flex gap-2">
              <button v-if="row.status === 0" @click="handleApprove(row.id)"
                class="px-3 py-1.5 rounded-full text-xs font-medium bg-black hover:bg-[#1a1a1a] text-white transition-colors cursor-pointer">通过</button>
              <button v-if="row.status === 0" @click="handleReject(row.id)"
                class="px-3 py-1.5 rounded-full text-xs font-medium bg-[#333] hover:bg-black text-white transition-colors cursor-pointer">拒绝</button>
              <button v-if="row.status === 1" @click="handleBan(row.id)"
                class="px-3 py-1.5 rounded-full text-xs font-medium bg-[#dc2626] hover:bg-[#b91c1c] text-white transition-colors cursor-pointer">封禁</button>
              <button v-if="row.status === 2 || row.status === 3" @click="handleApprove(row.id)"
                class="px-3 py-1.5 rounded-full text-xs font-medium bg-black hover:bg-[#1a1a1a] text-white transition-colors cursor-pointer">通过</button>
            </div>
          </div>
        </div>

        <!-- Desktop: user table -->
        <div v-if="users.length" class="hidden md:block rounded-2xl border border-[#e5e5e5] bg-white overflow-hidden">
          <div class="overflow-x-auto">
            <table class="w-full text-sm">
              <thead>
                <tr class="border-b border-[#e5e5e5]">
                  <th class="text-left px-5 py-3 text-[#999] font-medium">用户名</th>
                  <th class="text-left px-5 py-3 text-[#999] font-medium">昵称</th>
                  <th class="text-left px-5 py-3 text-[#999] font-medium">状态</th>
                  <th class="text-left px-5 py-3 text-[#999] font-medium">角色</th>
                  <th class="text-left px-5 py-3 text-[#999] font-medium">IP</th>
                  <th class="text-left px-5 py-3 text-[#999] font-medium">注册时间</th>
                  <th class="text-left px-5 py-3 text-[#999] font-medium">操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="row in users" :key="row.id" class="border-b border-[#e5e5e5] last:border-b-0 hover:bg-[#f5f5f5] transition-colors">
                  <td class="px-5 py-3">
                    <div class="flex items-center gap-2.5">
                      <div class="w-8 h-8 rounded-full overflow-hidden shrink-0" v-html="avatarSvg(row.username)"></div>
                      <span class="text-black">{{ row.username }}</span>
                    </div>
                  </td>
                  <td class="px-5 py-3 text-black">{{ row.nickname }}</td>
                  <td class="px-5 py-3">
                    <span class="inline-block px-2.5 py-0.5 rounded-full text-xs font-medium"
                      :class="statusClass(row.status)">
                      {{ statusText(row.status) }}
                    </span>
                  </td>
                  <td class="px-5 py-3 text-black">{{ row.role }}</td>
                  <td class="px-5 py-3 text-[#999] text-xs font-mono">{{ row.lastLoginIp || '-' }}</td>
                  <td class="px-5 py-3 text-[#999]">{{ row.createdAt }}</td>
                  <td class="px-5 py-3">
                    <div class="flex gap-2">
                      <button v-if="row.status === 0" @click="handleApprove(row.id)"
                        class="px-3 py-1.5 rounded-full text-xs font-medium bg-black hover:bg-[#1a1a1a] text-white transition-colors cursor-pointer">通过</button>
                      <button v-if="row.status === 0" @click="handleReject(row.id)"
                        class="px-3 py-1.5 rounded-full text-xs font-medium bg-[#333] hover:bg-black text-white transition-colors cursor-pointer">拒绝</button>
                      <button v-if="row.status === 1" @click="handleBan(row.id)"
                        class="px-3 py-1.5 rounded-full text-xs font-medium bg-[#dc2626] hover:bg-[#b91c1c] text-white transition-colors cursor-pointer">封禁</button>
                      <button v-if="row.status === 2 || row.status === 3" @click="handleApprove(row.id)"
                        class="px-3 py-1.5 rounded-full text-xs font-medium bg-black hover:bg-[#1a1a1a] text-white transition-colors cursor-pointer">通过</button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div v-if="!loadingUsers && users.length === 0" class="text-center py-12 text-[#999] text-sm">暂无数据</div>
        </template>

        <!-- Pagination -->
        <div v-if="userTotal > 10" class="flex justify-center mt-5 md:mt-6">
          <div class="flex items-center gap-1 md:gap-2">
            <button @click="userPage > 1 && (userPage--, loadUsers())" :disabled="userPage <= 1"
              class="px-3 md:px-4 py-2 rounded-full text-xs md:text-sm text-[#666] hover:bg-[#f5f5f5] transition-colors disabled:opacity-30 disabled:cursor-not-allowed">
              上一页
            </button>
            <button v-for="page in userPageNumbers" :key="page" @click="userPage = page; loadUsers()"
              class="min-w-[32px] md:min-w-[36px] h-8 md:h-9 rounded-full text-xs md:text-sm font-medium transition-all"
              :class="page === userPage ? 'bg-black text-white' : 'text-[#666] hover:bg-[#f5f5f5]'">
              {{ page }}
            </button>
            <button @click="userPage < userTotalPages && (userPage++, loadUsers())" :disabled="userPage >= userTotalPages"
              class="px-3 md:px-4 py-2 rounded-full text-xs md:text-sm text-[#666] hover:bg-[#f5f5f5] transition-colors disabled:opacity-30 disabled:cursor-not-allowed">
              下一页
            </button>
          </div>
        </div>
      </div>

      <!-- Invite Codes Tab -->
      <div v-if="activeTab === 'invite'">
        <div class="flex items-center gap-3 mb-4 md:mb-5 flex-wrap">
          <div class="flex items-center gap-2">
            <button @click="newCodeMaxUses > 1 && newCodeMaxUses--" class="w-8 h-8 bg-[#f5f5f5] rounded-lg text-[#666] hover:bg-[#e8eaed] flex items-center justify-center transition-colors cursor-pointer text-sm">-</button>
            <input v-model.number="newCodeMaxUses" type="number" min="1" max="100"
              class="w-14 h-8 rounded-lg bg-[#f5f5f5] border border-[#e5e5e5] text-center text-sm text-black outline-none focus:border-[#8b5cf6] px-1" />
            <button @click="newCodeMaxUses < 100 && newCodeMaxUses++" class="w-8 h-8 bg-[#f5f5f5] rounded-lg text-[#666] hover:bg-[#e8eaed] flex items-center justify-center transition-colors cursor-pointer text-sm">+</button>
          </div>
          <button class="px-4 md:px-5 py-2 rounded-full bg-black text-white text-xs md:text-sm font-medium hover:bg-[#1a1a1a] transition-colors cursor-pointer" @click="handleCreateCode">生成邀请码</button>
        </div>
        <div v-if="newCode" class="mb-4 md:mb-5 px-4 py-3 rounded-xl bg-[#f5f5f5] border border-[#e5e5e5] font-mono flex items-center gap-2">
          <span class="text-[#999] text-xs">新邀请码：</span>
          <span class="text-black text-sm font-semibold tracking-wide break-all">{{ newCode }}</span>
        </div>

        <!-- Loading -->
        <div v-if="loadingCodes" class="flex items-center justify-center py-12">
          <div class="w-7 h-7 border-2 border-black border-t-transparent rounded-full animate-spin"></div>
        </div>

        <template v-else>
        <!-- Mobile: invite code cards -->
        <div v-if="inviteCodes.length" class="md:hidden flex flex-col gap-2">
          <div v-for="row in inviteCodes" :key="row.id"
            class="rounded-xl border border-[#e5e5e5] bg-white p-4">
            <div class="flex items-start justify-between mb-2">
              <p class="text-sm font-mono font-semibold text-black break-all">{{ row.code }}</p>
              <span class="inline-block px-2 py-0.5 rounded-full text-[11px] font-medium shrink-0 ml-2"
                :class="row.status === 0 ? 'bg-[#f5f5f5] text-black' : 'bg-[#80868b]/10 text-[#999]'">
                {{ row.status === 0 ? '可用' : row.status === 1 ? '已用完' : '已禁用' }}
              </span>
            </div>
            <div class="flex items-center gap-3 text-[11px] text-[#999] mb-3">
              <span>{{ row.useCount }}/{{ row.maxUses }} 次</span>
              <span>{{ row.createdAt }}</span>
            </div>
            <div class="flex gap-2">
              <button v-if="row.status === 0"
                class="px-3 py-1.5 rounded-full text-xs font-medium bg-[#f5f5f5] hover:bg-[#e8eaed] text-[#333] transition-colors cursor-pointer"
                @click="copyInviteLink(row.code)">复制邀请链接</button>
              <button v-if="row.status === 0"
                class="px-3 py-1.5 rounded-full text-xs font-medium bg-[#333] hover:bg-black text-white transition-colors cursor-pointer"
                @click="handleDisableCode(row.id)">禁用</button>
            </div>
          </div>
        </div>

        <!-- Desktop: invite code table -->
        <div v-if="inviteCodes.length" class="hidden md:block rounded-2xl border border-[#e5e5e5] bg-white overflow-hidden">
          <div class="overflow-x-auto">
            <table class="w-full text-sm">
              <thead>
                <tr class="border-b border-[#e5e5e5]">
                  <th class="text-left px-5 py-3 text-[#999] font-medium">邀请码</th>
                  <th class="text-left px-5 py-3 text-[#999] font-medium">最大使用次数</th>
                  <th class="text-left px-5 py-3 text-[#999] font-medium">已使用</th>
                  <th class="text-left px-5 py-3 text-[#999] font-medium">状态</th>
                  <th class="text-left px-5 py-3 text-[#999] font-medium">创建时间</th>
                  <th class="text-left px-5 py-3 text-[#999] font-medium">操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="row in inviteCodes" :key="row.id" class="border-b border-[#e5e5e5] last:border-b-0 hover:bg-[#f5f5f5] transition-colors">
                  <td class="px-5 py-3 font-mono text-black">{{ row.code }}</td>
                  <td class="px-5 py-3 text-black">{{ row.maxUses }}</td>
                  <td class="px-5 py-3 text-black">{{ row.useCount }}</td>
                  <td class="px-5 py-3">
                    <span class="inline-block px-2.5 py-0.5 rounded-full text-xs font-medium"
                      :class="row.status === 0 ? 'bg-[#f5f5f5] text-black' : 'bg-[#80868b]/10 text-[#999]'">
                      {{ row.status === 0 ? '可用' : row.status === 1 ? '已用完' : '已禁用' }}
                    </span>
                  </td>
                  <td class="px-5 py-3 text-[#999]">{{ row.createdAt }}</td>
                  <td class="px-5 py-3">
                    <div class="flex gap-2">
                      <button v-if="row.status === 0" class="px-3 py-1.5 rounded-full text-xs font-medium bg-[#f5f5f5] hover:bg-[#e8eaed] text-[#333] transition-colors cursor-pointer" @click="copyInviteLink(row.code)">复制邀请链接</button>
                      <button v-if="row.status === 0" class="px-3 py-1.5 rounded-full text-xs font-medium bg-[#333] hover:bg-black text-white transition-colors cursor-pointer" @click="handleDisableCode(row.id)">禁用</button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div v-if="!loadingCodes && inviteCodes.length === 0" class="text-center py-12 text-[#999] text-sm">暂无数据</div>
        </template>
      </div>

      <!-- Settings Tab -->
      <div v-if="activeTab === 'settings'">
        <!-- 生成配置 -->
        <div class="rounded-xl md:rounded-2xl border border-[#e5e5e5] bg-white overflow-hidden">
          <div class="px-4 md:px-6 py-3 md:py-4 border-b border-[#e5e5e5]">
            <h3 class="text-sm font-semibold text-black">生成配置</h3>
          </div>
          <div class="px-4 md:px-6 py-4 md:py-5 space-y-5">
            <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-3">
              <div>
                <p class="text-sm text-black font-medium">最大生成张数</p>
                <p class="text-xs text-[#999] mt-0.5">单次生成图片的最大数量（n 参数）</p>
              </div>
              <div class="flex items-center gap-2 shrink-0">
                <button @click="editMaxN > 1 && editMaxN--"
                  class="w-8 h-8 bg-[#f5f5f5] rounded-lg text-[#666] hover:bg-[#e8eaed] flex items-center justify-center transition-colors cursor-pointer text-sm">-</button>
                <input v-model.number="editMaxN" type="number" min="1" max="20"
                  class="w-14 h-8 rounded-lg bg-[#f5f5f5] border border-[#e5e5e5] text-center text-sm text-black outline-none focus:border-black px-1" />
                <button @click="editMaxN < 20 && editMaxN++"
                  class="w-8 h-8 bg-[#f5f5f5] rounded-lg text-[#666] hover:bg-[#e8eaed] flex items-center justify-center transition-colors cursor-pointer text-sm">+</button>
                <button @click="saveMaxN"
                  class="px-4 py-1.5 rounded-full bg-black text-white text-xs font-medium hover:bg-[#1a1a1a] transition-colors cursor-pointer ml-2">保存</button>
              </div>
            </div>
          </div>
        </div>

        <!-- 聊天配置 -->
        <div class="rounded-xl md:rounded-2xl border border-[#e5e5e5] bg-white overflow-hidden mt-4 md:mt-5">
          <div class="px-4 md:px-6 py-3 md:py-4 border-b border-[#e5e5e5]">
            <h3 class="text-sm font-semibold text-black">聊天配置</h3>
          </div>
          <div class="px-4 md:px-6 py-4 md:py-5 space-y-4">
            <!-- 启用聊天 -->
            <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-3">
              <div>
                <p class="text-sm text-black font-medium">启用聊天功能</p>
                <p class="text-xs text-[#999] mt-0.5">关闭后前端将不显示聊天入口</p>
              </div>
              <button @click="chatEnabled = !chatEnabled"
                class="relative w-11 h-6 rounded-full transition-colors cursor-pointer shrink-0"
                :class="chatEnabled ? 'bg-black' : 'bg-[#e5e5e5]'">
                <span class="absolute top-0.5 left-0.5 w-5 h-5 bg-white rounded-full transition-transform shadow-sm"
                  :class="chatEnabled ? 'translate-x-5' : 'translate-x-0'"></span>
              </button>
            </div>

            <!-- 聊天模型 -->
            <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-3">
              <div>
                <p class="text-sm text-black font-medium">聊天模型</p>
                <p class="text-xs text-[#999] mt-0.5">API 使用的模型名称</p>
              </div>
              <input v-model="chatModel" type="text"
                class="w-full md:w-64 h-9 rounded-lg bg-[#f5f5f5] border border-[#e5e5e5] px-3 text-sm text-black outline-none focus:border-black" />
            </div>

            <div class="flex justify-end pt-2">
              <button @click="saveChatConfig"
                class="px-5 py-2 rounded-full bg-black text-white text-xs font-medium hover:bg-[#1a1a1a] transition-colors cursor-pointer">保存聊天配置</button>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getUsers, approveUser, rejectUser, banUser, getStats, createInviteCode, getInviteCodes, disableInviteCode, getConfigs, updateConfig } from '@/api/admin'
import { showToast } from '@/utils/request'
import NavBar from '@/components/NavBar.vue'
import multiavatar from '@multiavatar/multiavatar'

function avatarSvg(username) {
  return multiavatar(username || 'user')
}

const tabs = [
  { name: 'users', label: '用户管理' },
  { name: 'invite', label: '邀请码管理' },
  { name: 'settings', label: '系统设置' }
]

const activeTab = ref('users')
const stats = ref({})
const users = ref([])
const loadingUsers = ref(false)
const userFilter = ref(null)
const userPage = ref(1)
const userTotal = ref(0)

const inviteCodes = ref([])
const loadingCodes = ref(false)
const editMaxN = ref(3)
const newCodeMaxUses = ref(5)
const newCode = ref('')

// Chat config
const chatEnabled = ref(true)
const chatModel = ref('grok-4.3')

const userFilters = [
  { value: null, label: '全部' },
  { value: 0, label: '待审批' },
  { value: 1, label: '已通过' },
  { value: 2, label: '已拒绝' },
  { value: 3, label: '已封禁' }
]

const userTotalPages = computed(() => Math.ceil(userTotal.value / 10))
const userPageNumbers = computed(() => {
  const pages = []
  for (let i = Math.max(1, userPage.value - 2); i <= Math.min(userTotalPages.value, userPage.value + 2); i++) pages.push(i)
  return pages
})

function statusText(s) {
  return s === 0 ? '待审批' : s === 1 ? '已通过' : s === 2 ? '已拒绝' : '已封禁'
}

function statusClass(s) {
  if (s === 0) return 'bg-[#f5f5f5] text-black'
  if (s === 1) return 'bg-[#f5f5f5] text-black'
  if (s === 3) return 'bg-[#fef2f2] text-[#dc2626]'
  return 'bg-[#f5f5f5] text-[#666]'
}

async function loadStats() {
  try { const res = await getStats(); stats.value = res.data } catch (e) {}
}

async function loadUsers() {
  loadingUsers.value = true
  try {
    const params = { page: userPage.value, size: 10 }
    if (userFilter.value !== null) params.status = userFilter.value
    const res = await getUsers(params)
    users.value = res.data.records
    userTotal.value = res.data.total
  } catch (e) {} finally {
    loadingUsers.value = false
  }
}

async function handleApprove(id) {
  try { await approveUser(id); showToast('已通过', 'success'); loadUsers(); loadStats() } catch (e) {}
}

async function handleReject(id) {
  try { await rejectUser(id); showToast('已拒绝', 'success'); loadUsers(); loadStats() } catch (e) {}
}

async function handleBan(id) {
  try { await banUser(id); showToast('已封禁', 'success'); loadUsers(); loadStats() } catch (e) {}
}

async function handleCreateCode() {
  try {
    const res = await createInviteCode({ maxUses: newCodeMaxUses.value })
    newCode.value = res.data.code
    showToast('邀请码已生成', 'success')
    loadCodes()
  } catch (e) {}
}

async function loadCodes() {
  loadingCodes.value = true
  try { const res = await getInviteCodes({ page: 1, size: 50 }); inviteCodes.value = res.data.records } catch (e) {} finally { loadingCodes.value = false }
}

async function handleDisableCode(id) {
  try { await disableInviteCode(id); showToast('已禁用', 'success'); loadCodes() } catch (e) {}
}

function getInviteLink(code) {
  return `${window.location.origin}/register?invite=${encodeURIComponent(code)}`
}

async function copyInviteLink(code) {
  const link = getInviteLink(code)
  try {
    if (navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(link)
    } else {
      const textarea = document.createElement('textarea')
      textarea.value = link
      textarea.setAttribute('readonly', '')
      textarea.style.position = 'fixed'
      textarea.style.opacity = '0'
      document.body.appendChild(textarea)
      textarea.select()
      document.execCommand('copy')
      textarea.remove()
    }
    showToast('邀请链接已复制', 'success')
  } catch (e) {
    showToast('复制失败', 'error')
  }
}

async function loadConfigs() {
  try {
    const res = await getConfigs()
    const configs = res.data || []
    const maxNConf = configs.find(c => c.configKey === 'max_n')
    if (maxNConf) editMaxN.value = parseInt(maxNConf.configValue) || 3

    // Load chat config
    const chatEnabledConf = configs.find(c => c.configKey === 'chat_enabled')
    if (chatEnabledConf) chatEnabled.value = chatEnabledConf.configValue !== 'false'
    const chatModelConf = configs.find(c => c.configKey === 'chat_model')
    if (chatModelConf) chatModel.value = chatModelConf.configValue || 'grok-4.3'
  } catch {}
}

async function saveMaxN() {
  try {
    await updateConfig('max_n', { configValue: String(editMaxN.value) })
    showToast('已保存', 'success')
  } catch {}
}

async function saveChatConfig() {
  try {
    await Promise.all([
      updateConfig('chat_enabled', { configValue: String(chatEnabled.value) }),
      updateConfig('chat_model', { configValue: chatModel.value })
    ])
    showToast('聊天配置已保存', 'success')
  } catch {}
}

onMounted(() => {
  loadStats()
  loadUsers()
  loadCodes()
  loadConfigs()
})
</script>

<style scoped>
input[type="number"]::-webkit-inner-spin-button,
input[type="number"]::-webkit-outer-spin-button {
  -webkit-appearance: none;
  margin: 0;
}
input[type="number"] { -moz-appearance: textfield; }
</style>
