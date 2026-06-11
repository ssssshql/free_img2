<template>
  <div id="app-container">
    <router-view v-slot="{ Component }">
      <keep-alive :include="['PromptTemplates', 'Home']">
        <component :is="Component" />
      </keep-alive>
    </router-view>
  </div>
</template>

<script setup>
</script>

<style scoped>
#app-container {
  min-height: 100vh;
}
</style>
