<template>
  <div class="h-screen bg-white flex flex-col overflow-hidden">
    <NavBar />

    <div class="flex-1 flex overflow-hidden">
      <!-- 左侧导航 -->
      <aside class="hidden lg:flex w-[260px] shrink-0 flex-col bg-white border-r border-[#f0f0f0]">
        <div class="px-4 pt-5 pb-2">
          <button @click="newConversation"
            class="flex items-center gap-2 text-[13px] text-[#555] hover:text-black transition-colors cursor-pointer">
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.8"><path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L10.582 16.07a4.5 4.5 0 01-1.897 1.13L6 18l.8-2.685a4.5 4.5 0 011.13-1.897l8.932-8.931zm0 0L19.5 7.125M18 14v4.75A2.25 2.25 0 0115.75 21H5.25A2.25 2.25 0 013 18.75V8.25A2.25 2.25 0 015.25 6H10" /></svg>
            发起新对话
          </button>
        </div>

        <div class="px-4 pb-3">
          <div class="flex items-center gap-2 h-8 px-2.5 rounded-lg bg-[#f7f7f7] text-[#aaa]">
            <svg class="w-3.5 h-3.5 shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" /></svg>
            <input v-model="searchQuery" placeholder="搜索对话" class="flex-1 bg-transparent text-[12px] text-[#333] outline-none placeholder:text-[#bbb]" />
          </div>
        </div>

        <div class="flex-1 overflow-y-auto soft-scrollbar px-3 pb-3">
          <p class="text-[12px] text-[#bbb] px-1 mb-2">最近对话</p>
          <div class="space-y-1">
            <button v-for="conv in filteredConversations" :key="conv.id"
              @click="selectConversation(conv)"
              class="group w-full text-left transition-all duration-150 cursor-pointer rounded-lg px-2.5 py-3"
              :class="currentConversation?.id === conv.id
                ? 'bg-[#f5f5f5] text-[#111]'
                : 'bg-transparent text-[#777] hover:bg-[#fafafa] hover:text-[#333]'">
              <div class="flex items-center gap-2">
                <div class="min-w-0 flex-1">
                  <span class="block truncate text-[12px] leading-[1.4]">{{ conv.title || '新对话' }}</span>
                  <span class="block mt-0.5 text-[10px] leading-none text-[#c5c5c5]">{{ formatConversationTime(conv) }}</span>
                </div>
                <span @click.stop="deleteConversation(conv.id)"
                  class="flex h-5 w-5 shrink-0 items-center justify-center text-[#c8c8c8] opacity-0 hover:text-[#d14747] group-hover:opacity-100 transition-opacity">
                  <svg class="w-3 h-3" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2.4"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" /></svg>
                </span>
              </div>
            </button>
          </div>
        </div>

        <div class="px-4 py-3 flex items-center gap-3">
          <button @click="settingsOpen = !settingsOpen"
            class="flex items-center gap-2 text-[13px] text-[#999] hover:text-[#333] transition-colors cursor-pointer">
            <svg class="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.8"><path stroke-linecap="round" stroke-linejoin="round" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.066 2.573c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.573 1.066c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.066-2.573c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" /><path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /></svg>
            设置
          </button>
          <button @click="deleteConversation(currentConversation?.id)" v-if="currentConversation"
            class="flex items-center gap-2 text-[13px] text-[#ccc] hover:text-[#d14747] transition-colors cursor-pointer">
            <svg class="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.8"><path stroke-linecap="round" stroke-linejoin="round" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" /></svg>
            删除
          </button>
        </div>
      </aside>

      <!-- 主内容区 -->
      <main class="flex-1 min-w-0 flex flex-col bg-white">
        <!-- 移动端顶栏 -->
        <div class="lg:hidden h-11 px-4 flex items-center justify-between shrink-0">
          <button @click="mobileSidebarOpen = true" class="w-8 h-8 flex items-center justify-center text-[#999]">
            <svg class="w-[18px] h-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.8"><path stroke-linecap="round" stroke-linejoin="round" d="M4 7h16M4 12h16M4 17h10" /></svg>
          </button>
          <p class="text-[13px] font-medium text-[#333] truncate max-w-[200px]">{{ currentConversation?.title || '新对话' }}</p>
          <div class="flex items-center gap-1">
            <button @click="settingsOpen = !settingsOpen" class="w-8 h-8 flex items-center justify-center text-[#999]">
              <svg class="w-[18px] h-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.8"><path stroke-linecap="round" stroke-linejoin="round" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.066 2.573c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.573 1.066c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.066-2.573c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" /><path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /></svg>
            </button>
            <button @click="newConversation" class="w-8 h-8 flex items-center justify-center text-[#999]">
              <svg class="w-[18px] h-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.8"><path stroke-linecap="round" stroke-linejoin="round" d="M12 5v14m7-7H5" /></svg>
            </button>
          </div>
        </div>

        <!-- 移动端侧边栏 -->
        <div v-if="mobileSidebarOpen" class="fixed inset-0 z-50 lg:hidden" @click="mobileSidebarOpen = false">
          <div class="absolute inset-0 bg-black/15"></div>
          <div class="absolute left-0 top-0 bottom-0 w-72 bg-white flex flex-col shadow-2xl" @click.stop>
            <div class="px-4 pt-5 pb-2 flex items-center justify-between">
              <button @click="newConversation(); mobileSidebarOpen = false"
                class="flex items-center gap-2 text-[13px] text-[#555] hover:text-black transition-colors">
                <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.8"><path stroke-linecap="round" stroke-linejoin="round" d="M12 5v14m7-7H5" /></svg>
                发起新对话
              </button>
              <button @click="mobileSidebarOpen = false" class="w-8 h-8 flex items-center justify-center text-[#999]">
                <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" /></svg>
              </button>
            </div>
            <div class="flex-1 overflow-y-auto soft-scrollbar px-3 pb-3">
              <p class="text-[13px] text-[#bbb] px-1 mb-2">最近对话</p>
              <div class="space-y-1">
                <button v-for="conv in conversations" :key="conv.id"
                  @click="selectConversation(conv); mobileSidebarOpen = false"
                  class="w-full text-left rounded-lg px-2.5 py-3 transition-colors"
                  :class="currentConversation?.id === conv.id ? 'bg-[#f5f5f5] text-[#111]' : 'text-[#777]'">
                  <span class="block truncate text-[12px] leading-[1.4]">{{ conv.title || '新对话' }}</span>
                  <span class="block mt-0.5 text-[10px] leading-none text-[#c5c5c5]">{{ formatConversationTime(conv) }}</span>
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- 消息区 -->
        <div ref="messagesContainer" class="flex-1 overflow-y-auto soft-scrollbar bg-white flex flex-col">
          <!-- 空态 -->
          <div v-if="!currentConversation || currentConversation.messages.length === 0"
            class="h-full flex flex-col items-center justify-center px-6">
            <div class="text-[#e5e5e5] mb-5">
              <svg class="w-12 h-12" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="0.8"><path stroke-linecap="round" stroke-linejoin="round" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" /></svg>
            </div>
            <p class="text-[15px] text-[#bbb]">写下你的问题或想法</p>
          </div>

          <!-- 对话流 -->
          <div v-else class="chat-content-area pt-8 pb-2 px-6 lg:px-10">
            <div class="space-y-6">
              <section v-for="(msg, i) in currentConversation.messages" :key="i">
                <!-- 用户消息 -->
                <div v-if="msg.role === 'user'" class="flex justify-end mb-1">
                  <div class="max-w-[70%] rounded-2xl bg-[#f5f5f5] px-4 py-2.5 text-[16px] leading-[1.75] text-[#111] whitespace-pre-wrap break-words">
                    {{ msg.content }}
                  </div>
                </div>

                <!-- AI 消息 -->
                <div v-else>
                  <div class="markdown-body text-[16px] leading-[1.85] text-[#333] break-words" @click="handleMarkdownClick" v-html="renderMarkdown(msg.content)"></div>
                  <div v-if="msg.loading" class="mt-1 flex items-center gap-1.5 text-[#bbb]">
                    <span class="w-1 h-1 rounded-full bg-[#bbb] animate-pulse"></span>
                    <span class="w-1 h-1 rounded-full bg-[#bbb] animate-pulse" style="animation-delay:0.15s"></span>
                    <span class="w-1 h-1 rounded-full bg-[#bbb] animate-pulse" style="animation-delay:0.3s"></span>
                  </div>
                  <span v-if="!msg.loading && msg.time" class="block mt-2 text-[11px] text-[#ccc]">{{ formatDateTime(msg.time) }}</span>
                </div>
              </section>
            </div>
          </div>
        </div>

        <!-- 输入区 -->
        <div class="shrink-0 bg-white px-6 pt-0 pb-10 lg:px-10">
          <div class="chat-input-area">
            <div class="flex items-end gap-3 border border-[#ddd] rounded-3xl px-5 py-3.5 focus-within:border-[#aaa] transition-colors">
              <textarea
                v-model="inputMessage"
                @keydown.enter.exact.prevent="sendMessage"
                placeholder="输入消息，Enter 发送，Shift + Enter 换行"
                ref="textareaRef"
                class="flex-1 min-h-[60px] max-h-52 resize-none bg-transparent text-[14px] leading-relaxed text-[#111] outline-none placeholder:text-[#bbb] overflow-y-auto"
              ></textarea>
              <button
                @click="loading ? stopGeneration() : sendMessage()"
                :disabled="!loading && !inputMessage.trim()"
                class="mb-0.5 h-8 w-8 shrink-0 rounded-full bg-black text-white flex items-center justify-center transition-all disabled:bg-[#ddd] disabled:text-[#bbb] disabled:cursor-not-allowed cursor-pointer hover:bg-[#333]">
                <svg v-if="!loading" class="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2.5">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M5 12h14m0 0l-5-5m5 5l-5 5" />
                </svg>
                <svg v-else class="w-3 h-3" viewBox="0 0 24 24" fill="currentColor">
                  <rect x="7" y="7" width="10" height="10" rx="1.5" />
                </svg>
              </button>
            </div>
          </div>
        </div>
      </main>
    </div>

    <!-- 设置抽屉 -->
    <Teleport to="body">
      <Transition name="drawer">
        <div v-if="settingsOpen" class="fixed inset-0 z-[100] flex justify-end" @click.self="settingsOpen = false">
          <div class="absolute inset-0 bg-black/15"></div>
          <div class="relative w-[360px] max-w-[85vw] bg-white flex flex-col">
            <div class="flex items-center justify-between px-6 py-4 border-b border-[#f0f0f0]">
              <h2 class="text-[14px] font-medium text-[#111]">设置</h2>
              <button @click="settingsOpen = false"
                class="w-7 h-7 rounded-md flex items-center justify-center text-[#aaa] hover:text-[#333] hover:bg-[#f5f5f5] transition-colors cursor-pointer">
                <svg class="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2.5"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" /></svg>
              </button>
            </div>
            <div class="flex-1 overflow-y-auto px-6 py-5 flex flex-col gap-3">
              <div>
                <label class="text-[13px] font-medium text-[#333]">System Prompt</label>
                <p class="text-[12px] text-[#aaa] mt-0.5">定义 AI 的角色和行为方式</p>
              </div>
              <textarea
                v-model="systemPrompt"
                @blur="saveSystemPrompt"
                placeholder="You are a helpful assistant."
                class="flex-1 min-h-[280px] resize-none rounded-xl bg-[#f7f7f7] border border-transparent focus:border-[#e0e0e0] px-4 py-3 text-[13px] leading-relaxed text-[#333] outline-none transition-colors placeholder:text-[#ccc]"
              ></textarea>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import hljs from 'highlight.js/lib/common'
import { chatStream } from '@/api/chat'
import NavBar from '@/components/NavBar.vue'

const STORAGE_KEY = 'chat_conversations'
const SYSTEM_PROMPT_KEY = 'chat_system_prompt'

const conversations = ref([])
const currentConversation = ref(null)
const inputMessage = ref('')
const loading = ref(false)
const mobileSidebarOpen = ref(false)
const settingsOpen = ref(false)
const systemPrompt = ref('')
const searchQuery = ref('')
const streamController = ref(null)
const messagesContainer = ref(null)
const textareaRef = ref(null)

const CODE_LANGUAGE_ALIASES = {
  js: 'javascript',
  jsx: 'javascript',
  ts: 'typescript',
  tsx: 'typescript',
  sh: 'bash',
  shell: 'bash',
  zsh: 'bash',
  yml: 'yaml',
  py: 'python',
  rb: 'ruby',
  csharp: 'csharp',
  'c#': 'csharp',
  cpp: 'cpp',
  'c++': 'cpp',
  vue: 'xml',
  html: 'xml'
}

function escapeHtml(value) {
  return String(value || '').replace(/[&<>"']/g, ch => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
  }[ch]))
}

function normalizeCodeLanguage(lang) {
  const raw = String(lang || '').trim().toLowerCase().split(/\s+/)[0].replace(/[^a-z0-9+#-]/g, '')
  return CODE_LANGUAGE_ALIASES[raw] || raw
}

function highlightCode(code, lang) {
  const language = normalizeCodeLanguage(lang)
  if (language && hljs.getLanguage(language)) {
    return hljs.highlight(code || '', { language, ignoreIllegals: true }).value
  }
  return hljs.highlightAuto(code || '').value
}

function displayCodeLanguage(lang) {
  return String(lang || '').trim().split(/\s+/)[0] || 'text'
}

function encodeCodePayload(value) {
  try {
    return btoa(unescape(encodeURIComponent(String(value || ''))))
  } catch (e) {
    return ''
  }
}

function decodeCodePayload(value) {
  try {
    return decodeURIComponent(escape(atob(value || '')))
  } catch (e) {
    return ''
  }
}

function fallbackCopyText(text) {
  const textarea = document.createElement('textarea')
  textarea.value = text
  textarea.setAttribute('readonly', '')
  textarea.style.position = 'fixed'
  textarea.style.opacity = '0'
  document.body.appendChild(textarea)
  textarea.select()
  document.execCommand('copy')
  textarea.remove()
}

async function copyCodeBlock(button) {
  const code = decodeCodePayload(button.dataset.code || '')
  if (!code) return
  try {
    if (navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(code)
    } else {
      fallbackCopyText(code)
    }
    button.textContent = '已复制'
    button.classList.add('copied')
    setTimeout(() => {
      button.textContent = '复制'
      button.classList.remove('copied')
    }, 1200)
  } catch (e) {
    button.textContent = '失败'
    setTimeout(() => { button.textContent = '复制' }, 1200)
  }
}

function handleMarkdownClick(event) {
  const button = event.target.closest?.('.code-copy-btn')
  if (!button) return
  copyCodeBlock(button)
}

const markdownRenderer = {
  code({ text, lang }) {
    const language = normalizeCodeLanguage(lang)
    const label = displayCodeLanguage(lang)
    const payload = encodeCodePayload(text)
    return `<pre class="code-block"><div class="code-block__header"><span class="code-block__lang">${escapeHtml(label)}</span><button class="code-copy-btn" type="button" data-code="${payload}">复制</button></div><code class="language-${escapeHtml(language || 'plaintext')}">${highlightCode(text, language)}</code></pre>`
  }
}

marked.use({
  gfm: true,
  breaks: true,
  async: false,
  renderer: markdownRenderer
})

const filteredConversations = computed(() => {
  if (!searchQuery.value.trim()) return conversations.value
  const q = searchQuery.value.toLowerCase()
  return conversations.value.filter(c => (c.title || '').toLowerCase().includes(q))
})

function renderMarkdown(content) {
  return DOMPurify.sanitize(marked.parse(content || ''), {
    ADD_ATTR: ['class', 'data-code']
  })
}

function formatDateTime(ts) {
  if (!ts) return ''
  const d = new Date(ts)
  const pad = n => String(n).padStart(2, '0')
  return `${pad(d.getMonth() + 1)}/${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function formatConversationTime(conv) {
  const ts = conv.messages?.[conv.messages.length - 1]?.time || Number(conv.id)
  return formatDateTime(ts)
}

function createConversationTitle(text) {
  const title = text.replace(/\s+/g, ' ').trim()
  return title.length > 22 ? `${title.slice(0, 22)}…` : title
}

function resetStaleLoadingMessages() {
  let changed = false
  conversations.value.forEach(conv => {
    conv.messages?.forEach(msg => {
      if (msg.loading) {
        msg.loading = false
        if (!msg.content) msg.content = '上次回复中断，请重新发送消息。'
        changed = true
      }
    })
  })
  if (changed) saveConversations()
}

function loadConversations() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    if (saved) {
      conversations.value = JSON.parse(saved)
      resetStaleLoadingMessages()
      if (conversations.value.length > 0 && !currentConversation.value) {
        currentConversation.value = conversations.value[0]
      }
    }
  } catch (e) {
    conversations.value = []
  }
}

function loadSystemPrompt() {
  systemPrompt.value = localStorage.getItem(SYSTEM_PROMPT_KEY) || ''
}

function saveSystemPrompt() {
  localStorage.setItem(SYSTEM_PROMPT_KEY, systemPrompt.value)
}

function saveConversations() {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(conversations.value))
}

function newConversation() {
  const conv = {
    id: Date.now().toString(),
    title: '',
    messages: []
  }
  conversations.value.unshift(conv)
  currentConversation.value = conv
  saveConversations()
}

function selectConversation(conv) {
  currentConversation.value = conv
  nextTick(scrollToBottom)
}

function deleteConversation(id) {
  if (!id) return
  conversations.value = conversations.value.filter(c => c.id !== id)
  if (currentConversation.value?.id === id) {
    currentConversation.value = conversations.value[0] || null
  }
  saveConversations()
}

function scrollToBottom() {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

function stopGeneration() {
  streamController.value?.abort()
  streamController.value = null
  if (currentConversation.value) {
    const loadingMsg = currentConversation.value.messages.findLast?.(m => m.loading)
    if (loadingMsg) {
      loadingMsg.loading = false
      if (!loadingMsg.content) loadingMsg.content = '已停止生成。'
    }
    saveConversations()
  }
  loading.value = false
}

function sendMessage() {
  const text = inputMessage.value.trim()
  if (!text || loading.value) return

  if (!currentConversation.value) {
    newConversation()
  }

  const conv = currentConversation.value

  conv.messages.push({ role: 'user', content: text, time: Date.now() })

  if (!conv.title) {
    conv.title = createConversationTitle(text)
  }

  inputMessage.value = ''
  loading.value = true
  streamController.value = new AbortController()

  conv.messages.push({ role: 'assistant', content: '', loading: true, time: Date.now() })
  const aiIdx = conv.messages.length - 1

  saveConversations()
  nextTick(scrollToBottom)

  const apiMessages = conv.messages
    .filter((m, i) => i !== aiIdx)
    .filter(m => m.content)
    .map(m => ({ role: m.role, content: m.content }))

  chatStream(
    apiMessages,
    (chunk) => {
      conv.messages[aiIdx].content += chunk
      nextTick(scrollToBottom)
    },
    () => {
      conv.messages[aiIdx].loading = false
      loading.value = false
      streamController.value = null
      saveConversations()
    },
    () => {
      conv.messages[aiIdx].content = conv.messages[aiIdx].content || '请求失败，请稍后重试'
      conv.messages[aiIdx].loading = false
      loading.value = false
      streamController.value = null
      saveConversations()
    },
    systemPrompt.value || undefined,
    streamController.value.signal
  )
}

onMounted(() => {
  loadConversations()
  loadSystemPrompt()
  nextTick(scrollToBottom)
})
</script>

<style scoped>
.soft-scrollbar {
  scrollbar-width: thin;
  scrollbar-color: rgba(0, 0, 0, 0.04) transparent;
}

.soft-scrollbar::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

.soft-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}

.soft-scrollbar::-webkit-scrollbar-thumb {
  background-color: rgba(0, 0, 0, 0.04);
  border-radius: 999px;
  border: 2px solid transparent;
  background-clip: content-box;
}

.soft-scrollbar::-webkit-scrollbar-thumb:hover {
  background-color: rgba(0, 0, 0, 0.08);
}

.soft-scrollbar::-webkit-scrollbar-button {
  display: none;
  width: 0;
  height: 0;
}

.chat-content-area {
  width: 100%;
  max-width: 860px;
  margin-inline: auto;
}

.chat-input-area {
  width: 100%;
  max-width: 720px;
  margin-inline: auto;
}

.drawer-enter-active,
.drawer-leave-active {
  transition: opacity 0.2s ease;
}
.drawer-enter-active > div:last-child,
.drawer-leave-active > div:last-child {
  transition: transform 0.2s cubic-bezier(0.16, 1, 0.3, 1);
}
.drawer-enter-from,
.drawer-leave-to {
  opacity: 0;
}
.drawer-enter-from > div:last-child,
.drawer-leave-to > div:last-child {
  transform: translateX(100%);
}

.markdown-body :deep(*) {
  margin-top: 0;
}

.markdown-body :deep(p) {
  margin-bottom: 0.8rem;
}

.markdown-body :deep(p:last-child),
.markdown-body :deep(ul:last-child),
.markdown-body :deep(ol:last-child),
.markdown-body :deep(pre:last-child),
.markdown-body :deep(blockquote:last-child) {
  margin-bottom: 0;
}

.markdown-body :deep(ul),
.markdown-body :deep(ol) {
  margin: 0 0 0.8rem 1.2rem;
  padding: 0;
}

.markdown-body :deep(ul) {
  list-style: disc;
}

.markdown-body :deep(ol) {
  list-style: decimal;
}

.markdown-body :deep(li + li) {
  margin-top: 0.3rem;
}

.markdown-body :deep(strong) {
  font-weight: 600;
  color: #111;
}

.markdown-body :deep(a) {
  color: #111;
  text-decoration: underline;
  text-underline-offset: 3px;
}

.markdown-body :deep(code) {
  border-radius: 0.25rem;
  background: #f5f5f5;
  padding: 0.1rem 0.25rem;
  font-size: 0.85em;
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
}

.markdown-body :deep(pre.code-block) {
  margin: 0 0 0.95rem;
  overflow: hidden;
  border: 1px solid #24272e;
  border-radius: 0.9rem;
  background: #0d1117;
  color: #c9d1d9;
  box-shadow: 0 14px 40px rgba(13, 17, 23, 0.14);
}

.markdown-body :deep(.code-block__header) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
  height: 2.35rem;
  border-bottom: 1px solid #24272e;
  background: linear-gradient(180deg, #161b22 0%, #111820 100%);
  padding: 0 0.75rem 0 0.95rem;
}

.markdown-body :deep(.code-block__lang) {
  color: #8b949e;
  font-size: 0.72rem;
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.markdown-body :deep(.code-copy-btn) {
  border: 1px solid #30363d;
  border-radius: 999px;
  background: #0d1117;
  padding: 0.22rem 0.65rem;
  color: #8b949e;
  font-size: 0.72rem;
  line-height: 1.2;
  cursor: pointer;
  transition: all 0.16s ease;
}

.markdown-body :deep(.code-copy-btn:hover) {
  border-color: #484f58;
  background: #161b22;
  color: #f0f6fc;
}

.markdown-body :deep(.code-copy-btn.copied) {
  border-color: #238636;
  background: rgba(35, 134, 54, 0.14);
  color: #7ee787;
}

.markdown-body :deep(pre.code-block code) {
  display: block;
  overflow-x: auto;
  background: transparent;
  padding: 1rem 1.1rem 1.1rem;
  color: inherit;
  font-size: 0.86rem;
  line-height: 1.75;
  white-space: pre;
  tab-size: 2;
}

.markdown-body :deep(pre.code-block code::selection),
.markdown-body :deep(pre.code-block code *::selection) {
  background: #2f81f7;
  color: #fff;
}

.markdown-body :deep(pre.code-block code::-moz-selection),
.markdown-body :deep(pre.code-block code *::-moz-selection) {
  background: #2f81f7;
  color: #fff;
}

.markdown-body :deep(pre.code-block code::-webkit-scrollbar) {
  height: 8px;
}

.markdown-body :deep(pre.code-block code::-webkit-scrollbar-track) {
  background: transparent;
}

.markdown-body :deep(pre.code-block code::-webkit-scrollbar-thumb) {
  background: #30363d;
  border-radius: 999px;
}

.markdown-body :deep(.hljs-comment),
.markdown-body :deep(.hljs-quote) {
  color: #8b949e;
  font-style: italic;
}

.markdown-body :deep(.hljs-keyword),
.markdown-body :deep(.hljs-selector-tag),
.markdown-body :deep(.hljs-subst) {
  color: #ff7b72;
  font-weight: 600;
}

.markdown-body :deep(.hljs-string),
.markdown-body :deep(.hljs-doctag),
.markdown-body :deep(.hljs-regexp) {
  color: #a5d6ff;
}

.markdown-body :deep(.hljs-number),
.markdown-body :deep(.hljs-literal),
.markdown-body :deep(.hljs-variable),
.markdown-body :deep(.hljs-template-variable) {
  color: #79c0ff;
}

.markdown-body :deep(.hljs-title),
.markdown-body :deep(.hljs-title.function_),
.markdown-body :deep(.hljs-function) {
  color: #d2a8ff;
}

.markdown-body :deep(.hljs-attr),
.markdown-body :deep(.hljs-attribute),
.markdown-body :deep(.hljs-property),
.markdown-body :deep(.hljs-meta),
.markdown-body :deep(.hljs-selector-attr) {
  color: #ffa657;
}

.markdown-body :deep(.hljs-tag),
.markdown-body :deep(.hljs-name),
.markdown-body :deep(.hljs-built_in),
.markdown-body :deep(.hljs-type),
.markdown-body :deep(.hljs-class .hljs-title) {
  color: #7ee787;
}

.markdown-body :deep(.hljs-symbol),
.markdown-body :deep(.hljs-bullet),
.markdown-body :deep(.hljs-link) {
  color: #f2cc60;
}

.markdown-body :deep(.hljs-deletion) {
  color: #ffdcd7;
  background: #67060c;
}

.markdown-body :deep(.hljs-addition) {
  color: #aff5b4;
  background: #033a16;
}

.markdown-body :deep(blockquote) {
  margin: 0 0 0.8rem;
  padding-left: 0.85rem;
  color: #888;
  font-style: italic;
}

.markdown-body :deep(hr) {
  height: 1px;
  margin: 1.5rem 0;
  border: 0;
  background: linear-gradient(90deg, transparent 0%, #ececec 16%, #d6d6d6 50%, #ececec 84%, transparent 100%);
}

.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3) {
  margin: 1rem 0 0.5rem;
  color: #111;
  font-weight: 600;
  line-height: 1.4;
}

.markdown-body :deep(h1) {
  font-size: 1.25rem;
}

.markdown-body :deep(h2) {
  font-size: 1.1rem;
}

.markdown-body :deep(h3) {
  font-size: 1rem;
}

.markdown-body :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 0.8rem 0;
  font-size: 0.9em;
}

.markdown-body :deep(th) {
  text-align: left;
  font-weight: 600;
  color: #333;
  padding: 0.5rem 0.75rem;
  border-bottom: 1px solid #e5e5e5;
}

.markdown-body :deep(td) {
  padding: 0.5rem 0.75rem;
  border-bottom: 1px solid #f0f0f0;
  color: #555;
}

.markdown-body :deep(tr:last-child td) {
  border-bottom: none;
}
</style>
