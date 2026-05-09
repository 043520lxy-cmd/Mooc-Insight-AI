import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// https://vitejs.dev/config/
export default defineConfig({
    plugins: [vue()],
    resolve: {
        alias: {
            '@': path.resolve(__dirname, './src')
        }
    },
    server: {
        port: 3000,
        historyApiFallback: {
            rewrites: [
                { from: /^\/course\/.*$/, to: '/index.html' },
                { from: /^\/category\/.*$/, to: '/index.html' },
                { from: /./, to: '/index.html' }
            ]
        },
        proxy: {
            '/api': {
                target: 'http://localhost:8080',
                changeOrigin: true,
                configure: (proxy, options) => {
                    // 增加超时时间，防止大图片加载超时
                    proxy.timeout = 60000; // 60s
                },
                // 重写请求路径 - 在转发请求前对请求进行预处理
                rewrite: (path) => path
            }
        }
    },
    css: {
        preprocessorOptions: {
            scss: {
                charset: false
            }
        }
    },
    build: {
        charset: 'utf8'
    }
}) 