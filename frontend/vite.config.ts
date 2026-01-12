import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import { resolve } from 'path'

export default defineConfig({
    plugins: [react()],
    resolve: {
        alias: {
            '@': resolve(__dirname, 'src')
        }
    },
    server: {
        port: 3000,
        host: true, // Listen on all addresses
        allowedHosts: [
            'yylty-92-36-83-170.a.free.pinggy.link',
            '.pinggy.link',
            'localhost'
        ],
        hmr: {
            // Fix for WebSocket over tunnel
            clientPort: 443
        },
        proxy: {
            '/api': {
                target: 'http://localhost:8080',
                changeOrigin: true
            }
        }
    },
    build: {
        outDir: 'dist',
        sourcemap: true
    }
})
