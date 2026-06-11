<template>
  <div class="min-h-screen bg-white">
    <NavBar />
    <main class="max-w-[900px] mx-auto px-6 py-8">
      <router-view />
    </main>
    <footer class="border-t border-[#e8eaed]">
      <div class="max-w-[900px] mx-auto px-6 py-12 text-center text-xs text-[#80868b]">
        <span>&copy; {{ new Date().getFullYear() }} FreeImg2 &mdash; AI Image Generation Platform</span>
      </div>
    </footer>
  </div>
</template>

<script setup>
import NavBar from './NavBar.vue'
</script>
