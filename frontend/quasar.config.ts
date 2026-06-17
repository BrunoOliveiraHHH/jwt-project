import { defineConfig } from '#q-app/wrappers'

export default defineConfig((/* ctx */) => {
  return {
    boot: ['pinia', 'keycloak', 'axios'],

    css: ['app.scss'],

    extras: ['roboto-font', 'material-icons'],

    build: {
      target: {
        browser: ['es2022', 'firefox115', 'chrome115', 'safari14'],
        node: 'node20'
      },
      typescript: {
        strict: true,
        vueShim: true
      },
      vueRouterMode: 'hash',
      // URLs dos backends expostas ao app via process.env
      env: {
        AUTH_URL: process.env.AUTH_URL || 'http://localhost:8081',
        CRUD_URL: process.env.CRUD_URL || 'http://localhost:8082',
        INTEGRATION_URL: process.env.INTEGRATION_URL || 'http://localhost:8083',
        // Login externo via Keycloak (login local continua funcionando em paralelo)
        KEYCLOAK_URL: process.env.KEYCLOAK_URL || 'http://localhost:8180',
        KEYCLOAK_REALM: process.env.KEYCLOAK_REALM || 'jwt-realm',
        KEYCLOAK_CLIENT_ID: process.env.KEYCLOAK_CLIENT_ID || 'jwt-frontend'
      }
    },

    devServer: {
      open: true,
      port: 9000
    },

    framework: {
      plugins: ['Notify', 'Dialog', 'Loading']
    },

    animations: []
  }
})
