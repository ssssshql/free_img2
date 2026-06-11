<template>
  <div class="h-screen bg-white flex flex-col overflow-hidden">
    <NavBar />

    <div class="flex-1 flex flex-col md:flex-row max-w-[1440px] w-full mx-auto px-4 md:px-6 pt-4 md:pt-6 pb-4 md:pb-6 gap-4 md:gap-6 overflow-hidden">

      <!-- Mobile: task drawer overlay -->
      <div v-if="showMobileTasks" class="md:hidden fixed inset-0 z-50">
        <div class="absolute inset-0 bg-black/30" @click="showMobileTasks = false"></div>
        <div class="absolute left-0 top-0 bottom-0 w-[280px] bg-white shadow-xl flex flex-col" @click.stop>
          <div class="px-4 py-3 border-b border-[#e5e5e5] flex items-center justify-between">
            <h3 class="text-sm font-semibold text-black">任务列表</h3>
            <button @click="showMobileTasks = false"
              class="w-7 h-7 rounded-full flex items-center justify-center hover:bg-[#f5f5f5] transition-colors cursor-pointer text-[#666]">
              <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" /></svg>
            </button>
          </div>
          <div class="flex-1 overflow-y-auto p-2 flex flex-col gap-1.5">
            <div v-if="tasks.length === 0" class="flex-1 flex items-center justify-center">
              <p class="text-[#999] text-xs text-center">还没有任务</p>
            </div>
            <div v-for="(task, idx) in tasks" :key="idx"
              @click="currentTask = task; showMobileTasks = false"
              class="group/task flex items-center gap-2.5 px-2.5 py-2 rounded-lg transition-colors cursor-pointer relative"
              :class="currentTask === task ? 'bg-[#f5f5f5]' : 'hover:bg-[#f5f5f5]'">
              <div class="w-11 h-11 rounded-lg overflow-hidden shrink-0 bg-[#f5f5f5] flex items-center justify-center">
                <div v-if="task.status === 1" class="w-4 h-4 border-2 border-black border-t-transparent rounded-full animate-spin"></div>
                <img v-else-if="task.status === 2 && task.imageUrl" :src="task.imageUrl" class="w-full h-full object-cover" />
                <img v-else-if="task.status === 2 && task.imageUrls?.length" :src="task.imageUrls[0]" class="w-full h-full object-cover" />
                <svg v-else-if="task.status === 3" class="w-4 h-4 text-[#dc2626]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m9-.75a9 9 0 11-18 0 9 9 0 0118 0zm-9 3.75h.008v.008H12v-.008z" /></svg>
                <svg v-else class="w-4 h-4 text-[#999]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M2.25 15.75l5.159-5.159a2.25 2.25 0 013.182 0l5.159 5.159m-1.5-1.5l1.409-1.409a2.25 2.25 0 013.182 0l2.909 2.909M3.75 21h16.5" /></svg>
              </div>
              <div class="flex-1 min-w-0">
                <p class="text-xs text-black truncate">{{ task.prompt }}</p>
                <div class="flex items-center gap-1.5 mt-0.5">
                  <span class="text-[10px] text-[#999]">{{ task.createdAt || '' }}</span>
                  <span v-if="task.status === 1" class="text-[10px] text-[#999]">生成中...</span>
                  <span v-else-if="task.status === 3" class="text-[10px] text-[#dc2626]">失败</span>
                </div>
              </div>
              <button @click.stop="handleDeleteTask(task, idx)"
                class="w-6 h-6 rounded flex items-center justify-center text-[#ccc] hover:text-[#dc2626] hover:bg-[#fef2f2] transition-all cursor-pointer shrink-0">
                <svg class="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" /></svg>
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Desktop: Task list -->
      <div class="hidden md:flex w-[300px] shrink-0 flex-col border border-[#e5e5e5] rounded-lg overflow-hidden h-[calc(100vh-96px)] sticky top-20">
        <div class="px-4 py-3 border-b border-[#e5e5e5] bg-[#f5f5f5]">
          <h3 class="text-sm font-semibold text-black">任务列表</h3>
        </div>
        <div class="flex-1 overflow-y-auto p-2 flex flex-col gap-1.5">
          <div v-if="tasks.length === 0" class="flex-1 flex items-center justify-center">
            <p class="text-[#999] text-xs text-center">还没有任务</p>
          </div>
          <div v-for="(task, idx) in tasks" :key="idx"
            @click="currentTask = task"
            class="group/task flex items-center gap-2.5 px-2.5 py-2 rounded-lg transition-colors cursor-pointer relative"
            :class="currentTask === task ? 'bg-[#f5f5f5]' : 'hover:bg-[#f5f5f5]'">
            <!-- Thumbnail -->
            <div class="w-11 h-11 rounded-lg overflow-hidden shrink-0 bg-[#f5f5f5] flex items-center justify-center">
              <div v-if="task.status === 1" class="w-4 h-4 border-2 border-black border-t-transparent rounded-full animate-spin"></div>
              <img v-else-if="task.status === 2 && task.imageUrl" :src="task.imageUrl" class="w-full h-full object-cover" />
              <img v-else-if="task.status === 2 && task.imageUrls?.length" :src="task.imageUrls[0]" class="w-full h-full object-cover" />
              <svg v-else-if="task.status === 3" class="w-4 h-4 text-[#dc2626]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m9-.75a9 9 0 11-18 0 9 9 0 0118 0zm-9 3.75h.008v.008H12v-.008z" /></svg>
              <svg v-else class="w-4 h-4 text-[#999]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M2.25 15.75l5.159-5.159a2.25 2.25 0 013.182 0l5.159 5.159m-1.5-1.5l1.409-1.409a2.25 2.25 0 013.182 0l2.909 2.909M3.75 21h16.5" /></svg>
            </div>
            <!-- Text -->
            <div class="flex-1 min-w-0">
              <p class="text-xs text-black truncate">{{ task.prompt }}</p>
              <div class="flex items-center gap-1.5 mt-0.5">
                <span class="text-[10px] text-[#999]">{{ task.createdAt || '' }}</span>
                <span v-if="task.status === 1" class="text-[10px] text-[#999]">生成中...</span>
                <span v-else-if="task.status === 3" class="text-[10px] text-[#dc2626]">失败</span>
              </div>
            </div>
            <!-- Delete button -->
            <button @click.stop="handleDeleteTask(task, idx)"
              class="absolute right-1.5 top-1/2 -translate-y-1/2 w-6 h-6 rounded flex items-center justify-center text-[#ccc] hover:text-[#dc2626] hover:bg-[#fef2f2] opacity-0 group-hover/task:opacity-100 transition-all cursor-pointer">
              <svg class="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" /></svg>
            </button>
          </div>
        </div>
      </div>

      <!-- Right: Current Task or Templates + Input -->
      <div class="flex-1 min-w-0 flex flex-col h-[calc(100vh-56px)] md:h-[calc(100vh-96px)] md:sticky md:top-20 overflow-hidden">

        <!-- Current task view -->
        <template v-if="currentTask">
          <div class="flex-1 pb-2 md:pb-4 flex flex-col items-center pt-2 md:pt-4 gap-3 overflow-y-auto">
            <!-- Prompt -->
            <div class="w-full max-w-2xl shrink-0 group/prompt relative">
              <p class="text-sm text-[#666] text-center leading-relaxed line-clamp-2 px-8 cursor-pointer hover:text-black transition-colors"
                @click="copyPrompt(currentTask.prompt)">{{ currentTask.prompt }}</p>
              <span class="absolute right-2 top-1/2 -translate-y-1/2 text-[10px] text-[#999] opacity-0 group-hover/prompt:opacity-100 transition-opacity pointer-events-none">复制</span>
            </div>

            <div v-if="currentTask.status === 1" class="flex-1 flex flex-col items-center justify-center gap-4">
              <div class="w-10 h-10 border-2 border-black border-t-transparent rounded-full animate-spin"></div>
              <p class="text-sm text-[#999]">图片生成中...</p>
            </div>
            <!-- Multi-image grid -->
            <div v-else-if="currentTask.status === 2 && currentTask.imageUrls?.length > 1"
              class="flex-1 w-full overflow-y-auto px-4 pt-2">
              <div class="grid gap-3" :class="gridCols(currentTask.imageUrls.length)">
                <div v-for="(url, i) in currentTask.imageUrls" :key="i"
                  class="cursor-pointer group/img rounded-lg overflow-hidden border border-[#e5e5e5] hover:border-black transition-colors"
                  @click="lightboxIndex = i">
                  <img :src="url" class="w-full object-contain group-hover/img:opacity-90 transition-opacity" />
                </div>
              </div>
            </div>
            <!-- Single image -->
            <div v-else-if="currentTask.status === 2 && (currentTask.imageUrl || currentTask.imageUrls?.length === 1)"
              class="flex-1 flex items-center justify-center w-full min-h-0 px-4 cursor-pointer"
              @click="showLightbox = true">
              <img :src="currentTask.imageUrl || currentTask.imageUrls[0]"
                class="max-w-full max-h-full object-contain rounded-lg hover:opacity-90 transition-opacity" />
            </div>
            <div v-else-if="currentTask.status === 3" class="flex-1 flex flex-col items-center justify-center gap-3">
              <div class="w-10 h-10 rounded-full bg-[#fef2f2] flex items-center justify-center">
                <svg class="w-5 h-5 text-[#dc2626]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" /></svg>
              </div>
              <p class="text-sm text-[#dc2626]">{{ currentTask.errorMessage || '生成失败' }}</p>
            </div>
          </div>
        </template>

        <!-- New task: Template inspiration -->
        <template v-else>
          <div class="flex-1 pb-2 md:pb-4 flex flex-col items-center justify-center overflow-y-auto">
            <p class="text-[#666] text-sm mb-1">想画点什么？试试这些灵感</p>
            <p class="text-[#999] text-xs mb-6">点击模板即可填入提示词</p>
            <div v-if="quickTemplates.length" class="grid grid-cols-2 gap-3 w-full max-w-md">
              <button v-for="tpl in quickTemplates" :key="tpl.id"
                @click="form.prompt = tpl.content"
                class="rounded-lg overflow-hidden bg-white border border-[#e5e5e5] hover:border-black transition-all cursor-pointer text-left group">
                <div v-if="tpl.imageUrl" class="h-[110px] overflow-hidden">
                  <img :src="tpl.imageUrl" class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300" />
                </div>
                <div class="p-3">
                  <span v-if="tpl.category"
                    class="inline-block px-2 py-0.5 rounded-full bg-[#f5f5f5] text-[10px] font-medium text-[#333] mb-1">
                    {{ tpl.category }}
                  </span>
                  <p class="text-xs font-medium text-black line-clamp-1 group-hover:text-[#333] transition-colors">{{ tpl.title }}</p>
                </div>
              </button>
            </div>
          </div>
        </template>

        <!-- Input area (bottom, fixed) -->
        <div class="shrink-0 pt-3">
          <div v-if="currentTask" class="flex justify-center mb-3">
            <button @click="currentTask = null; loadTemplates()"
              class="px-4 py-1.5 rounded-full text-xs font-medium text-[#666] hover:text-black bg-[#f5f5f5] hover:bg-[#e5e5e5] transition-all cursor-pointer">
              + 新任务
            </button>
          </div>

          <!-- Image upload preview -->
          <div v-if="form.image || refImageUrl"
            class="flex items-center gap-3 mb-3 px-3 py-2 bg-[#f5f5f5] rounded-lg border border-[#e5e5e5]">
            <img :src="imagePreview" class="w-10 h-10 object-cover rounded-lg" />
            <div class="flex-1 min-w-0">
              <p class="text-xs text-black truncate">{{ refImageUrl ? '参考图' : form.image.name }}</p>
              <p class="text-[10px] text-[#999]">{{ refImageUrl ? '参考图模式' : '图生图模式' }}</p>
            </div>
            <button @click="removeImage" class="text-[#999] hover:text-[#dc2626] transition-colors cursor-pointer">
              <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" /></svg>
            </button>
          </div>

          <!-- Input box -->
          <div class="bg-white rounded-2xl border border-[#e5e5e5] shadow-[0_2px_12px_rgba(0,0,0,0.06)] focus-within:border-black focus-within:shadow-[0_2px_20px_rgba(0,0,0,0.1)] transition-all">
            <!-- Textarea -->
            <textarea v-model="form.prompt" :rows="isMobile ? 2 : 3"
              class="w-full bg-transparent text-sm text-black leading-relaxed resize-none focus:outline-none placeholder:text-[#aaa] max-h-48 px-4 md:px-5 pt-3.5 pb-1 scrollbar-hide rounded-t-2xl"
              :placeholder="form.image ? '描述编辑效果...' : '输入描述，生成图片...'"
              @input="autoResize" @paste="handlePaste" @keydown.enter.meta="handleSubmit" @keydown.enter.ctrl="handleSubmit"
              ref="textareaRef"></textarea>

            <!-- Bottom bar -->
            <div class="flex items-center justify-between px-2 md:px-3 pb-2.5 pt-1">
              <div class="flex items-center gap-1">
                <!-- Upload button -->
                <button @click="$refs.fileInput.click()"
                  class="w-8 h-8 rounded-lg flex items-center justify-center text-[#999] hover:text-black hover:bg-[#f5f5f5] transition-all cursor-pointer"
                  title="上传图片">
                  <svg class="w-[18px] h-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.8"><path stroke-linecap="round" stroke-linejoin="round" d="M12 4.5v15m7.5-7.5h-15" /></svg>
                </button>
                <input ref="fileInput" type="file" accept="image/*" class="hidden" @change="handleFileSelect" />

                <!-- Task list button (mobile only) -->
                <button v-if="tasks.length" @click="showMobileTasks = true"
                  class="md:hidden w-8 h-8 rounded-lg flex items-center justify-center text-[#999] hover:text-black hover:bg-[#f5f5f5] transition-all cursor-pointer">
                  <svg class="w-[18px] h-[18px]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.8"><path stroke-linecap="round" stroke-linejoin="round" d="M3.75 6.75h16.5M3.75 12h16.5m-16.5 5.25H12" /></svg>
                </button>

                <!-- n dropdown -->
                <div class="relative" ref="nDropdownRef">
                  <button @click="nOpen = !nOpen; sizeOpen = false"
                    class="h-8 text-[11px] px-2.5 rounded-lg text-[#666] hover:text-black hover:bg-[#f5f5f5] transition-colors cursor-pointer flex items-center gap-1">
                    {{ form.n }}张
                    <svg class="w-3 h-3 text-[#999]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M19.5 8.25l-7.5 7.5-7.5-7.5" /></svg>
                  </button>
                  <div v-if="nOpen"
                    class="absolute bottom-full mb-1 left-0 bg-white border border-[#e5e5e5] rounded-lg shadow-lg py-1 z-50 min-w-[60px]">
                    <button v-for="i in maxN" :key="i"
                      @click="form.n = i; nOpen = false"
                      class="block w-full text-left px-3 py-1 text-[11px] hover:bg-[#f5f5f5] transition-colors cursor-pointer whitespace-nowrap"
                      :class="form.n === i ? 'text-black font-medium' : 'text-[#666]'">
                      {{ i }}张
                    </button>
                  </div>
                </div>
                <!-- size dropdown -->
                <div class="relative" ref="sizeDropdownRef">
                  <button @click="sizeOpen = !sizeOpen; nOpen = false"
                    class="h-8 text-[11px] px-2.5 rounded-lg text-[#666] hover:text-black hover:bg-[#f5f5f5] transition-colors cursor-pointer flex items-center gap-1">
                    {{ sizeLabel }}
                    <svg class="w-3 h-3 text-[#999]" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M19.5 8.25l-7.5 7.5-7.5-7.5" /></svg>
                  </button>
                  <div v-if="sizeOpen"
                    class="absolute bottom-full mb-1 left-0 bg-white border border-[#e5e5e5] rounded-lg shadow-lg py-1 z-50 min-w-[120px]">
                    <button v-for="opt in sizeOptions" :key="opt.value"
                      @click="form.size = opt.value; sizeOpen = false"
                      class="block w-full text-left px-3 py-1.5 text-[11px] hover:bg-[#f5f5f5] transition-colors cursor-pointer whitespace-nowrap"
                      :class="form.size === opt.value ? 'text-black font-medium' : 'text-[#666]'">
                      <span>{{ opt.label }}</span>
                      <span v-if="opt.desc" class="text-[#999] ml-1">{{ opt.desc }}</span>
                    </button>
                  </div>
                </div>
              </div>

              <!-- Send button -->
              <button @click="handleSubmit" :disabled="generating || !form.prompt.trim()"
                class="w-8 h-8 rounded-full flex items-center justify-center shrink-0 transition-all cursor-pointer"
                :class="form.prompt.trim() ? 'bg-black text-white hover:bg-[#1a1a1a]' : 'bg-[#f0f0f0] text-[#bbb] cursor-not-allowed'">
                <svg v-if="generating" class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/></svg>
                <svg v-else class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24"><path d="M3.478 2.405a.75.75 0 00-.926.94l2.432 7.905H13.5a.75.75 0 010 1.5H4.984l-2.432 7.905a.75.75 0 00.926.94 60.519 60.519 0 0018.445-8.986.75.75 0 000-1.218A60.517 60.517 0 003.478 2.405z" /></svg>
              </button>
            </div>
          </div>

          <p v-if="dailyRemaining !== null" class="mt-2 text-center">
            <span class="text-[11px] text-[#999]">今日剩余 {{ dailyRemaining }}/20</span>
          </p>
        </div>
      </div>

    </div>

    <!-- Lightbox: single image -->
    <div v-if="showLightbox && (currentTask?.imageUrl || currentTask?.imageUrls?.length === 1)"
      class="fixed inset-0 z-[9999] flex items-center justify-center bg-black/80 backdrop-blur-sm"
      @click.self="showLightbox = false">
      <div class="relative max-w-[90vw] max-h-[90vh]">
        <img :src="currentTask.imageUrl || currentTask.imageUrls[0]" class="max-w-full max-h-[90vh] object-contain rounded-lg" />
        <div class="absolute bottom-4 left-1/2 -translate-x-1/2 flex items-center gap-3 whitespace-nowrap">
          <button @click="handleDownload(currentTask.imageUrl || currentTask.imageUrls[0])"
            class="px-5 py-2 rounded-full bg-white text-black text-sm font-medium hover:bg-[#f5f5f5] transition-colors cursor-pointer flex items-center gap-2 shrink-0">
            <svg class="w-4 h-4 shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5M16.5 12L12 16.5m0 0L7.5 12m4.5 4.5V3" /></svg>
            下载
          </button>
          <button @click="showLightbox = false"
            class="px-5 py-2 rounded-full bg-white/20 text-white text-sm font-medium hover:bg-white/30 transition-colors cursor-pointer shrink-0">
            关闭
          </button>
        </div>
      </div>
    </div>

    <!-- Lightbox: multi-image carousel -->
    <div v-if="lightboxIndex !== null && currentTask?.imageUrls?.length > 1"
      class="fixed inset-0 z-[9999] flex items-center justify-center bg-black/80 backdrop-blur-sm"
      @click.self="lightboxIndex = null">
      <div class="relative max-w-[90vw] max-h-[90vh]">
        <img :src="currentTask.imageUrls[lightboxIndex]" class="max-w-full max-h-[90vh] object-contain rounded-lg" />
        <div class="absolute bottom-4 left-1/2 -translate-x-1/2 flex items-center gap-3 whitespace-nowrap">
          <button v-if="lightboxIndex > 0" @click.stop="lightboxIndex--"
            class="px-4 py-2 rounded-full bg-white/20 text-white text-sm font-medium hover:bg-white/30 transition-colors cursor-pointer shrink-0">
            &larr;
          </button>
          <span class="px-3 py-2 text-white text-sm shrink-0">{{ lightboxIndex + 1 }} / {{ currentTask.imageUrls.length }}</span>
          <button v-if="lightboxIndex < currentTask.imageUrls.length - 1" @click.stop="lightboxIndex++"
            class="px-4 py-2 rounded-full bg-white/20 text-white text-sm font-medium hover:bg-white/30 transition-colors cursor-pointer shrink-0">
            &rarr;
          </button>
          <button @click="handleDownload(currentTask.imageUrls[lightboxIndex])"
            class="px-5 py-2 rounded-full bg-white text-black text-sm font-medium hover:bg-[#f5f5f5] transition-colors cursor-pointer flex items-center gap-2 shrink-0">
            <svg class="w-4 h-4 shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5M16.5 12L12 16.5m0 0L7.5 12m4.5 4.5V3" /></svg>
            下载
          </button>
          <button @click="lightboxIndex = null"
            class="px-5 py-2 rounded-full bg-white/20 text-white text-sm font-medium hover:bg-white/30 transition-colors cursor-pointer shrink-0">
            关闭
          </button>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
defineOptions({ name: 'Generate' })
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { generate, editImage, getTask, getMyTasks, deleteTask } from '@/api/image'
import { getPublicPromptTemplates } from '@/api/ranking'
import { getConfig } from '@/api/config'
import { downloadImage } from '@/utils/download'
import { showToast } from '@/utils/request'
import NavBar from '@/components/NavBar.vue'

const route = useRoute()
const generating = ref(false)
const tasks = ref([])
const dailyRemaining = ref(null)
let pollTimers = {}

const maxN = ref(3)
const form = ref({ prompt: '', image: null, n: 1, size: 'auto' })
const refImageUrl = ref(null)
const nOpen = ref(false)
const sizeOpen = ref(false)
const nDropdownRef = ref(null)
const sizeDropdownRef = ref(null)

const sizeOptions = [
  { value: 'auto', label: '未指定', desc: '' },
  { value: '1024x1024', label: '1:1', desc: '正方形' },
  { value: '1792x1024', label: '16:9', desc: '横版' },
  { value: '1536x1024', label: '4:3', desc: '横版' },
  { value: '1024x1536', label: '3:4', desc: '竖版' },
  { value: '1024x1792', label: '9:16', desc: '竖版' }
]

const sizeLabel = computed(() => {
  const opt = sizeOptions.find(o => o.value === form.value.size)
  return opt ? (opt.desc ? `${opt.label} ${opt.desc}` : opt.label) : '未指定'
})
const currentTask = ref(null)
const quickTemplates = ref([])
const tplLoading = ref(false)
const textareaRef = ref(null)
const showLightbox = ref(false)
const lightboxIndex = ref(null)
const imagePreview = computed(() => {
  if (refImageUrl.value) return refImageUrl.value
  return form.value.image ? URL.createObjectURL(form.value.image) : ''
})
const showMobileTasks = ref(false)
const isMobile = ref(window.innerWidth < 768)
function onResize() { isMobile.value = window.innerWidth < 768 }

function gridCols(count) {
  if (count <= 2) return 'grid-cols-2'
  return 'grid-cols-3'
}

async function loadTemplates() {
  tplLoading.value = true
  try {
    const randomPage = Math.floor(Math.random() * 120) + 1
    const res = await getPublicPromptTemplates({ page: randomPage, size: 4 })
    quickTemplates.value = res.data?.records || []
  } catch (e) {} finally {
    tplLoading.value = false
  }
}

async function loadConfig() {
  try {
    const res = await getConfig()
    maxN.value = res.data?.maxN || 3
  } catch {}
}

function handleDocClick(e) {
  if (nDropdownRef.value && !nDropdownRef.value.contains(e.target)) nOpen.value = false
  if (sizeDropdownRef.value && !sizeDropdownRef.value.contains(e.target)) sizeOpen.value = false
}

onMounted(async () => {
  document.addEventListener('click', handleDocClick)
  window.addEventListener('resize', onResize)

  // 优先从 sessionStorage 读取（支持长文本）
  const pendingPrompt = sessionStorage.getItem('pending_prompt')
  if (pendingPrompt) {
    form.value.prompt = pendingPrompt
    sessionStorage.removeItem('pending_prompt')
  } else if (route.query.prompt) {
    form.value.prompt = route.query.prompt
  }

  // 读取参考图 URL
  const storedRefUrl = sessionStorage.getItem('reference_image_url')
  if (storedRefUrl) {
    sessionStorage.removeItem('reference_image_url')
    refImageUrl.value = storedRefUrl
  }

  loadTemplates()
  loadConfig()

  try {
    const res = await getMyTasks({ page: 1, size: 20 })
    const records = res.data?.records || []
    tasks.value = records.map(t => ({
      taskId: t.taskId,
      prompt: t.prompt,
      sourceImage: null,
      status: t.status,
      imageUrl: t.imageUrl || null,
      imageUrls: t.imageUrls || null,
      errorMessage: t.errorMessage || null,
      createdAt: t.createdAt || ''
    }))
  } catch {}

  const pendingTasks = JSON.parse(localStorage.getItem('pendingTasks') || '[]')
  pendingTasks.forEach(({ taskId, prompt, sourceImage }) => {
    if (!tasks.value.find(t => t.taskId === taskId)) {
      const task = { taskId, prompt, sourceImage: sourceImage ? 'restored' : null, status: 1, imageUrl: null, imageUrls: null, errorMessage: null, createdAt: '' }
      tasks.value.unshift(task)
      pollTask(taskId)
    }
  })
})

function handleFileSelect(e) { form.value.image = e.target.files[0] || null }

function handlePaste(e) {
  const items = e.clipboardData?.items
  if (!items) return
  for (const item of items) {
    if (item.type.startsWith('image/')) {
      e.preventDefault()
      form.value.image = item.getAsFile()
      return
    }
  }
}
function removeImage() { form.value.image = null; refImageUrl.value = null }
function autoResize() {
  const el = textareaRef.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 128) + 'px'
}

async function handleSubmit() {
  if (!form.value.prompt.trim()) return
  generating.value = true
  try {
    if (refImageUrl.value) {
      const fd = new FormData()
      fd.append('prompt', form.value.prompt)
      fd.append('model', 'gpt-image-2')
      fd.append('imageUrl', refImageUrl.value)
      fd.append('n', String(form.value.n))
      fd.append('size', form.value.size)
      const res = await editImage(fd)
      addTask(res.data.taskId, form.value.prompt, 'url')
    } else if (form.value.image) {
      const fd = new FormData()
      fd.append('prompt', form.value.prompt)
      fd.append('model', 'gpt-image-2')
      fd.append('image', form.value.image)
      fd.append('n', String(form.value.n))
      fd.append('size', form.value.size)
      const res = await editImage(fd)
      addTask(res.data.taskId, form.value.prompt, form.value.image)
    } else {
      const res = await generate({
        prompt: form.value.prompt,
        model: 'gpt-image-2',
        n: form.value.n,
        size: form.value.size
      })
      addTask(res.data.taskId, form.value.prompt, null)
    }
    form.value.prompt = ''
    refImageUrl.value = null
    form.value.image = null
  } catch (e) {} finally { generating.value = false }
}

function addTask(taskId, prompt, sourceImage) {
  const now = new Date()
  const createdAt = `${now.getFullYear()}-${String(now.getMonth()+1).padStart(2,'0')}-${String(now.getDate()).padStart(2,'0')} ${String(now.getHours()).padStart(2,'0')}:${String(now.getMinutes()).padStart(2,'0')}`
  const task = { taskId, prompt, sourceImage, status: 1, imageUrl: null, imageUrls: null, errorMessage: null, createdAt }
  tasks.value.unshift(task)
  currentTask.value = task

  const pendingTasks = JSON.parse(localStorage.getItem('pendingTasks') || '[]')
  pendingTasks.unshift({ taskId, prompt, sourceImage: !!sourceImage })
  localStorage.setItem('pendingTasks', JSON.stringify(pendingTasks))

  pollTask(taskId)
}

function pollTask(taskId) {
  pollTimers[taskId] = setInterval(async () => {
    try {
      const res = await getTask(taskId)
      const t = tasks.value.find(t => t.taskId === taskId)
      if (t) {
        t.status = res.data.status
        t.imageUrl = res.data.imageUrl
        t.imageUrls = res.data.imageUrls || null
        t.errorMessage = res.data.errorMessage
      }
      if (res.data.status === 2 || res.data.status === 3) {
        clearInterval(pollTimers[taskId]); delete pollTimers[taskId]
        const pendingTasks = JSON.parse(localStorage.getItem('pendingTasks') || '[]')
        localStorage.setItem('pendingTasks', JSON.stringify(pendingTasks.filter(t => t.taskId !== taskId)))
      }
    } catch {
      clearInterval(pollTimers[taskId]); delete pollTimers[taskId]
      const pendingTasks = JSON.parse(localStorage.getItem('pendingTasks') || '[]')
      localStorage.setItem('pendingTasks', JSON.stringify(pendingTasks.filter(t => t.taskId !== taskId)))
    }
  }, 2000)
}

function handleDownload(url) {
  if (url) downloadImage(url, 'freeimg2_' + Date.now() + '.png')
}

function copyPrompt(text) {
  navigator.clipboard.writeText(text).then(() => {
    showToast('已复制提示词', 'success')
  })
}

async function handleDeleteTask(task, idx) {
  try {
    await deleteTask(task.taskId)
    tasks.value.splice(idx, 1)
    if (currentTask.value === task) currentTask.value = null
    showToast('已删除', 'success')
  } catch {}
}

onUnmounted(() => {
  Object.values(pollTimers).forEach(t => clearInterval(t))
  document.removeEventListener('click', handleDocClick)
  window.removeEventListener('resize', onResize)
})
</script>
