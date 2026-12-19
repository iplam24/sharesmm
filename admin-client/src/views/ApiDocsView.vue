<script setup lang="ts">
const apiUrl = window.location.origin.replace(':5173', ':8080') + '/api/v2'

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
    <!-- Header Section -->
    <div class="bg-white/[0.02] backdrop-blur-xl p-6 rounded-2xl shadow-none border border-white/5 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 relative overflow-hidden">
      <div class="absolute top-0 right-0 w-32 h-32 bg-indigo-500/20 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2"></div>
      <div>
        <h3 class="text-xl font-bold text-white flex items-center gap-2">
          <span class="text-indigo-600">📚</span> Tài liệu Tích hợp API
        </h3>
        <p class="text-sm text-slate-500 mt-1">Cung cấp tài liệu API chuẩn quốc tế v2 cho khách hàng của bạn.</p>
      </div>
    </div>

    <!-- General Info -->
    <div class="bg-white/[0.02] backdrop-blur-xl p-8 rounded-2xl shadow-none border border-white/5 overflow-hidden">
      <h3 class="text-xs font-bold text-slate-500 uppercase tracking-wider mb-4">1. Thông tin chung</h3>
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div class="bg-white/5 p-4 rounded-xl border border-white/10">
          <p class="text-slate-500 text-xs uppercase tracking-wider mb-1">API URL</p>
          <code class="text-indigo-400 font-bold text-sm break-all">{{ apiUrl }}</code>
        </div>
        <div class="bg-white/5 p-4 rounded-xl border border-white/10">
          <p class="text-slate-500 text-xs uppercase tracking-wider mb-1">HTTP Method</p>
          <span class="text-emerald-400 font-bold text-sm">POST</span>
        </div>
        <div class="bg-white/5 p-4 rounded-xl border border-white/10">
          <p class="text-slate-500 text-xs uppercase tracking-wider mb-1">Response Format</p>
          <span class="text-blue-400 font-bold text-sm">JSON</span>
        </div>
        <div class="bg-white/5 p-4 rounded-xl border border-white/10">
          <p class="text-slate-500 text-xs uppercase tracking-wider mb-1">API KEY</p>
          <span class="text-amber-400 font-bold text-sm text-balance">Copy tại trang Hồ Sơ Cá Nhân (Profile)</span>
        </div>
      </div>
    </div>

    <!-- Endpoints List -->
    <div class="bg-white/[0.02] backdrop-blur-xl p-8 rounded-2xl shadow-none border border-white/5 overflow-hidden space-y-12">
      <h3 class="text-xs font-bold text-slate-500 uppercase tracking-wider mb-6">2. Các lệnh khả dụng (Actions)</h3>

      <!-- Lấy dịch vụ -->
      <div class="space-y-4">
        <h4 class="font-bold text-white text-lg border-b border-white/10 pb-2">Service List</h4>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="overflow-x-auto rounded-xl border border-white/5 bg-white/5 p-1">
            <table class="w-full text-left border-collapse text-sm">
              <tbody>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold w-32">key</td><td class="p-3 text-slate-300">Your API key</td></tr>
                <tr><td class="p-3 font-mono text-indigo-400 font-bold">action</td><td class="p-3 text-slate-300"><code>services</code></td></tr>
              </tbody>
            </table>
          </div>
          <div>
            <p class="text-xs text-slate-500 mb-2 font-bold uppercase tracking-wider">Service List API Responses</p>
            <pre class="bg-[#1e293b] text-emerald-400 p-5 rounded-2xl overflow-x-auto text-sm shadow-inner font-mono leading-relaxed border border-slate-700/50"><code>{{ apiCodeBlocks.services }}</code></pre>
          </div>
        </div>
      </div>

      <!-- Add Order -->
      <div class="space-y-4">
        <h4 class="font-bold text-white text-lg border-b border-white/10 pb-2">Add Order</h4>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="overflow-x-auto rounded-xl border border-white/5 bg-white/5 p-1">
            <table class="w-full text-left border-collapse text-sm">
              <tbody>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold w-48">key</td><td class="p-3 text-slate-300">Your API key</td></tr>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold">action</td><td class="p-3 text-slate-300"><code>add</code></td></tr>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold">service</td><td class="p-3 text-slate-300">Service ID</td></tr>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold">link</td><td class="p-3 text-slate-300">Link to page</td></tr>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold">quantity</td><td class="p-3 text-slate-300">Needed quantity</td></tr>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold">runs (optional)</td><td class="p-3 text-slate-300">Runs to deliver</td></tr>
                <tr><td class="p-3 font-mono text-indigo-400 font-bold">interval (optional)</td><td class="p-3 text-slate-300">Interval in minutes(>5 minutes)</td></tr>
              </tbody>
            </table>
          </div>
          <div>
            <p class="text-xs text-slate-500 mb-2 font-bold uppercase tracking-wider">Response</p>
            <pre class="bg-[#1e293b] text-emerald-400 p-5 rounded-2xl overflow-x-auto text-sm shadow-inner font-mono leading-relaxed border border-slate-700/50"><code>{{ apiCodeBlocks.add }}</code></pre>
          </div>
        </div>
      </div>

      <!-- Order Status -->
      <div class="space-y-4">
        <h4 class="font-bold text-white text-lg border-b border-white/10 pb-2">Order Status</h4>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="overflow-x-auto rounded-xl border border-white/5 bg-white/5 p-1">
            <table class="w-full text-left border-collapse text-sm">
              <tbody>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold w-48">key</td><td class="p-3 text-slate-300">Your API key</td></tr>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold">action</td><td class="p-3 text-slate-300"><code>status</code></td></tr>
                <tr><td class="p-3 font-mono text-indigo-400 font-bold">order</td><td class="p-3 text-slate-300">Order ID</td></tr>
              </tbody>
            </table>
          </div>
          <div>
            <p class="text-xs text-slate-500 mb-2 font-bold uppercase tracking-wider">Response</p>
            <pre class="bg-[#1e293b] text-emerald-400 p-5 rounded-2xl overflow-x-auto text-sm shadow-inner font-mono leading-relaxed border border-slate-700/50"><code>{{ apiCodeBlocks.status }}</code></pre>
          </div>
        </div>
      </div>

      <!-- Multiple orders status -->
      <div class="space-y-4">
        <h4 class="font-bold text-white text-lg border-b border-white/10 pb-2">Multiple orders status</h4>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="overflow-x-auto rounded-xl border border-white/5 bg-white/5 p-1">
            <table class="w-full text-left border-collapse text-sm">
              <tbody>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold w-48">key</td><td class="p-3 text-slate-300">Your API key</td></tr>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold">action</td><td class="p-3 text-slate-300"><code>status</code></td></tr>
                <tr><td class="p-3 font-mono text-indigo-400 font-bold">orders</td><td class="p-3 text-slate-300">Order IDs separated by comma</td></tr>
              </tbody>
            </table>
          </div>
          <div>
            <p class="text-xs text-slate-500 mb-2 font-bold uppercase tracking-wider">Response</p>
            <pre class="bg-[#1e293b] text-emerald-400 p-5 rounded-2xl overflow-x-auto text-sm shadow-inner font-mono leading-relaxed border border-slate-700/50"><code>{{ apiCodeBlocks.multiStatus }}</code></pre>
          </div>
        </div>
      </div>

      <!-- Create refill -->
      <div class="space-y-4">
        <h4 class="font-bold text-white text-lg border-b border-white/10 pb-2">Create refill</h4>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="overflow-x-auto rounded-xl border border-white/5 bg-white/5 p-1">
            <table class="w-full text-left border-collapse text-sm">
              <tbody>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold w-48">key</td><td class="p-3 text-slate-300">Your API key</td></tr>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold">action</td><td class="p-3 text-slate-300"><code>refill</code></td></tr>
                <tr><td class="p-3 font-mono text-indigo-400 font-bold">order</td><td class="p-3 text-slate-300">Order ID</td></tr>
              </tbody>
            </table>
          </div>
          <div>
            <p class="text-xs text-slate-500 mb-2 font-bold uppercase tracking-wider">Response</p>
            <pre class="bg-[#1e293b] text-emerald-400 p-5 rounded-2xl overflow-x-auto text-sm shadow-inner font-mono leading-relaxed border border-slate-700/50"><code>{{ apiCodeBlocks.refill }}</code></pre>
          </div>
        </div>
      </div>

      <!-- Create multiple refill -->
      <div class="space-y-4">
        <h4 class="font-bold text-white text-lg border-b border-white/10 pb-2">Create multiple refill</h4>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="overflow-x-auto rounded-xl border border-white/5 bg-white/5 p-1">
            <table class="w-full text-left border-collapse text-sm">
              <tbody>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold w-48">key</td><td class="p-3 text-slate-300">Your API key</td></tr>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold">action</td><td class="p-3 text-slate-300"><code>refill</code></td></tr>
                <tr><td class="p-3 font-mono text-indigo-400 font-bold">orders</td><td class="p-3 text-slate-300">Order IDs (separated by a comma, up to 100 IDs)</td></tr>
              </tbody>
            </table>
          </div>
          <div>
            <p class="text-xs text-slate-500 mb-2 font-bold uppercase tracking-wider">Response</p>
            <pre class="bg-[#1e293b] text-emerald-400 p-5 rounded-2xl overflow-x-auto text-sm shadow-inner font-mono leading-relaxed border border-slate-700/50"><code>{{ apiCodeBlocks.multiRefill }}</code></pre>
          </div>
        </div>
      </div>

      <!-- Get refill status -->
      <div class="space-y-4">
        <h4 class="font-bold text-white text-lg border-b border-white/10 pb-2">Get refill status</h4>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="overflow-x-auto rounded-xl border border-white/5 bg-white/5 p-1">
            <table class="w-full text-left border-collapse text-sm">
              <tbody>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold w-48">key</td><td class="p-3 text-slate-300">Your API key</td></tr>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold">action</td><td class="p-3 text-slate-300"><code>refill_status</code></td></tr>
                <tr><td class="p-3 font-mono text-indigo-400 font-bold">refill</td><td class="p-3 text-slate-300">Refill ID</td></tr>
              </tbody>
            </table>
          </div>
          <div>
            <p class="text-xs text-slate-500 mb-2 font-bold uppercase tracking-wider">Response</p>
            <pre class="bg-[#1e293b] text-emerald-400 p-5 rounded-2xl overflow-x-auto text-sm shadow-inner font-mono leading-relaxed border border-slate-700/50"><code>{{ apiCodeBlocks.refillStatus }}</code></pre>
          </div>
        </div>
      </div>

      <!-- Get multi Refill status -->
      <div class="space-y-4">
        <h4 class="font-bold text-white text-lg border-b border-white/10 pb-2">Get multi Refill status</h4>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="overflow-x-auto rounded-xl border border-white/5 bg-white/5 p-1">
            <table class="w-full text-left border-collapse text-sm">
              <tbody>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold w-48">key</td><td class="p-3 text-slate-300">Your API key</td></tr>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold">action</td><td class="p-3 text-slate-300"><code>refill_status</code></td></tr>
                <tr><td class="p-3 font-mono text-indigo-400 font-bold">refills</td><td class="p-3 text-slate-300">Refills ID separated by comma</td></tr>
              </tbody>
            </table>
          </div>
          <div>
            <p class="text-xs text-slate-500 mb-2 font-bold uppercase tracking-wider">Response</p>
            <pre class="bg-[#1e293b] text-emerald-400 p-5 rounded-2xl overflow-x-auto text-sm shadow-inner font-mono leading-relaxed border border-slate-700/50"><code>{{ apiCodeBlocks.multiRefillStatus }}</code></pre>
          </div>
        </div>
      </div>

      <!-- Create cancel -->
      <div class="space-y-4">
        <h4 class="font-bold text-white text-lg border-b border-white/10 pb-2">Create cancel</h4>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="overflow-x-auto rounded-xl border border-white/5 bg-white/5 p-1">
            <table class="w-full text-left border-collapse text-sm">
              <tbody>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold w-48">key</td><td class="p-3 text-slate-300">Your API key</td></tr>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold">action</td><td class="p-3 text-slate-300"><code>cancel</code></td></tr>
                <tr><td class="p-3 font-mono text-indigo-400 font-bold">orders</td><td class="p-3 text-slate-300">Order IDs (separated by a comma, up to 100 IDs)</td></tr>
              </tbody>
            </table>
          </div>
          <div>
            <p class="text-xs text-slate-500 mb-2 font-bold uppercase tracking-wider">Response</p>
            <pre class="bg-[#1e293b] text-emerald-400 p-5 rounded-2xl overflow-x-auto text-sm shadow-inner font-mono leading-relaxed border border-slate-700/50"><code>{{ apiCodeBlocks.cancel }}</code></pre>
          </div>
        </div>
      </div>

      <!-- User balance -->
      <div class="space-y-4">
        <h4 class="font-bold text-white text-lg border-b border-white/10 pb-2">User balance</h4>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="overflow-x-auto rounded-xl border border-white/5 bg-white/5 p-1">
            <table class="w-full text-left border-collapse text-sm">
              <tbody>
                <tr class="border-b border-white/5"><td class="p-3 font-mono text-indigo-400 font-bold w-48">key</td><td class="p-3 text-slate-300">Your API key</td></tr>
                <tr><td class="p-3 font-mono text-indigo-400 font-bold">action</td><td class="p-3 text-slate-300"><code>balance</code></td></tr>
              </tbody>
            </table>
          </div>
          <div>
            <p class="text-xs text-slate-500 mb-2 font-bold uppercase tracking-wider">Response</p>
            <pre class="bg-[#1e293b] text-emerald-400 p-5 rounded-2xl overflow-x-auto text-sm shadow-inner font-mono leading-relaxed border border-slate-700/50"><code>{{ apiCodeBlocks.balance }}</code></pre>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<style scoped>
</style>
