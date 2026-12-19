<script setup lang="ts">
import { ref, onMounted } from 'vue'
import apiClient from '../services/apiClient'
import Swal from 'sweetalert2'

interface AffiliateUser {
  id: number
  username: string
  referralCode: string
  totalCommission: number
  pendingCommission?: number
  totalInvites: number
  referredBy: string
}

const affiliates = ref<AffiliateUser[]>([])
const loading = ref(true)

const fetchAffiliates = async () => {
  loading.value = true
  try {
    const res = await apiClient.get<AffiliateUser[]>('/admin/affiliates')
    affiliates.value = res.data
  } catch (error: any) {
    Swal.fire('Lỗi', 'Không thể tải danh sách affiliate', 'error')
  } finally {
    loading.value = false
  }
}

const approveCommission = async (id: number) => {
  const result = await Swal.fire({
    title: 'Xác nhận duyệt?',
    text: 'Hệ thống sẽ cộng hoa hồng chờ duyệt vào số dư chính của người dùng!',
    icon: 'question',
    showCancelButton: true,
    confirmButtonText: 'Đồng ý',
    cancelButtonText: 'Hủy'
  })
  if (result.isConfirmed) {
    try {
      await apiClient.post(`/admin/affiliates/${id}/approve`)
      Swal.fire('Thành công', 'Đã duyệt hoa hồng thành công!', 'success')
      fetchAffiliates()
    } catch (err: any) {
      Swal.fire('Lỗi', err.response?.data?.error || 'Có lỗi xảy ra', 'error')
    }
  }
}

onMounted(() => {
  fetchAffiliates()
})
</script>

<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
      <div>
        <h1 class="text-2xl font-black text-white tracking-tight">Quản Lý Affiliate</h1>
        <p class="text-sm text-slate-400 mt-1 font-medium">Theo dõi hoạt động mời bạn bè và hoa hồng của thành viên.</p>
      </div>
      <button @click="fetchAffiliates" class="px-4 py-2 bg-white/5 hover:bg-white/10 border border-white/10 rounded-xl text-sm font-bold text-slate-300 transition-colors flex items-center gap-2">
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path></svg>
        Làm mới
      </button>
    </div>

    <!-- Table -->
    <div class="bg-white/5 border border-white/10 rounded-3xl overflow-hidden backdrop-blur-xl">
      <div v-if="loading" class="p-12 text-center">
        <div class="w-8 h-8 border-2 border-indigo-500 border-t-transparent rounded-full animate-spin mx-auto mb-4"></div>
        <div class="text-slate-400 font-medium">Đang tải dữ liệu...</div>
      </div>

      <div v-else-if="affiliates.length === 0" class="p-12 text-center">
        <div class="text-slate-500 mb-2 font-medium">Chưa có dữ liệu Affiliate nào</div>
      </div>

      <div v-else class="overflow-x-auto">
        <table class="w-full text-left whitespace-nowrap">
          <thead>
            <tr class="border-b border-white/5 bg-white/5">
              <th class="px-6 py-4 text-xs font-bold text-slate-400 uppercase tracking-wider">ID</th>
              <th class="px-6 py-4 text-xs font-bold text-slate-400 uppercase tracking-wider">Tài khoản</th>
              <th class="px-6 py-4 text-xs font-bold text-slate-400 uppercase tracking-wider">Mã Giới Thiệu</th>
              <th class="px-6 py-4 text-xs font-bold text-slate-400 uppercase tracking-wider">Số người mời</th>
              <th class="px-6 py-4 text-xs font-bold text-slate-400 uppercase tracking-wider text-right">Tổng hoa hồng</th>
              <th class="px-6 py-4 text-xs font-bold text-slate-400 uppercase tracking-wider text-right">Chờ duyệt</th>
              <th class="px-6 py-4 text-xs font-bold text-slate-400 uppercase tracking-wider">Người giới thiệu</th>
              <th class="px-6 py-4 text-xs font-bold text-slate-400 uppercase tracking-wider text-center">Thao tác</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-white/5">
            <tr v-for="user in affiliates" :key="user.id" class="hover:bg-white/5 transition-colors group">
              <td class="px-6 py-4 text-sm font-mono text-slate-500">#{{ user.id }}</td>
              <td class="px-6 py-4">
                <div class="font-bold text-slate-200">{{ user.username }}</div>
              </td>
              <td class="px-6 py-4">
                <span class="px-2.5 py-1 bg-white/5 border border-white/10 rounded-lg text-xs font-mono font-bold text-slate-300">
                  {{ user.referralCode || 'Chưa có' }}
                </span>
              </td>
              <td class="px-6 py-4">
                <div class="font-bold text-indigo-400">{{ user.totalInvites }} <span class="text-xs text-slate-500">người</span></div>
              </td>
              <td class="px-6 py-4 text-right">
                <div class="font-bold text-emerald-400 font-mono">{{ Number(user.totalCommission).toLocaleString() }}đ</div>
              </td>
              <td class="px-6 py-4 text-right">
                <div class="font-bold text-amber-400 font-mono">{{ Number(user.pendingCommission || 0).toLocaleString() }}đ</div>
              </td>
              <td class="px-6 py-4">
                <div v-if="user.referredBy" class="text-sm font-medium text-slate-300 bg-white/5 px-3 py-1 rounded-full border border-white/10 inline-block">
                  {{ user.referredBy }}
                </div>
                <div v-else class="text-xs font-medium text-slate-500 italic">Không có</div>
              </td>
              <td class="px-6 py-4 text-center">
                <button v-if="(user.pendingCommission || 0) > 0" @click="approveCommission(user.id)" class="px-3 py-1.5 bg-emerald-500/20 text-emerald-400 hover:bg-emerald-500 hover:text-white rounded-lg text-xs font-bold transition-colors">
                  Duyệt Tiền
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>
