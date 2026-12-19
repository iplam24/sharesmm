<script setup lang="ts">
import { onMounted } from 'vue'
import { useOrders } from '../composables/useOrders'
import Swal from 'sweetalert2'

const { orders, loading, error, fetchHistory, cancelOrder, pageSize } = useOrders()

const handleCancel = async (orderId: number) => {
  const result = await Swal.fire({
    title: 'Xác nhận hủy đơn',
    text: 'Hệ thống hoàn 80% số tiền còn lại và trừ 20% phí.',
    icon: 'warning',
    showCancelButton: true,
    confirmButtonColor: '#ef4444',
    cancelButtonColor: '#94a3b8',
    confirmButtonText: 'Đồng ý hủy',
    cancelButtonText: 'Đóng'
  })

  if (!result.isConfirmed) return

  try {
    const response = await cancelOrder(orderId)
    if (response.success) {
      await Swal.fire('Đã hủy', `Hoàn trả ${Number(response.refunded).toLocaleString()} VND vào ví.`, 'success')
      await fetchHistory(orders.value.number, pageSize.value)
    }
  } catch (err: any) {
    await Swal.fire('Thất bại', err.response?.data?.error || 'Không thể hủy đơn này.', 'error')
  }
}

const getStatusClass = (status: string) => {
  const normalized = status.toLowerCase()
  if (normalized === 'completed') return 'bg-emerald-100 text-emerald-700 dark:bg-emerald-500/20 dark:text-emerald-400'
  if (normalized === 'processing' || normalized === 'in progress') return 'bg-blue-100 text-blue-700 dark:bg-blue-500/20 dark:text-blue-400'
  if (normalized === 'pending') return 'bg-amber-100 text-amber-700 dark:bg-amber-500/20 dark:text-amber-400'
  if (normalized === 'canceled' || normalized === 'refunded') return 'bg-red-100 text-red-700 dark:bg-red-500/20 dark:text-red-400'
  if (normalized === 'partial') return 'bg-orange-100 text-orange-700 dark:bg-orange-500/20 dark:text-orange-400'
  return 'bg-slate-100 text-slate-700 dark:bg-slate-800 dark:text-slate-300'
}

const canCancel = (status: string) => {
  const normalized = status.toLowerCase()
  return normalized === 'pending' || normalized === 'in progress'
}

const goNext = () => {
  if (orders.value.number >= orders.value.totalPages - 1) return
  fetchHistory(orders.value.number + 1, pageSize.value)
}

const goPrev = () => {
  if (orders.value.number <= 0) return
  fetchHistory(orders.value.number - 1, pageSize.value)
}

onMounted(() => {
  fetchHistory(0, pageSize.value)
})
</script>

<template>
  <div class="space-y-4">
    <div class="rounded-3xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-5 md:p-6 flex flex-wrap gap-3 items-center justify-between shadow-sm transition-all">
      <div>
        <h3 class="text-xl font-bold text-slate-900 dark:text-white">Lịch sử đơn hàng</h3>
        <p class="text-sm text-slate-500 dark:text-slate-400 mt-1">Theo dõi trạng thái và hủy đơn cho các đơn đang chờ/chạy.</p>
      </div>
      <div class="flex items-center gap-2">
        <label class="text-sm text-slate-600 dark:text-slate-400">Mỗi trang</label>
        <select
          v-model.number="pageSize"
          class="h-10 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 px-3 text-slate-800 dark:text-slate-200 outline-none focus:ring-2 focus:ring-blue-500 transition-all"
          @change="fetchHistory(0, pageSize)"
        >
          <option :value="10">10</option>
          <option :value="20">20</option>
          <option :value="50">50</option>
        </select>
      </div>
    </div>

    <div v-if="error" class="rounded-2xl border border-red-200 bg-red-50 text-red-700 dark:bg-red-500/10 dark:border-red-500/20 dark:text-red-400 p-4 text-sm">{{ error }}</div>

    <div class="rounded-3xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 overflow-hidden shadow-sm transition-all">
      <div v-if="loading" class="p-10 flex flex-col items-center gap-3 text-slate-500 dark:text-slate-400">
        <div class="h-8 w-8 rounded-full border-2 border-slate-300 dark:border-slate-600 border-t-blue-600 dark:border-t-blue-500 animate-spin"></div>
        Đang tải dữ liệu...
      </div>

      <div v-else-if="orders.content.length === 0" class="p-10 text-center text-slate-500 dark:text-slate-400">Bạn chưa có đơn hàng nào.</div>

      <template v-else>
        <div class="hidden md:block overflow-x-auto">
          <table class="w-full text-sm">
            <thead>
              <tr class="bg-slate-50 dark:bg-slate-800/50 text-slate-600 dark:text-slate-400 border-b border-slate-200 dark:border-slate-800">
                <th class="p-4 text-left font-semibold">Mã đơn</th>
                <th class="p-4 text-left font-semibold">Dịch vụ</th>
                <th class="p-4 text-left">Số lượng</th>
                <th class="p-4 text-left">Chi phí</th>
                <th class="p-4 text-left">Trạng thái</th>
                <th class="p-4 text-left">Tạo lúc</th>
                <th class="p-4 text-left">Tác vụ</th>
              </tr>
            </thead>
            <tbody>
              <tr
                v-for="order in orders.content"
                :key="order.id"
                class="border-b border-slate-100 dark:border-slate-800 hover:bg-slate-50 dark:hover:bg-slate-800/50 transition-colors"
              >
                <td class="p-4 font-semibold text-slate-800 dark:text-slate-200">#{{ order.id }}</td>
                <td class="p-4 min-w-[260px]">
                  <div class="font-semibold text-slate-900 dark:text-slate-100">{{ order.service.name }}</div>
                  <a :href="order.link" target="_blank" class="text-blue-600 dark:text-blue-400 hover:underline block truncate">{{ order.link }}</a>
                </td>
                <td class="p-4 dark:text-slate-300">{{ Number(order.quantity).toLocaleString() }}</td>
                <td class="p-4 font-semibold text-slate-900 dark:text-slate-200">{{ Number(order.chargeAmount).toLocaleString() }} VND</td>
                <td class="p-4">
                  <span :class="['inline-flex px-2.5 py-1 rounded-full text-xs font-semibold', getStatusClass(order.status)]">
                    {{ order.status }}
                  </span>
                  <div v-if="order.remains > 0" class="text-xs text-slate-500 dark:text-slate-400 mt-1">Còn lại: {{ order.remains }}</div>
                </td>
                <td class="p-4 text-slate-500 dark:text-slate-400">{{ new Date(order.createdAt).toLocaleString('vi-VN') }}</td>
                <td class="p-4">
                  <button
                    v-if="canCancel(order.status)"
                    @click="handleCancel(order.id)"
                    class="h-9 px-3 rounded-lg bg-red-50 text-red-700 hover:bg-red-100 dark:bg-red-500/10 dark:text-red-400 dark:hover:bg-red-500/20 text-xs font-semibold transition-colors"
                  >
                    Hủy đơn
                  </button>
                  <span v-else class="text-xs text-slate-400 dark:text-slate-500">-</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div class="md:hidden p-4 space-y-3">
          <article
            v-for="order in orders.content"
            :key="order.id"
            class="rounded-2xl border border-slate-200 dark:border-slate-800 p-4 space-y-2 dark:bg-slate-800/50"
          >
            <div class="flex items-center justify-between gap-3">
              <div class="font-semibold text-slate-900 dark:text-slate-100">#{{ order.id }}</div>
              <span :class="['inline-flex px-2.5 py-1 rounded-full text-xs font-semibold', getStatusClass(order.status)]">
                {{ order.status }}
              </span>
            </div>
            <div class="text-sm font-semibold text-slate-900 dark:text-slate-100 leading-snug">{{ order.service.name }}</div>
            <a :href="order.link" target="_blank" class="text-sm text-blue-600 dark:text-blue-400 hover:underline block break-all">{{ order.link }}</a>
            <div class="text-sm text-slate-600 dark:text-slate-400">
              Số lượng: <span class="font-semibold text-slate-900 dark:text-slate-200">{{ Number(order.quantity).toLocaleString() }}</span>
            </div>
            <div class="text-sm text-slate-600 dark:text-slate-400">
              Chi phí: <span class="font-semibold text-slate-900 dark:text-slate-200">{{ Number(order.chargeAmount).toLocaleString() }} VND</span>
            </div>
            <div class="text-xs text-slate-500 dark:text-slate-400">{{ new Date(order.createdAt).toLocaleString('vi-VN') }}</div>
            <button
              v-if="canCancel(order.status)"
              @click="handleCancel(order.id)"
              class="mt-1 h-10 w-full rounded-xl bg-red-50 text-red-700 dark:bg-red-500/10 dark:text-red-400 hover:bg-red-100 dark:hover:bg-red-500/20 font-semibold text-sm transition-colors"
            >
              Hủy đơn
            </button>
          </article>
        </div>

        <div class="p-4 border-t border-slate-100 dark:border-slate-800 flex items-center justify-between">
          <span class="text-sm text-slate-500 dark:text-slate-400">Trang {{ orders.number + 1 }} / {{ orders.totalPages || 1 }}</span>
          <div class="flex items-center gap-2">
            <button
              @click="goPrev"
              :disabled="orders.number === 0"
              class="h-10 px-4 rounded-xl border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-800 dark:text-slate-200 disabled:opacity-40 hover:bg-slate-50 dark:hover:bg-slate-700 transition-colors"
            >
              Trước
            </button>
            <button
              @click="goNext"
              :disabled="orders.number >= orders.totalPages - 1 || orders.totalPages === 0"
              class="h-10 px-4 rounded-xl border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-800 dark:text-slate-200 disabled:opacity-40 hover:bg-slate-50 dark:hover:bg-slate-700 transition-colors"
            >
              Sau
            </button>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>
