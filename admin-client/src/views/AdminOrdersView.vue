<script setup lang="ts">
import { ref, onMounted } from 'vue'
import apiClient from '../services/apiClient'

const orders = ref<any>({ content: [], number: 0, totalPages: 0 })
const loading = ref(false)

const fetchOrders = async (page = 0, size = 50) => {
  loading.value = true
  try {
    const res = await apiClient.get(`/admin/orders?page=${page}&size=${size}`)
    orders.value = res.data
  } catch (err) {
    console.error('Không thể tải danh sách đơn hàng', err)
  } finally {
    loading.value = false
  }
}

const getStatusStyle = (status: string) => {
  const s = status.toLowerCase()
  if (s === 'pending' || s === 'in progress') return 'bg-amber-500/20 text-amber-700 border-amber-200 shadow-amber-100/50'
  if (s === 'completed') return 'bg-emerald-500/20 text-emerald-700 border-emerald-200 shadow-emerald-100/50'
  if (s === 'canceled' || s === 'partial') return 'bg-red-500/20 text-red-700 border-red-200 shadow-red-100/50'
  return 'bg-white/5 text-white border-white/10 shadow-slate-100/50'
}

onMounted(() => {
  fetchOrders()
})
</script>

<template>
  <div class="space-y-6">
    <!-- Header Section -->
    <div class="bg-white/[0.02] backdrop-blur-xl p-6 rounded-2xl shadow-none border border-white/5 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 relative overflow-hidden">
      <div class="absolute top-0 right-0 w-32 h-32 bg-amber-500/20 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2"></div>
      <div>
        <h3 class="text-xl font-bold text-white flex items-center gap-2">
          <span class="text-amber-500">🛒</span> Quản Lý Đơn Hàng
        </h3>
        <p class="text-sm text-slate-500 mt-1">Theo dõi toàn bộ đơn hàng của người dùng trên hệ thống.</p>
      </div>
      <button @click="fetchOrders(0)" :disabled="loading" class="w-full sm:w-auto px-5 py-2.5 bg-white/[0.02] backdrop-blur-xl hover:bg-white/5 text-white font-semibold rounded-xl border border-white/10 transition-all shadow-none flex items-center justify-center gap-2 disabled:opacity-50">
        <svg v-if="loading" class="animate-spin h-4 w-4" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
        <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M4 2a1 1 0 011 1v2.101a7.002 7.002 0 0111.601 2.566 1 1 0 11-1.885.666A5.002 5.002 0 005.999 7H9a1 1 0 010 2H4a1 1 0 01-1-1V3a1 1 0 011-1zm.008 9.057a1 1 0 011.276.61A5.002 5.002 0 0014.001 13H11a1 1 0 110-2h5a1 1 0 011 1v5a1 1 0 11-2 0v-2.101a7.002 7.002 0 01-11.601-2.566 1 1 0 01.61-1.276z" clip-rule="evenodd" /></svg>
        Làm mới
      </button>
    </div>

    <!-- Data Table -->
    <div class="bg-white/[0.02] backdrop-blur-xl rounded-2xl shadow-none border border-white/5 overflow-hidden relative">
      <div v-if="loading" class="absolute inset-0 bg-white/5 backdrop-blur-sm z-10 flex items-center justify-center">
        <div class="bg-white/[0.02] backdrop-blur-xl p-4 rounded-xl shadow-[0_0_20px_rgba(0,0,0,0.5)] border border-white/5 flex items-center gap-3">
          <svg class="animate-spin h-6 w-6 text-indigo-600" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
          <span class="font-bold text-white">Đang tải dữ liệu...</span>
        </div>
      </div>

      <div class="overflow-x-auto">
        <table class="w-full text-left border-collapse whitespace-nowrap md:whitespace-normal">
          <thead>
            <tr class="bg-white/5 text-slate-500 text-sm border-b border-white/5">
              <th class="p-4 font-bold uppercase tracking-wider text-xs w-16">ID</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs">User</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs min-w-[200px]">Dịch Vụ</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs">Link</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs text-right">Số lượng</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs text-right text-indigo-600">Cước phí</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs text-center">Trạng thái</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs text-right">Thời gian</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="orders?.content?.length === 0 && !loading">
              <td colspan="8" class="p-12 text-center">
                <div class="flex flex-col items-center justify-center text-slate-500">
                  <span class="text-4xl mb-3">📭</span>
                  <p class="font-medium">Chưa có đơn hàng nào trên hệ thống</p>
                </div>
              </td>
            </tr>
            <tr v-for="order in orders?.content" :key="order.id" class="border-b border-slate-50 hover:bg-white/5 transition-colors text-sm group">
              <td class="p-4 font-mono font-bold text-slate-500 text-xs">#{{ order.id }}</td>
              <td class="p-4">
                <div class="flex items-center gap-2">
                  <div class="w-6 h-6 rounded-full bg-gradient-to-tr from-indigo-100 to-purple-100 border border-indigo-200 flex items-center justify-center text-indigo-700 font-bold text-[10px]">
                    {{ order.user?.username?.charAt(0).toUpperCase() || 'U' }}
                  </div>
                  <span class="font-bold text-indigo-700">{{ order.user?.username }}</span>
                </div>
              </td>
              <td class="p-4">
                <div class="font-bold text-white line-clamp-2 leading-tight mb-1" v-if="order.service">{{ order.service.name }}</div>
                <div class="text-[10px] text-slate-500 font-medium uppercase tracking-wider" v-if="order.service">{{ order.service.network }}</div>
              </td>
              <td class="p-4">
                <a :href="order.link" target="_blank" class="text-slate-500 hover:text-indigo-600 hover:underline truncate max-w-[150px] md:max-w-[200px] inline-block transition-colors" :title="order.link">
                  {{ order.link }}
                </a>
              </td>
              <td class="p-4 font-bold text-white text-right">{{ Number(order.quantity).toLocaleString() }}</td>
              <td class="p-4 text-right">
                <span class="font-bold text-emerald-600 bg-emerald-500/20 px-2 py-1 rounded border border-emerald-500/30 inline-block">
                  {{ Number(order.charge).toLocaleString() }} ₫
                </span>
              </td>
              <td class="p-4 text-center">
                <div class="flex flex-col items-center">
                  <span :class="['px-3 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider border shadow-none', getStatusStyle(order.status)]">
                    {{ order.status }}
                  </span>
                  <div v-if="order.remains > 0" class="text-[10px] font-bold text-rose-500 mt-1.5 bg-rose-50 px-2 py-0.5 rounded border border-rose-100">
                    Còn: {{ order.remains }}
                  </div>
                </div>
              </td>
              <td class="p-4 text-right">
                <div class="text-slate-300 font-medium">{{ new Date(order.createdAt).toLocaleDateString('vi-VN') }}</div>
                <div class="text-[10px] text-slate-500">{{ new Date(order.createdAt).toLocaleTimeString('vi-VN') }}</div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Phân trang -->
      <div class="p-4 border-t border-white/5 flex flex-col sm:flex-row justify-between items-center gap-4 bg-black/20">
        <span class="text-sm text-slate-500 font-medium">Trang <span class="text-white font-bold">{{ (orders?.number || 0) + 1 }}</span> / {{ orders?.totalPages || 1 }}</span>
        <div class="flex gap-2 w-full sm:w-auto">
          <button @click="fetchOrders(orders.number - 1)" :disabled="!orders || orders.number === 0 || loading" class="flex-1 sm:flex-none px-4 py-2 border border-white/10 rounded-xl bg-white/[0.02] backdrop-blur-xl hover:bg-white/5 disabled:opacity-50 text-sm font-bold text-slate-300 transition-colors shadow-none">« Trước</button>
          <button @click="fetchOrders(orders.number + 1)" :disabled="!orders || orders.number >= (orders.totalPages - 1) || orders.totalPages === 0 || loading" class="flex-1 sm:flex-none px-4 py-2 border border-white/10 rounded-xl bg-white/[0.02] backdrop-blur-xl hover:bg-white/5 disabled:opacity-50 text-sm font-bold text-slate-300 transition-colors shadow-none">Sau »</button>
        </div>
      </div>
    </div>
  </div>
</template>
