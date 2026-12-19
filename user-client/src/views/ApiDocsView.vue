<script setup lang="ts">
const siteDomain = typeof window !== 'undefined' 
  ? window.location.hostname.replace(/^api\./i, '').replace(/^www\./i, '') 
  : 'subvippro.com'

const apiUrl = (import.meta.env.VITE_API_URL || (typeof window !== 'undefined' 
  ? `${window.location.origin.replace(':5173', ':8080').replace(':5174', ':8080')}/api` 
  : 'https://subvippro.com/api')) + '/v2'

const apiCodeBlocks = {
  services: `[
  {
    "service": 1,
    "name": "Followers",
    "type": "Default",
    "category": "First Category",
    "rate": "0.90",
    "min": "50",
    "max": "10000",
    "refill": true
  },
  {
    "service": 2,
    "name": "Comments",
    "type": "Custom Comments",
    "category": "Second Category",
    "rate": "8",
    "min": "10",
    "max": "1500",
    "refill": false
  }
]`,
  add: `{
  "order": 23501
}`,
  status: `{
  "charge": "0.27819",
  "start_count": "3572",
  "status": "Partial",
  "remains": "157",
  "currency": "USD"
}`,
  multiStatus: `[
    "1": {
          "charge": "0.27819",
          "start_count": "3572",
          "status": "Partial",
          "remains": "157",
          "currency": "USD"
    },
    "10": {
          "error": "Incorrect order ID"
    },
    "100": {
          "charge": "1.44219",
          "start_count": "234",
          "status": "In progress",
          "remains": "10",
          "currency": "USD"
    }
]`,
  refill: `{
  "refill": "1"
}`,
  multiRefill: `[
    {
        "order": 1,
        "refill": 1
    },
    {
        "order": 2,
        "refill": 2
    },
    {
        "order": 3,
        "refill": {
            "error": "Incorrect order ID"
        }
    }
]`,
  refillStatus: `{
  "status": "Completed"
}`,
  multiRefillStatus: `[
  {
    "refill" : "1",
    "status": "Completed"
  },
  {
    "refill" : "2",
    "status": "In progess"
  }
]`,
  cancel: `[
  {
    "order": 9,
    "cancel": {
              "error": "Incorrect order ID"
              }
  },
  {
    "order": 2,
    "cancel": 1
  }
]`,
  balance: `{
  "balance": "100.84292",
  "currency": "USD"
}`
}
</script>

<template>
  <div class="space-y-6">
    <div class="rounded-3xl bg-gradient-to-r from-slate-900 to-indigo-900 p-8 text-white shadow-xl shadow-indigo-900/20">
      <h2 class="text-3xl font-black tracking-tight mb-2">Tài Liệu API</h2>
      <p class="text-indigo-200 font-medium">Tích hợp dịch vụ của chúng tôi vào Website, SMM Panel hoặc phần mềm của bạn.</p>
    </div>

    <div class="bg-white dark:bg-slate-900 rounded-3xl p-6 md:p-8 shadow-sm border border-slate-200 dark:border-slate-800 space-y-8 transition-colors relative overflow-hidden">
      
      <!-- Electronic Circuit Line Overlays -->
      <div class="absolute left-0 top-0 bottom-0 w-6 pointer-events-none overflow-hidden opacity-30 dark:opacity-65 z-0">
        <svg class="h-full w-full" xmlns="http://www.w3.org/2000/svg">
          <path d="M 5 0 L 5 150 L 18 170 L 18 300 L 5 320 L 5 600 L 15 615 L 15 1000" fill="none" stroke="rgba(59, 130, 246, 0.12)" stroke-width="1.5" />
          <path d="M 5 0 L 5 150 L 18 170 L 18 300 L 5 320 L 5 600 L 15 615 L 15 1000" fill="none" stroke="#3b82f6" stroke-width="2" class="circuit-line" />
          
          <path d="M 15 50 L 15 120 L 5 135 L 5 280 L 12 295 L 12 700 L 5 710" fill="none" stroke="rgba(139, 92, 246, 0.12)" stroke-width="1.5" />
          <path d="M 15 50 L 15 120 L 5 135 L 5 280 L 12 295 L 12 700 L 5 710" fill="none" stroke="#8b5cf6" stroke-width="2" class="circuit-line" style="animation-delay: 1.5s;" />
        </svg>
      </div>
      <div class="absolute right-0 top-0 bottom-0 w-6 pointer-events-none overflow-hidden opacity-30 dark:opacity-65 z-0">
        <svg class="h-full w-full" xmlns="http://www.w3.org/2000/svg">
          <path d="M 15 0 L 15 200 L 5 215 L 5 400 L 18 420 L 18 800 L 5 820" fill="none" stroke="rgba(59, 130, 246, 0.12)" stroke-width="1.5" />
          <path d="M 15 0 L 15 200 L 5 215 L 5 400 L 18 420 L 18 800 L 5 820" fill="none" stroke="#3b82f6" stroke-width="2" class="circuit-line" style="animation-delay: 0.8s;" />
        </svg>
      </div>

      <!-- Giới thiệu -->
      <section class="relative z-10">
        <h3 class="text-xl font-bold text-slate-800 dark:text-slate-100 mb-4 border-b border-slate-100 dark:border-slate-800 pb-2">1. Thông tin chung</h3>
        <ul class="space-y-3 text-slate-600 dark:text-slate-400">
          <li><strong class="text-slate-800 dark:text-slate-200">Domain hệ thống:</strong> <code class="px-2 py-1 bg-indigo-50 dark:bg-indigo-500/10 text-indigo-600 dark:text-indigo-400 rounded-md font-mono text-sm font-bold">{{ siteDomain }}</code></li>
          <li><strong class="text-slate-800 dark:text-slate-200">API URL:</strong> <code class="px-2 py-1 bg-slate-100 dark:bg-slate-800 text-pink-600 dark:text-pink-400 rounded-md font-mono text-sm">{{ apiUrl }}</code></li>
          <li><strong class="text-slate-800 dark:text-slate-200">HTTP Method:</strong> <span class="px-2 py-1 bg-blue-100 text-blue-700 dark:bg-blue-500/20 dark:text-blue-400 rounded-md font-bold text-xs">POST</span></li>
          <li><strong class="text-slate-800 dark:text-slate-200">Response Format:</strong> <span class="px-2 py-1 bg-green-100 text-green-700 dark:bg-green-500/20 dark:text-green-400 rounded-md font-bold text-xs">JSON</span></li>
          <li><strong class="text-slate-800 dark:text-slate-200">API Key:</strong> Lấy tại trang <router-link :to="{name: 'profile'}" class="text-blue-600 dark:text-blue-400 hover:underline">Hồ Sơ Cá Nhân</router-link> hoặc liên hệ Admin.</li>
        </ul>
      </section>

      <!-- Danh sách API -->
      <section class="relative z-10">
        <h3 class="text-xl font-bold text-slate-800 mb-4 border-b border-slate-100 dark:border-slate-800 pb-2 dark:text-slate-100">2. Các lệnh khả dụng (Actions)</h3>
        
        <div class="space-y-6">
          
          <!-- Lấy dịch vụ -->
          <div class="rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden bg-white/70 dark:bg-slate-900/60 backdrop-blur-sm shadow-sm">
            <div class="bg-slate-50 dark:bg-slate-800/50 px-5 py-3 border-b border-slate-200 dark:border-slate-800 font-bold text-slate-700 dark:text-slate-200">Service List</div>
            <div class="p-5 overflow-x-auto">
              <table class="w-full text-sm text-left mb-4">
                <tbody>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 w-32 font-semibold dark:text-slate-300">key</td><td class="py-2 text-slate-500 dark:text-slate-400">Your API key</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">action</td><td class="py-2 text-slate-500 dark:text-slate-400"><code>services</code></td></tr>
                </tbody>
              </table>
              <div class="font-semibold text-slate-700 dark:text-slate-300 mb-2">Service List API Responses:</div>
              <pre class="bg-slate-900 text-emerald-400/90 hover:text-emerald-300 p-4 rounded-xl text-xs font-mono shadow-inner border border-slate-850 hologram-scanlines hover-shimmer relative overflow-x-auto leading-relaxed transition-colors">{{ apiCodeBlocks.services }}</pre>
            </div>
          </div>

          <!-- Tạo đơn -->
          <div class="rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden bg-white/70 dark:bg-slate-900/60 backdrop-blur-sm shadow-sm">
            <div class="bg-slate-50 dark:bg-slate-800/50 px-5 py-3 border-b border-slate-200 dark:border-slate-800 font-bold text-slate-700 dark:text-slate-200">Add Order</div>
            <div class="p-5 overflow-x-auto">
              <table class="w-full text-sm text-left mb-4">
                <tbody>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300 w-48">key</td><td class="py-2 text-slate-500 dark:text-slate-400">Your API key</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">action</td><td class="py-2 text-slate-500 dark:text-slate-400"><code>add</code></td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">service</td><td class="py-2 text-slate-500 dark:text-slate-400">Service ID</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">link</td><td class="py-2 text-slate-500 dark:text-slate-400">Link to page</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">quantity</td><td class="py-2 text-slate-500 dark:text-slate-400">Needed quantity</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">runs (optional)</td><td class="py-2 text-slate-500 dark:text-slate-400">Runs to deliver</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">interval (optional)</td><td class="py-2 text-slate-500 dark:text-slate-400">Interval in minutes(>5 minutes)</td></tr>
                </tbody>
              </table>
              <div class="font-semibold text-slate-700 dark:text-slate-300 mb-2">Response:</div>
              <pre class="bg-slate-900 text-emerald-400/90 hover:text-emerald-300 p-4 rounded-xl text-xs font-mono shadow-inner border border-slate-850 hologram-scanlines hover-shimmer relative overflow-x-auto leading-relaxed transition-colors">{{ apiCodeBlocks.add }}</pre>
            </div>
          </div>

          <!-- Check Status -->
          <div class="rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden bg-white/70 dark:bg-slate-900/60 backdrop-blur-sm shadow-sm">
            <div class="bg-slate-50 dark:bg-slate-800/50 px-5 py-3 border-b border-slate-200 dark:border-slate-800 font-bold text-slate-700 dark:text-slate-200">Order Status</div>
            <div class="p-5 overflow-x-auto">
              <table class="w-full text-sm text-left mb-4">
                <tbody>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300 w-48">key</td><td class="py-2 text-slate-500 dark:text-slate-400">Your API key</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">action</td><td class="py-2 text-slate-500 dark:text-slate-400"><code>status</code></td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">order</td><td class="py-2 text-slate-500 dark:text-slate-400">Order ID</td></tr>
                </tbody>
              </table>
              <div class="font-semibold text-slate-700 dark:text-slate-300 mb-2">Response:</div>
              <pre class="bg-slate-900 text-emerald-400/90 hover:text-emerald-300 p-4 rounded-xl text-xs font-mono shadow-inner border border-slate-850 hologram-scanlines hover-shimmer relative overflow-x-auto leading-relaxed transition-colors">{{ apiCodeBlocks.status }}</pre>
            </div>
          </div>

          <!-- Multiple Status -->
          <div class="rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden bg-white/70 dark:bg-slate-900/60 backdrop-blur-sm shadow-sm">
            <div class="bg-slate-50 dark:bg-slate-800/50 px-5 py-3 border-b border-slate-200 dark:border-slate-800 font-bold text-slate-700 dark:text-slate-200">Multiple orders status</div>
            <div class="p-5 overflow-x-auto">
              <table class="w-full text-sm text-left mb-4">
                <tbody>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300 w-48">key</td><td class="py-2 text-slate-500 dark:text-slate-400">Your API key</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">action</td><td class="py-2 text-slate-500 dark:text-slate-400"><code>status</code></td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">orders</td><td class="py-2 text-slate-500 dark:text-slate-400">Order IDs separated by comma</td></tr>
                </tbody>
              </table>
              <div class="font-semibold text-slate-700 dark:text-slate-300 mb-2">Response:</div>
              <pre class="bg-slate-900 text-emerald-400/90 hover:text-emerald-300 p-4 rounded-xl text-xs font-mono shadow-inner border border-slate-850 hologram-scanlines hover-shimmer relative overflow-x-auto leading-relaxed transition-colors">{{ apiCodeBlocks.multiStatus }}</pre>
            </div>
          </div>

          <!-- Create Refill -->
          <div class="rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden bg-white/70 dark:bg-slate-900/60 backdrop-blur-sm shadow-sm">
            <div class="bg-slate-50 dark:bg-slate-800/50 px-5 py-3 border-b border-slate-200 dark:border-slate-800 font-bold text-slate-700 dark:text-slate-200">Create refill</div>
            <div class="p-5 overflow-x-auto">
              <table class="w-full text-sm text-left mb-4">
                <tbody>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300 w-48">key</td><td class="py-2 text-slate-500 dark:text-slate-400">Your API key</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">action</td><td class="py-2 text-slate-500 dark:text-slate-400"><code>refill</code></td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">order</td><td class="py-2 text-slate-500 dark:text-slate-400">Order ID</td></tr>
                </tbody>
              </table>
              <div class="font-semibold text-slate-700 dark:text-slate-300 mb-2">Response:</div>
              <pre class="bg-slate-900 text-emerald-400/90 hover:text-emerald-300 p-4 rounded-xl text-xs font-mono shadow-inner border border-slate-850 hologram-scanlines hover-shimmer relative overflow-x-auto leading-relaxed transition-colors">{{ apiCodeBlocks.refill }}</pre>
            </div>
          </div>

          <!-- Create Multiple Refill -->
          <div class="rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden bg-white/70 dark:bg-slate-900/60 backdrop-blur-sm shadow-sm">
            <div class="bg-slate-50 dark:bg-slate-800/50 px-5 py-3 border-b border-slate-200 dark:border-slate-800 font-bold text-slate-700 dark:text-slate-200">Create multiple refill</div>
            <div class="p-5 overflow-x-auto">
              <table class="w-full text-sm text-left mb-4">
                <tbody>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300 w-48">key</td><td class="py-2 text-slate-500 dark:text-slate-400">Your API key</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">action</td><td class="py-2 text-slate-500 dark:text-slate-400"><code>refill</code></td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">orders</td><td class="py-2 text-slate-500 dark:text-slate-400">Order IDs (separated by a comma, up to 100 IDs)</td></tr>
                </tbody>
              </table>
              <div class="font-semibold text-slate-700 dark:text-slate-300 mb-2">Response:</div>
              <pre class="bg-slate-900 text-emerald-400/90 hover:text-emerald-300 p-4 rounded-xl text-xs font-mono shadow-inner border border-slate-850 hologram-scanlines hover-shimmer relative overflow-x-auto leading-relaxed transition-colors">{{ apiCodeBlocks.multiRefill }}</pre>
            </div>
          </div>

          <!-- Get refill status -->
          <div class="rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden bg-white/70 dark:bg-slate-900/60 backdrop-blur-sm shadow-sm">
            <div class="bg-slate-50 dark:bg-slate-800/50 px-5 py-3 border-b border-slate-200 dark:border-slate-800 font-bold text-slate-700 dark:text-slate-200">Get refill status</div>
            <div class="p-5 overflow-x-auto">
              <table class="w-full text-sm text-left mb-4">
                <tbody>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300 w-48">key</td><td class="py-2 text-slate-500 dark:text-slate-400">Your API key</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">action</td><td class="py-2 text-slate-500 dark:text-slate-400"><code>refill_status</code></td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">refill</td><td class="py-2 text-slate-500 dark:text-slate-400">Refill ID</td></tr>
                </tbody>
              </table>
              <div class="font-semibold text-slate-700 dark:text-slate-300 mb-2">Response:</div>
              <pre class="bg-slate-900 text-emerald-400/90 hover:text-emerald-300 p-4 rounded-xl text-xs font-mono shadow-inner border border-slate-850 hologram-scanlines hover-shimmer relative overflow-x-auto leading-relaxed transition-colors">{{ apiCodeBlocks.refillStatus }}</pre>
            </div>
          </div>

          <!-- Get multi Refill status -->
          <div class="rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden bg-white/70 dark:bg-slate-900/60 backdrop-blur-sm shadow-sm">
            <div class="bg-slate-50 dark:bg-slate-800/50 px-5 py-3 border-b border-slate-200 dark:border-slate-800 font-bold text-slate-700 dark:text-slate-200">Get multi Refill status</div>
            <div class="p-5 overflow-x-auto">
              <table class="w-full text-sm text-left mb-4">
                <tbody>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300 w-48">key</td><td class="py-2 text-slate-500 dark:text-slate-400">Your API key</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">action</td><td class="py-2 text-slate-500 dark:text-slate-400"><code>refill_status</code></td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">refills</td><td class="py-2 text-slate-500 dark:text-slate-400">Refills ID separated by comma</td></tr>
                </tbody>
              </table>
              <div class="font-semibold text-slate-700 dark:text-slate-300 mb-2">Response:</div>
              <pre class="bg-slate-900 text-emerald-400/90 hover:text-emerald-300 p-4 rounded-xl text-xs font-mono shadow-inner border border-slate-850 hologram-scanlines hover-shimmer relative overflow-x-auto leading-relaxed transition-colors">{{ apiCodeBlocks.multiRefillStatus }}</pre>
            </div>
          </div>

          <!-- Create cancel -->
          <div class="rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden bg-white/70 dark:bg-slate-900/60 backdrop-blur-sm shadow-sm">
            <div class="bg-slate-50 dark:bg-slate-800/50 px-5 py-3 border-b border-slate-200 dark:border-slate-800 font-bold text-slate-700 dark:text-slate-200">Create cancel</div>
            <div class="p-5 overflow-x-auto">
              <table class="w-full text-sm text-left mb-4">
                <tbody>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300 w-48">key</td><td class="py-2 text-slate-500 dark:text-slate-400">Your API key</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">action</td><td class="py-2 text-slate-500 dark:text-slate-400"><code>cancel</code></td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">orders</td><td class="py-2 text-slate-500 dark:text-slate-400">Order IDs (separated by a comma, up to 100 IDs)</td></tr>
                </tbody>
              </table>
              <div class="font-semibold text-slate-700 dark:text-slate-300 mb-2">Response:</div>
              <pre class="bg-slate-900 text-emerald-400/90 hover:text-emerald-300 p-4 rounded-xl text-xs font-mono shadow-inner border border-slate-850 hologram-scanlines hover-shimmer relative overflow-x-auto leading-relaxed transition-colors">{{ apiCodeBlocks.cancel }}</pre>
            </div>
          </div>

          <!-- Số dư -->
          <div class="rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden bg-white/70 dark:bg-slate-900/60 backdrop-blur-sm shadow-sm">
            <div class="bg-slate-50 dark:bg-slate-800/50 px-5 py-3 border-b border-slate-200 dark:border-slate-800 font-bold text-slate-700 dark:text-slate-200">User balance</div>
            <div class="p-5 overflow-x-auto">
              <table class="w-full text-sm text-left mb-4">
                <tbody>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300 w-48">key</td><td class="py-2 text-slate-500 dark:text-slate-400">Your API key</td></tr>
                  <tr class="border-b border-slate-100 dark:border-slate-850"><td class="py-2 font-semibold dark:text-slate-300">action</td><td class="py-2 text-slate-500 dark:text-slate-400"><code>balance</code></td></tr>
                </tbody>
              </table>
              <div class="font-semibold text-slate-700 dark:text-slate-300 mb-2">Response:</div>
              <pre class="bg-slate-900 text-emerald-400/90 hover:text-emerald-300 p-4 rounded-xl text-xs font-mono shadow-inner border border-slate-850 hologram-scanlines hover-shimmer relative overflow-x-auto leading-relaxed transition-colors">{{ apiCodeBlocks.balance }}</pre>
            </div>
          </div>

        </div>
      </section>

    </div>
  </div>
</template>