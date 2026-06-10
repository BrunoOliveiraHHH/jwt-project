<!--
  ImportPage — importação de usuários a partir de arquivo CSV.

  Permite selecionar um arquivo .csv (colunas: login, nome, email) e enviá-lo ao
  backend de integração, exibindo o resultado consolidado (total, inseridos,
  ignorados e erros por linha). Rota restrita a administradores.
-->
<template>
  <q-page padding>
    <div class="text-h6 q-mb-md">Importação de usuários (CSV)</div>

    <q-card flat bordered style="max-width: 560px">
      <q-card-section>
        <div class="text-caption text-grey-7 q-mb-sm">
          O arquivo deve conter as colunas: <b>login, nome, email</b>.
        </div>
        <q-file
          v-model="file"
          label="Selecione o arquivo .csv"
          accept=".csv"
          outlined
          dense
          clearable
        >
          <template #prepend><q-icon name="attach_file" /></template>
        </q-file>
      </q-card-section>
      <q-card-actions>
        <q-btn
          color="primary"
          label="Importar"
          icon="upload"
          :disable="!file"
          :loading="loading"
          unelevated
          @click="importar"
        />
      </q-card-actions>
    </q-card>

    <q-card v-if="resultado" flat bordered class="q-mt-md" style="max-width: 560px">
      <q-card-section>
        <div class="text-subtitle1 q-mb-sm">Resultado</div>
        <div class="row q-col-gutter-sm">
          <q-chip color="primary" text-color="white">Total: {{ resultado.total }}</q-chip>
          <q-chip color="positive" text-color="white">Inseridos: {{ resultado.inseridos }}</q-chip>
          <q-chip color="grey" text-color="white">Ignorados: {{ resultado.ignorados }}</q-chip>
          <q-chip color="negative" text-color="white">Erros: {{ resultado.erros.length }}</q-chip>
        </div>
        <q-list v-if="resultado.erros.length" dense class="q-mt-sm">
          <q-item v-for="(e, i) in resultado.erros" :key="i">
            <q-item-section>Linha {{ e.linha }}: {{ e.motivo }}</q-item-section>
          </q-item>
        </q-list>
      </q-card-section>
    </q-card>
  </q-page>
</template>

<script setup lang="ts">
/**
 * Lógica da página de importação de CSV.
 *
 * Mantém o arquivo selecionado, o estado de carregamento e o resultado da
 * importação, e envia o arquivo ao backend de integração.
 */
import { ref } from 'vue'
import { useQuasar } from 'quasar'
import { integrationApi } from 'boot/axios'
import { apiErrorMessage } from 'src/utils/errors'
import type { ImportResult } from 'src/types/models'

const $q = useQuasar()
const file = ref<File | null>(null)
const loading = ref(false)
const resultado = ref<ImportResult | null>(null)

/**
 * Envia o arquivo CSV selecionado como multipart/form-data ao endpoint de
 * importação. Armazena o resultado para exibição e notifica sucesso ou erro.
 */
async function importar (): Promise<void> {
  if (!file.value) return
  loading.value = true
  resultado.value = null
  try {
    const formData = new FormData()
    formData.append('file', file.value)
    const { data } = await integrationApi.post<ImportResult>(
      '/integration/import/usuarios',
      formData,
      { headers: { 'Content-Type': 'multipart/form-data' } }
    )
    resultado.value = data
    $q.notify({ type: 'positive', message: 'Importação concluída' })
  } catch (err) {
    $q.notify({ type: 'negative', message: apiErrorMessage(err, 'Falha na importação') })
  } finally {
    loading.value = false
  }
}
</script>
