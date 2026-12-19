<script setup lang="ts">
import { ref, onMounted } from 'vue'
import apiClient from '../services/apiClient'
import Swal from 'sweetalert2'

const loading = ref(true)
const requests = ref([] as any[])

const fetchRequests = async () => {
  try {
    const res = await apiClient.get('/admin/withdrawals')
    requests.value = res.data
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

const showQRModal = ref(false)
const selectedRequest = ref<any>(null)

const openQRModal = (req: any) => {
  selectedRequest.value = req
  showQRModal.value = true
}

const getQRUrl = (req: any) => {
  if (!req) return ''
  // Format: https://img.vietqr.io/image/<BANK_BIN>-<ACCOUNT_NUMBER>-<TEMPLATE>.png?amount=<AMOUNT>&addInfo=<INFO>&accountName=<NAME>
  return `https://img.vietqr.io/image/${req.bankName}-${req.bankAccountNumber}-compact2.jpg?amount=${req.amount}&addInfo=Thanh toan hoa hong ${req.username}&accountName=${encodeURIComponent(req.bankAccountName)}`
}

const approveRequest = async (id: number) => {
  try {
    const res = await apiClient.post(`/admin/withdrawals/${id}/approve`)
    Swal.fire('Thành công', res.data.message, 'success')
    showQRModal.value = false
    fetchRequests()
  } catch (err: any) {
    Swal.fire('Lỗi', err.response?.data?.error || 'Có lỗi xảy ra', 'error')
  }
}

const rejectRequest = async (id: number) => {
  const { isConfirmed } = await Swal.fire({
    title: 'Từ chối yêu cầu?',
    text: "Số tiền sẽ được hoàn lại vào Hoa hồng chờ duyệt của user.",
    icon: 'warning',
    showCancelButton: true,
    confirmButtonColor: '#ef4444',
    cancelButtonColor: '#64748b',
    confirmButtonText: 'Đồng ý từ chối'
  })

  if (!isConfirmed) return

  try {
    const res = await apiClient.post(`/admin/withdrawals/${id}/reject`)
    Swal.fire('Thành công', res.data.message, 'success')
    fetchRequests()
  } catch (err: any) {
    Swal.fire('Lỗi', err.response?.data?.error || 'Có lỗi xảy ra', 'error')
  }
}

onMounted(() => {
  fetchRequests()
})
</script>

<template>
  <div>
    <div class="flex items-center justify-between mb-8">
      <div>
        <h1 class="text-2xl font-bold text-slate-800 dark:text-white flex items-center gap-2">
          <span class="text-3xl">💰</span> Yêu Cầu Rút Tiền
        </h1>
        <p class="text-slate-500 dark:text-slate-400 mt-1">Quản lý và thanh toán hoa hồng cho Cộng tác viên</p>
      </div>
    </div>

    <!-- Loading Skeleton -->
    <div v-if="loading" class="animate-pulse space-y-4">
      <div v-for="i in 3" :key="i" class="h-24 bg-slate-200 dark:bg-slate-800 rounded-3xl"></div>
    </div>

    <div v-else class="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-3xl shadow-sm overflow-hidden">
      <div v-if="requests.length === 0" class="p-12 text-center text-slate-400 font-medium text-sm">
        <span class="text-4xl mb-4 block">📭</span>
        Chưa có yêu cầu rút tiền nào.
      </div>
      
      <div v-else class="overflow-x-auto">
        <table class="w-full text-sm text-left whitespace-nowrap">
          <thead>
            <tr class="bg-slate-50/70 dark:bg-slate-800/30 text-slate-400 border-b border-slate-100 dark:border-slate-800 font-semibold uppercase tracking-wider text-[11px]">
              <th class="px-6 py-4">Mã / Thời gian</th>
              <th class="px-6 py-4">User</th>
              <th class="px-6 py-4">Thông tin Ngân hàng</th>
              <th class="px-6 py-4 text-right">Số tiền</th>
              <th class="px-6 py-4">Trạng thái</th>
              <th class="px-6 py-4 text-right">Hành động</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-50 dark:divide-slate-800">
            <tr v-for="req in requests" :key="req.id" class="hover:bg-slate-50/50 dark:hover:bg-slate-800/20 transition-all duration-150">
              <td class="px-6 py-4">
                <div class="font-mono text-slate-700 dark:text-slate-300 font-bold">#{{ req.id }}</div>
                <div class="text-slate-500 text-xs">{{ new Date(req.createdAt).toLocaleString() }}</div>
              </td>
              <td class="px-6 py-4 font-bold text-indigo-600 dark:text-indigo-400">@{{ req.username }}</td>
              <td class="px-6 py-4">
                <div class="text-slate-700 dark:text-slate-300 font-bold">{{ req.bankName }} - {{ req.bankAccountNumber }}</div>
                <div class="text-slate-500 text-xs">{{ req.bankAccountName }}</div>
              </td>
              <td class="px-6 py-4 text-amber-600 dark:text-amber-400 font-bold text-right text-base font-mono">
                {{ Number(req.amount).toLocaleString() }}đ
              </td>
              <td class="px-6 py-4">
                <span v-if="req.status === 'PENDING'" class="px-3 py-1 bg-amber-500/10 text-amber-600 rounded-lg text-xs font-bold border border-amber-500/20">CHỜ DUYỆT</span>
                <span v-else-if="req.status === 'APPROVED'" class="px-3 py-1 bg-emerald-500/10 text-emerald-600 rounded-lg text-xs font-bold border border-emerald-500/20">ĐÃ DUYỆT</span>
                <span v-else-if="req.status === 'REJECTED'" class="px-3 py-1 bg-rose-500/10 text-rose-600 rounded-lg text-xs font-bold border border-rose-500/20">TỪ CHỐI</span>
              </td>
              <td class="px-6 py-4 text-right space-x-2">
                <button v-if="req.status === 'PENDING'" @click="openQRModal(req)" class="px-4 py-2 bg-indigo-50 text-indigo-600 dark:bg-indigo-500/10 dark:text-indigo-400 rounded-xl font-semibold hover:bg-indigo-100 transition-colors text-xs">
                  Thanh toán QR
                </button>
                <button v-if="req.status === 'PENDING'" @click="rejectRequest(req.id)" class="px-4 py-2 bg-rose-50 text-rose-600 dark:bg-rose-500/10 dark:text-rose-400 rounded-xl font-semibold hover:bg-rose-100 transition-colors text-xs">
                  Từ chối
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- QR Modal -->
    <div v-if="showQRModal && selectedRequest" class="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/60 backdrop-blur-sm p-4">
      <div class="bg-white dark:bg-slate-900 rounded-3xl shadow-2xl w-full max-w-md overflow-hidden animate-in fade-in zoom-in-95 duration-200">
        <div class="px-6 py-5 border-b border-slate-100 dark:border-slate-800 flex justify-between items-center">
          <h3 class="font-bold text-slate-800 dark:text-white">Thanh toán Hoa Hồng</h3>
          <button @click="showQRModal = false" class="text-slate-400 hover:text-slate-600 dark:hover:text-slate-300 transition-colors">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path></svg>
          </button>
        </div>
        
        <div class="p-6">
          <div class="bg-slate-50 dark:bg-slate-800 rounded-2xl p-4 mb-6 flex flex-col items-center justify-center">
            <img :src="getQRUrl(selectedRequest)" alt="VietQR" class="w-64 h-64 rounded-xl shadow-sm mb-4" />
            <div class="text-center">
              <div class="text-sm text-slate-500">Người nhận</div>
              <div class="font-bold text-slate-800 dark:text-white text-lg">{{ selectedRequest.bankAccountName }}</div>
              <div class="text-sm font-mono text-indigo-600 dark:text-indigo-400 font-bold">{{ selectedRequest.bankName }} - {{ selectedRequest.bankAccountNumber }}</div>
              <div class="mt-2 text-2xl font-black text-amber-500">{{ Number(selectedRequest.amount).toLocaleString() }} đ</div>
            </div>
          </div>
          
          <div class="bg-amber-50 dark:bg-amber-500/10 text-amber-600 text-xs p-3 rounded-xl mb-6 border border-amber-200 dark:border-amber-500/20">
            <span class="font-bold">Lưu ý:</span> Bạn cần dùng ứng dụng ngân hàng quét mã QR trên để chuyển khoản. Sau khi chuyển tiền thành công, hãy bấm "Đã thanh toán" bên dưới.
          </div>
          
          <button @click="approveRequest(selectedRequest.id)" class="w-full h-12 bg-emerald-500 hover:bg-emerald-600 text-white font-bold rounded-xl transition-colors flex items-center justify-center gap-2">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path></svg>
            Xác nhận Đã Thanh Toán & Duyệt
          </button>
        </div>
      </div>
    </div>

  </div>
</template>
