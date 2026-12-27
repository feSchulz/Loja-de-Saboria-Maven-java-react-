/**
 * CONFIGURAÇÃO DO VITE (ferramenta de build e servidor de desenvolvimento)
 * -----------------------------------------------------------------------
 * O Vite roda o React em http://localhost:5173 e recarrega a página a cada alteração.
 *
 * `proxy`: toda chamada do front para /api/... é redirecionada para o Tomcat,
 * em http://localhost:8080/loja-saboaria/api/... (o caminho do WAR é acrescentado
 * pela opção `rewrite`). Assim o navegador não sofre bloqueio de CORS no desenvolvimento
 * e o código do front usa caminhos curtos como "/api/pedidos".
 */

import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        // "/api/pedidos" vira "/loja-saboaria/api/pedidos" (o contexto do WAR no Tomcat)
        rewrite: (caminho) => '/loja-saboaria' + caminho,
      },
    },
  },
});
