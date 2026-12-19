<template>
  <div class="min-h-screen bg-slate-900 flex items-center justify-center p-4">
    <div class="max-w-md w-full bg-slate-800 rounded-2xl shadow-xl overflow-hidden border border-slate-700">
      <div class="p-8 text-center">
        <!-- Success Icon -->
        <div class="w-20 h-20 bg-green-500/10 rounded-full flex items-center justify-center mx-auto mb-6">
          <svg class="w-10 h-10 text-green-500" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
          </svg>
        </div>
        
        <h2 class="text-2xl font-bold text-white mb-4">Liên Kết GitHub Thành Công!</h2>
        <p class="text-slate-400 mb-8">
          Tài khoản GitHub của bạn đã được kết nối an toàn với hệ thống. Bạn có thể quay lại ứng dụng Desktop để tiếp tục, hoặc trở về Trang chủ.
        </p>

        <div class="space-y-3">
          <a href="vps-deploy://" class="block w-full py-3 px-4 bg-emerald-600 hover:bg-emerald-500 text-white font-medium rounded-xl transition-colors text-center shadow-[0_0_20px_rgba(16,185,129,0.3)]">
            Mở lại ứng dụng Tools
          </a>
          
          <button @click="closeWindow" class="w-full py-3 px-4 bg-slate-700 hover:bg-slate-600 text-white font-medium rounded-xl transition-colors">
            Đóng cửa sổ này
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const closeWindow = () => {
  window.close()
  alert("Nếu trình duyệt chặn đóng cửa sổ, vui lòng đóng tab này thủ công hoặc bấm nút 'Mở lại ứng dụng Tools'.");
}
</script>
