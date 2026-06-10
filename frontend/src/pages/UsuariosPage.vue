<!--
  UsuariosPage — listagem e manutenção de usuários.

  Exibe a tabela de usuários e um diálogo de criação/edição. As ações de criar,
  editar e remover são visíveis apenas para administradores. Consome o backend
  de CRUD (crudApi) para listar usuários/perfis e persistir alterações.
-->
<template>
  <q-page padding>
    <div class="row items-center q-mb-md">
      <div class="text-h6">Usuários</div>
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

    <q-table
      :rows="rows"
      :columns="columns"
      row-key="id"
      :loading="loading"
      flat
      bordered
    >
      <template #body-cell-ativo="props">
        <q-td :props="props">
          <q-chip :color="props.value ? 'positive' : 'grey'" text-color="white" dense>
            {{ props.value ? 'Ativo' : 'Inativo' }}
          </q-chip>
        </q-td>
      </template>
      <template #body-cell-perfis="props">
        <q-td :props="props">
          <q-chip v-for="p in props.row.perfis" :key="p.id" dense color="secondary" text-color="white">
            {{ p.nome }}
          </q-chip>
        </q-td>
      </template>
      <template #body-cell-acoes="props">
        <q-td :props="props" v-if="auth.isAdmin">
          <q-btn flat dense round icon="edit" @click="abrirEdicao(props.row)" />
          <q-btn flat dense round icon="delete" color="negative" @click="remover(props.row)" />
        </q-td>
      </template>
    </q-table>

    <q-dialog v-model="dialog">
      <q-card style="width: 420px; max-width: 90vw">
        <q-card-section class="text-h6">
          {{ editando ? 'Editar usuário' : 'Novo usuário' }}
        </q-card-section>
        <q-card-section class="q-gutter-sm">
          <q-input v-model="form.login" label="Login" outlined dense :disable="editando" />
          <q-input v-model="form.nome" label="Nome" outlined dense />
          <q-input v-model="form.email" label="E-mail" outlined dense />
          <q-input
            v-model="form.senha"
            :label="editando ? 'Senha (deixe em branco para manter)' : 'Senha'"
            type="password"
            outlined
            dense
          />
          <q-select
            v-model="form.perfilIds"
            :options="perfilOptions"
            label="Perfis"
            outlined
            dense
            multiple
            emit-value
            map-options
          />
          <q-toggle v-model="form.ativo" label="Ativo" />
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
 * Lógica da página de usuários.
 *
 * Carrega usuários e perfis do backend de CRUD, gerencia o diálogo de
 * criação/edição e executa as operações de salvar e remover, notificando o
 * usuário sobre sucesso ou erro.
 */
import { ref, onMounted } from 'vue'
import { useQuasar, type QTableColumn } from 'quasar'
import { crudApi } from 'boot/axios'
import { useAuthStore } from 'stores/auth'
import { apiErrorMessage } from 'src/utils/errors'
import type { Usuario, Perfil } from 'src/types/models'

/** Opção de perfil exibida no select de múltipla escolha. */
interface PerfilOption { label: string; value: number }
/** Modelo do formulário de usuário (criação/edição). */
interface UsuarioForm {
  id: number | null
  login: string
  nome: string
  email: string
  senha: string
  ativo: boolean
  perfilIds: number[]
}

const $q = useQuasar()
const auth = useAuthStore()

const columns: QTableColumn[] = [
  { name: 'id', label: 'ID', field: 'id', align: 'left' },
  { name: 'login', label: 'Login', field: 'login', align: 'left' },
  { name: 'nome', label: 'Nome', field: 'nome', align: 'left' },
  { name: 'email', label: 'E-mail', field: 'email', align: 'left' },
  { name: 'ativo', label: 'Status', field: 'ativo', align: 'center' },
  { name: 'perfis', label: 'Perfis', field: 'perfis', align: 'left' },
  { name: 'acoes', label: 'Ações', field: 'acoes', align: 'right' }
]

const rows = ref<Usuario[]>([])
const perfilOptions = ref<PerfilOption[]>([])
const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const editando = ref(false)
const form = ref<UsuarioForm>(novoForm())

/** Cria um formulário vazio com os valores padrão para um novo usuário. */
function novoForm (): UsuarioForm {
  return { id: null, login: '', nome: '', email: '', senha: '', ativo: true, perfilIds: [] }
}

/** Carrega a lista de usuários e as opções de perfis em paralelo. */
async function carregar (): Promise<void> {
  loading.value = true
  try {
    const [usuarios, perfis] = await Promise.all([
      crudApi.get<Usuario[]>('/usuarios'),
      crudApi.get<Perfil[]>('/perfis')
    ])
    rows.value = usuarios.data
    perfilOptions.value = perfis.data.map((p) => ({ label: p.nome, value: p.id }))
  } catch (err) {
    notifyErro(err)
  } finally {
    loading.value = false
  }
}

/** Abre o diálogo em modo de criação, com o formulário zerado. */
function abrirNovo (): void {
  editando.value = false
  form.value = novoForm()
  dialog.value = true
}

/** Abre o diálogo em modo de edição, preenchendo o formulário com a linha selecionada. */
function abrirEdicao (row: Usuario): void {
  editando.value = true
  form.value = {
    id: row.id,
    login: row.login,
    nome: row.nome,
    email: row.email ?? '',
    senha: '',
    ativo: row.ativo,
    perfilIds: row.perfis.map((p) => p.id)
  }
  dialog.value = true
}

/**
 * Salva o usuário: faz PUT quando em edição (a senha em branco é mantida) ou
 * POST quando é um novo registro. Ao concluir, recarrega a lista.
 */
async function salvar (): Promise<void> {
  saving.value = true
  try {
    if (editando.value) {
      await crudApi.put(`/usuarios/${form.value.id}`, {
        nome: form.value.nome,
        email: form.value.email,
        ativo: form.value.ativo,
        senha: form.value.senha || null,
        perfilIds: form.value.perfilIds
      })
    } else {
      await crudApi.post('/usuarios', {
        login: form.value.login,
        senha: form.value.senha,
        nome: form.value.nome,
        email: form.value.email,
        ativo: form.value.ativo,
        perfilIds: form.value.perfilIds
      })
    }
    dialog.value = false
    $q.notify({ type: 'positive', message: 'Usuário salvo' })
    void carregar()
  } catch (err) {
    notifyErro(err)
  } finally {
    saving.value = false
  }
}

/** Pede confirmação e, ao confirmar, remove o usuário e recarrega a lista. */
function remover (row: Usuario): void {
  $q.dialog({
    title: 'Confirmar',
    message: `Remover o usuário "${row.login}"?`,
    cancel: true
  }).onOk(() => {
    void (async () => {
      try {
        await crudApi.delete(`/usuarios/${row.id}`)
        $q.notify({ type: 'positive', message: 'Usuário removido' })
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
