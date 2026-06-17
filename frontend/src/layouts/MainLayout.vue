<!--
  MainLayout — layout principal da área autenticada.

  Envolve as páginas de cadastro (usuários, perfis e importação) com um header
  (que exibe o login e o botão de logout) e um drawer de navegação. O item de
  Importação CSV só aparece para administradores. É o componente associado à
  rota raiz "/".
-->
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
/**
 * Lógica do layout principal autenticado.
 *
 * Controla a abertura do drawer de navegação, expõe o store de autenticação
 * (para exibir o login e checar o papel de admin) e trata o logout.
 */
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from 'boot/axios'
import { useAuthStore } from 'stores/auth'
import { keycloakLogout } from 'src/services/keycloak'

const drawer = ref(false)
const auth = useAuthStore()
const router = useRouter()

/**
 * Efetua o logout conforme o provedor da sessão:
 * - Keycloak: limpa a sessão local e encerra a sessão no Keycloak (redireciona).
 * - Local: revoga o refreshToken no auth-service, limpa a sessão e vai ao login.
 */
async function onLogout (): Promise<void> {
  if (auth.authProvider === 'keycloak') {
    auth.clear()
    await keycloakLogout()
    return
  }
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
