/* eslint-disable */

declare namespace NodeJS {
  interface ProcessEnv {
    NODE_ENV: string;
    VUE_ROUTER_MODE: 'hash' | 'history' | 'abstract' | undefined;
    VUE_ROUTER_BASE: string | undefined;
    SERVER: boolean;
    AUTH_URL: string;
    CRUD_URL: string;
    INTEGRATION_URL: string;
  }
}
