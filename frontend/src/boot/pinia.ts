/**
 * Boot file do Quasar responsável por instalar o Pinia na aplicação.
 *
 * Cria a instância do store global do Pinia e a registra no app Vue,
 * habilitando o uso de stores (como o de autenticação) em toda a aplicação.
 */
import { defineBoot } from '#q-app/wrappers'
import { createPinia } from 'pinia'

/** Registra o Pinia na instância da aplicação Vue durante o boot. */
export default defineBoot(({ app }) => {
  app.use(createPinia())
})
