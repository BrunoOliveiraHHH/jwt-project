<template>
  <q-layout view="hHh lpR fFf">
    <q-header elevated>
      <q-toolbar>
        <q-btn flat dense round icon="menu" @click="drawer = !drawer" />
        <q-toolbar-title>JWT Project</q-toolbar-title>
        <div class="q-mr-sm">{{ auth.login }}</div>
        <q-btn flat dense round icon="logout" @click="onLogout" />
      </q-toolbar>
    </q-header>

    <q-drawer v-model="drawer" show-if-above bordered>
      <q-list>
        <q-item-label header>Cadastros</q-item-label>
        <q-item clickable v-ripple to="/usuarios">
          <q-item-section avatar><q-icon name="people" /></q-item-section>
          <q-item-section>Usuários</q-item-section>
        </q-item>
        <q-item clickable v-ripple to="/perfis">
          <q-item-section avatar><q-icon name="badge" /></q-item-section>
          <q-item-section>Perfis</q-item-section>
        </q-item>
        <q-item v-if="auth.isAdmin" clickable v-ripple to="/importacao">
          <q-item-section avatar><q-icon name="upload_file" /></q-item-section>
          <q-item-section>Importação CSV</q-item-section>
        </q-item>
      </q-list>
    </q-drawer>

    <q-page-container>
      <router-view />
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from 'boot/axios'
import { useAuthStore } from 'stores/auth'

const drawer = ref(false)
const auth = useAuthStore()
const router = useRouter()

async function onLogout (): Promise<void> {
  try {
    if (auth.refreshToken) {
      await authApi.post('/auth/logout', { refreshToken: auth.refreshToken })
    }
  } catch {
    // ignora erro de logout
  } finally {
    auth.clear()
    void router.push('/login')
  }
}
</script>
