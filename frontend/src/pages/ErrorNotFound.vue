<!--
  ErrorNotFound — página 404 (rota não encontrada).

  Exibida pela rota catch-all quando nenhuma outra rota corresponde. Por não ser
  envolvida pelo MainLayout, declara seu próprio QLayout e oferece um botão para
  retornar ao início.
-->
<template>
  <q-layout view="lHh Lpr lFf">
    <q-page-container>
      <q-page class="flex flex-center column">
        <div class="text-h2 text-grey-7">404</div>
        <div class="text-subtitle1 q-mb-md">Página não encontrada</div>
        <q-btn color="primary" label="Início" to="/" unelevated />
      </q-page>
    </q-page-container>
  </q-layout>
</template>
