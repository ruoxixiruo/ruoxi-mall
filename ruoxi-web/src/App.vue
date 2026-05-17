<script setup lang="ts">
import { onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import AppHeader from '@/components/AppHeader.vue'

const user = useUserStore()
onMounted(() => { if (user.isLoggedIn) user.fetchProfile() })
</script>

<template>
  <AppHeader />
  <main class="container page">
    <router-view />
  </main>
</template>
