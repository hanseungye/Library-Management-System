import process from 'node:process';
import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig(({ mode }) => {
  // 세 번째 인자 '' → VITE_ 접두사 없는 변수도 읽음 (Node 쪽에서만 사용)
  const env = loadEnv(mode, process.cwd(), '');

  return {
    plugins: [react()],
    server: {
      proxy: {
        '/api/book-search': {
          target: 'https://dapi.kakao.com',
          changeOrigin: true,
          rewrite: (path) => path.replace(/^\/api\/book-search/, '/v3/search/book'),
          headers: { Authorization: `KakaoAK ${env.KAKAO_REST_KEY}` },
        },
      },
    },
  };
});