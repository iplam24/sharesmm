<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Swal from 'sweetalert2'
import { useTools } from '../composables/useTools'

const route = useRoute()
const router = useRouter()
const { fetchToolBySlug, buyTool, loading } = useTools()
const tool = ref<any>(null)

const fetchTool = async () => {
  try {
    tool.value = await fetchToolBySlug(route.params.slug as string)
  } catch (err: any) {
    Swal.fire('Lỗi', 'Không tìm thấy phần mềm này', 'error')
    router.push('/cong-cu')
  }
}

onMounted(() => {
  fetchTool()
})

const buyKey = async () => {
  if (!tool.value) return

  const confirm = await Swal.fire({
    title: 'Xác nhận mua Key?',
    html: `
      <div style="display:flex;flex-direction:column;gap:10px;text-align:left">
        <div style="border-radius:12px;background:#f1f5f9;padding:12px">
          <p style="font-size:13px;color:#64748b;margin:0 0 4px">Bạn đang mua bản quyền:</p>
          <p style="font-weight:700;font-size:15px;margin:0;word-break:break-word">${tool.value.name}</p>
        </div>
        <div style="border-radius:12px;background:#eef2ff;padding:12px;text-align:center">
          <p style="font-weight:700;color:#4f46e5;margin:0">⏱️ ${tool.value.defaultDurationDays} ngày</p>
        </div>
        <div style="border-radius:12px;background:#fdf2f8;padding:12px;text-align:center">
          <p style="font-weight:700;color:#c026d3;margin:0">💰 ${tool.value.price.toLocaleString('vi-VN')} VNĐ</p>
        </div>
      </div>
    `,
    showCancelButton: true,
    confirmButtonText: 'Mua Ngay',
    cancelButtonText: 'Hủy',
    buttonsStyling: false,
    customClass: {
      popup: '!rounded-3xl !p-5 sm:!p-6',
      title: '!text-xl sm:!text-2xl !font-extrabold',
      htmlContainer: '!m-0 !mt-4',
      actions: '!flex !flex-col sm:!flex-row !gap-3 !w-full !mt-5 !mb-0',
      confirmButton: '!w-full sm:!w-auto !min-h-[44px] !px-6 !rounded-xl !bg-indigo-600 hover:!bg-indigo-700 !text-white !font-bold !text-sm',
      cancelButton: '!w-full sm:!w-auto !min-h-[44px] !px-6 !rounded-xl !bg-slate-600 hover:!bg-slate-700 !text-white !font-bold !text-sm'
    }
  })

  if (confirm.isConfirmed) {
    try {
      const res = await buyTool(tool.value.id)
      const displayKey = res.key || res.licenseKey?.keyString || 'Không lấy được key'

      Swal.fire({
        title: 'Thành công!',
        html: `
          <div style="margin-top:12px">
            <p style="color:#64748b;margin-bottom:12px;font-size:14px">Key của bạn đã được tạo:</p>
            <div style="padding:14px;background:#eef2ff;border:1px solid #c7d2fe;border-radius:12px;word-break:break-all">
              <b style="font-size:18px;color:#4f46e5;font-family:monospace;letter-spacing:.05em">${displayKey}</b>
            </div>
          </div>
        `,
        icon: 'success'
      }).then(() => {
        router.push('/cong-cu?tab=my-keys')
      })
    } catch (err: any) {
      Swal.fire('Thất bại', err.message || 'Lỗi khi mua Key', 'error')
    }
  }
}
</script>

<template>
  <div class="relative pb-20">
    <!-- Ambient background -->
    <div class="absolute top-0 left-1/4 w-72 h-72 md:w-96 md:h-96 bg-indigo-500/5 dark:bg-indigo-500/10 rounded-full mix-blend-screen filter blur-[80px] pointer-events-none"></div>
    <div class="absolute bottom-0 right-1/4 w-72 h-72 md:w-96 md:h-96 bg-fuchsia-500/5 dark:bg-fuchsia-500/10 rounded-full mix-blend-screen filter blur-[80px] pointer-events-none"></div>

    <!-- Loading -->
    <div v-if="loading" class="flex justify-center items-center py-20">
      <div class="animate-spin rounded-full h-10 w-10 border-t-2 border-b-2 border-indigo-500"></div>
    </div>

    <!-- Content -->
    <div v-else-if="tool" class="relative z-10 space-y-5 px-1">

      <!-- Back button -->
      <button
        @click="router.push('/cong-cu')"
        class="flex items-center gap-2 text-slate-500 dark:text-slate-400 hover:text-slate-800 dark:hover:text-white transition-colors text-sm font-bold group"
      >
        <svg class="w-4 h-4 group-hover:-translate-x-1 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
        </svg>
        Quay lại Cửa hàng
      </button>

      <!-- Main card -->
      <div class="bg-white/80 dark:bg-slate-900/60 backdrop-blur-sm border border-slate-200 dark:border-slate-800 rounded-2xl overflow-hidden shadow-md p-4 sm:p-6 md:p-8">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-6 md:gap-10">

          <!-- Left: Image & Download -->
          <div class="flex flex-col gap-4">
            <div class="w-full aspect-[16/10] bg-slate-100 dark:bg-slate-950 rounded-xl border border-slate-200/60 dark:border-slate-800/80 overflow-hidden flex items-center justify-center relative group shadow-inner">
              <img
                v-if="tool.imageUrl"
                :src="tool.imageUrl"
                :alt="tool.name"
                class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
              />
              <div v-else class="w-full h-full bg-gradient-to-br from-blue-500/10 to-indigo-500/15 dark:from-blue-500/5 dark:to-indigo-500/10 flex items-center justify-center relative">
                <div class="absolute inset-0 opacity-10 bg-[radial-gradient(#8b5cf6_1px,transparent_1px)] [background-size:16px_16px]"></div>
                <div class="text-5xl group-hover:scale-110 transition-transform duration-500">🚀</div>
              </div>
            </div>

            <div>
              <h4 class="text-xs font-bold text-slate-500 dark:text-slate-400 uppercase tracking-wider mb-2">Tải về phần mềm</h4>
              <a
                v-if="tool.downloadUrl"
                :href="tool.downloadUrl"
                target="_blank"
                class="w-full py-3 bg-slate-50 dark:bg-slate-950 hover:bg-blue-50 dark:hover:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-xl flex items-center justify-center gap-2 text-slate-700 dark:text-slate-200 font-bold transition-all hover:border-blue-500/50 hover:text-blue-600 dark:hover:text-blue-400 text-sm shadow-sm"
              >
                <svg class="w-4 h-4 text-blue-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
                </svg>
                Download phiên bản mới nhất
              </a>
              <div
                v-else
                class="w-full py-3 bg-slate-50 dark:bg-slate-950/40 border border-slate-200/50 dark:border-slate-800 rounded-xl text-center text-slate-400 dark:text-slate-500 text-sm"
              >
                Admin chưa cập nhật link tải
              </div>
            </div>
          </div>

          <!-- Right: Details & Buy -->
          <div class="flex flex-col gap-5">
            <div class="flex flex-col gap-4">
              <h1 class="text-2xl sm:text-3xl font-extrabold text-slate-800 dark:text-white leading-tight">
                {{ tool.name }}
              </h1>

              <div class="flex flex-wrap gap-2">
                <span class="px-3 py-1 bg-blue-50 dark:bg-blue-500/10 border border-blue-100 dark:border-blue-500/20 text-blue-600 dark:text-blue-400 font-bold rounded-full text-xs">
                  ⏱️ {{ tool.defaultDurationDays }} ngày
                </span>
                <span class="px-3 py-1 bg-purple-50 dark:bg-purple-500/10 border border-purple-100 dark:border-purple-500/20 text-purple-600 dark:text-purple-400 font-bold rounded-full text-xs">
                  💻 Tối đa {{ tool.defaultMaxMachines }} thiết bị
                </span>
                <span class="px-3 py-1 bg-amber-50 dark:bg-amber-500/10 border border-amber-100 dark:border-amber-500/20 text-amber-600 dark:text-amber-400 font-bold rounded-full text-xs">
                  ⚙️ Phiên bản: {{ tool.version || '1.0.0' }}
                </span>
              </div>

              <div class="text-slate-600 dark:text-slate-300 text-sm md:text-base leading-relaxed whitespace-pre-line overflow-hidden break-words bg-slate-50/50 dark:bg-slate-950/20 p-4 rounded-xl border border-slate-200/50 dark:border-slate-800/30">
                {{ tool.description }}
              </div>
            </div>

            <!-- Buy panel -->
            <div class="mt-auto p-4 bg-slate-50 dark:bg-slate-950 border border-slate-200 dark:border-slate-800/80 rounded-xl shadow-inner">
              <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div>
                  <span class="block text-slate-400 dark:text-slate-500 text-[11px] font-bold uppercase tracking-wider mb-1">Giá bản quyền</span>
                  <div class="flex items-baseline gap-1">
                    <span class="text-2xl sm:text-3xl font-black text-slate-800 dark:text-white">
                      {{ Number(tool.price).toLocaleString('vi-VN') }}
                    </span>
                    <span class="text-blue-600 dark:text-indigo-400 font-bold text-sm">VNĐ</span>
                  </div>
                </div>

                <button
                  @click="buyKey"
                  class="w-full sm:w-auto min-h-[44px] px-5 bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-500 hover:to-indigo-500 text-white rounded-xl text-sm font-bold shadow-md shadow-blue-500/20 flex items-center justify-center gap-2 transition-all hover:scale-[1.02] active:scale-95 shrink-0"
                >
                  <svg class="w-4 h-4 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.2" d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z" />
                  </svg>
                  Mua bản quyền
                </button>
              </div>
            </div>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>