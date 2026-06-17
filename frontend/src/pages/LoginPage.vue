<!--
  LoginPage — tela de autenticação.

  Apresenta o formulário de login (login e senha). Por ser uma rota pública que
  não é envolvida pelo MainLayout, declara seu próprio QLayout. Em caso de
  sucesso, grava a sessão no store e redireciona para o destino solicitado.
-->
<template>
  <q-layout view="lHh Lpr lFf">
    <q-page-container>
      <q-page class="flex flex-center bg-grey-2">
        <q-card flat bordered style="width: 360px; max-width: 90vw">
      <q-card-section class="text-center">
        <div class="text-h5 text-primary">JWT Project</div>
        <div class="text-subtitle2 text-grey-7">Acesse sua conta</div>
      </q-card-section>

      <q-card-section>
        <q-form @submit.prevent="onSubmit" class="q-gutter-md">
          <q-input
            v-model="login"
            label="Login"
            outlined
            dense
            autofocus
            :rules="[(v) => !!v || 'Informe o login']"
          />
          <q-input
            v-model="senha"
            label="Senha"
            type="password"
            outlined
            dense
            :rules="[(v) => !!v || 'Informe a senha']"
          />
          <q-btn
            type="submit"
            label="Entrar"
            color="primary"
            class="full-width"
            :loading="loading"
            unelevated
          />
        </q-form>

        <div class="row items-center q-my-md">
          <div class="col"><q-separator /></div>
          <div class="col-auto q-px-sm text-caption text-grey-6">ou</div>
          <div class="col"><q-separator /></div>
        </div>

        <q-btn
          label="Entrar com Keycloak"
          icon="vpn_key"
          color="secondary"
          class="full-width"
          outline
          @click="onKeycloakLogin"
        />
      </q-card-section>

          <q-card-section class="text-center text-caption text-grey-6">
            local: admin / admin &nbsp;•&nbsp; keycloak: kc-admin / kc-admin
          </q-card-section>
        </q-card>
      </q-page>
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
/**
 * Lógica da página de login.
 *
 * Mantém os campos do formulário e o estado de carregamento, e realiza a
 * autenticação contra o backend de auth, persistindo a sessão no store.
 */
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useQuasar } from 'quasar'
import { authApi } from 'boot/axios'
import { useAuthStore } from 'stores/auth'
import { apiErrorMessage } from 'src/utils/errors'
import { keycloakLogin } from 'src/services/keycloak'
import type { TokenResponse } from 'src/types/models'

const router = useRouter()
const route = useRoute()
const $q = useQuasar()
const auth = useAuthStore()

const login = ref('')
const senha = ref('')
const loading = ref(false)

/**
 * Submete as credenciais ao endpoint /auth/login. Em caso de sucesso, grava a
 * sessão e navega para o destino informado em `redirect` (ou "/"); em caso de
 * erro, exibe uma notificação.
 */
async function onSubmit (): Promise<void> {
  loading.value = true
  try {
    const { data } = await authApi.post<TokenResponse>('/auth/login', {
      login: login.value,
      senha: senha.value
    })
    auth.setSession({
      accessToken: data.accessToken,
      refreshToken: data.refreshToken,
      login: data.login,
      roles: data.roles,
      authProvider: 'local'
    })
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    void router.push(redirect)
  } catch (err) {
    $q.notify({ type: 'negative', message: apiErrorMessage(err, 'Falha no login') })
  } finally {
    loading.value = false
  }
}

/**
 * Inicia o login externo via Keycloak (fluxo OIDC Authorization Code + PKCE).
 * Redireciona o navegador para o Keycloak; ao voltar, o boot `keycloak`
 * hidrata a sessão e o guard de rota leva o usuário ao destino.
 */
async function onKeycloakLogin (): Promise<void> {
  try {
    await keycloakLogin()
  } catch (err) {
    $q.notify({ type: 'negative', message: apiErrorMessage(err, 'Falha ao iniciar login Keycloak') })
  }
}
</script>
