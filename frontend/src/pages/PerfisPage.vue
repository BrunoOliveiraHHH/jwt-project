<!--
  PerfisPage — listagem e manutenção de perfis (papéis).

  Exibe a tabela de perfis e um diálogo de criação/edição. As ações de criar,
  editar e remover são visíveis apenas para administradores. Consome o backend
  de CRUD (crudApi).
-->
<template>
  <q-page padding>
    <div class="row items-center q-mb-md">
      <div class="text-h6">Perfis</div>
      <q-space />
      <q-btn
        v-if="auth.isAdmin"
        color="primary"
        icon="add"
        label="Novo"
        unelevated
        @click="abrirNovo"
      />
    </div>

    <q-table :rows="rows" :columns="columns" row-key="id" :loading="loading" flat bordered>
      <template #body-cell-acoes="props">
        <q-td :props="props" v-if="auth.isAdmin">
          <q-btn flat dense round icon="edit" @click="abrirEdicao(props.row)" />
          <q-btn flat dense round icon="delete" color="negative" @click="remover(props.row)" />
        </q-td>
      </template>
    </q-table>

    <q-dialog v-model="dialog">
      <q-card style="width: 380px; max-width: 90vw">
        <q-card-section class="text-h6">
          {{ editando ? 'Editar perfil' : 'Novo perfil' }}
        </q-card-section>
        <q-card-section class="q-gutter-sm">
          <q-input v-model="form.nome" label="Nome" outlined dense />
          <q-input v-model="form.descricao" label="Descrição" outlined dense />
        </q-card-section>
        <q-card-actions align="right">
          <q-btn flat label="Cancelar" v-close-popup />
          <q-btn color="primary" label="Salvar" :loading="saving" @click="salvar" />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup lang="ts">
/**
 * Lógica da página de perfis.
 *
 * Carrega a lista de perfis do backend de CRUD, gerencia o diálogo de
 * criação/edição e executa as operações de salvar e remover.
 */
import { ref, onMounted } from 'vue'
import { useQuasar, type QTableColumn } from 'quasar'
import { crudApi } from 'boot/axios'
import { useAuthStore } from 'stores/auth'
import { apiErrorMessage } from 'src/utils/errors'
import type { Perfil } from 'src/types/models'

/** Modelo do formulário de perfil (criação/edição). */
interface PerfilForm { id: number | null; nome: string; descricao: string }

const $q = useQuasar()
const auth = useAuthStore()

const columns: QTableColumn[] = [
  { name: 'id', label: 'ID', field: 'id', align: 'left' },
  { name: 'nome', label: 'Nome', field: 'nome', align: 'left' },
  { name: 'descricao', label: 'Descrição', field: 'descricao', align: 'left' },
  { name: 'acoes', label: 'Ações', field: 'acoes', align: 'right' }
]

const rows = ref<Perfil[]>([])
const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const editando = ref(false)
const form = ref<PerfilForm>({ id: null, nome: '', descricao: '' })

/** Carrega a lista de perfis do backend. */
async function carregar (): Promise<void> {
  loading.value = true
  try {
    const { data } = await crudApi.get<Perfil[]>('/perfis')
    rows.value = data
  } catch (err) {
    notifyErro(err)
  } finally {
    loading.value = false
  }
}

/** Abre o diálogo em modo de criação, com o formulário zerado. */
function abrirNovo (): void {
  editando.value = false
  form.value = { id: null, nome: '', descricao: '' }
  dialog.value = true
}

/** Abre o diálogo em modo de edição, preenchendo o formulário com o perfil selecionado. */
function abrirEdicao (row: Perfil): void {
  editando.value = true
  form.value = { id: row.id, nome: row.nome, descricao: row.descricao ?? '' }
  dialog.value = true
}

/**
 * Salva o perfil: faz PUT quando em edição ou POST quando é um novo registro.
 * Ao concluir, recarrega a lista.
 */
async function salvar (): Promise<void> {
  saving.value = true
  try {
    const payload = { nome: form.value.nome, descricao: form.value.descricao }
    if (editando.value) {
      await crudApi.put(`/perfis/${form.value.id}`, payload)
    } else {
      await crudApi.post('/perfis', payload)
    }
    dialog.value = false
    $q.notify({ type: 'positive', message: 'Perfil salvo' })
    void carregar()
  } catch (err) {
    notifyErro(err)
  } finally {
    saving.value = false
  }
}

/** Pede confirmação e, ao confirmar, remove o perfil e recarrega a lista. */
function remover (row: Perfil): void {
  $q.dialog({
    title: 'Confirmar',
    message: `Remover o perfil "${row.nome}"?`,
    cancel: true
  }).onOk(() => {
    void (async () => {
      try {
        await crudApi.delete(`/perfis/${row.id}`)
        $q.notify({ type: 'positive', message: 'Perfil removido' })
        void carregar()
      } catch (err) {
        notifyErro(err)
      }
    })()
  })
}

/** Exibe uma notificação de erro com a mensagem extraída do erro recebido. */
function notifyErro (err: unknown): void {
  $q.notify({ type: 'negative', message: apiErrorMessage(err) })
}

// Carrega os dados ao montar a página.
onMounted(() => { void carregar() })
</script>
