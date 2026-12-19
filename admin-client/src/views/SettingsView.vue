<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useConfigs } from '../composables/useConfigs'
import Swal from 'sweetalert2'

const { configs, loading, fetchConfigs, updateConfigs } = useConfigs()
const activeTab = ref('general')

const save = async () => {
  try {
    await updateConfigs(configs.value)
    Swal.fire({ title: 'Đã lưu!', text: 'Cài đặt đã được cập nhật', icon: 'success', toast: true, position: 'top-end', showConfirmButton: false, timer: 1500, customClass: { popup: 'colored-toast' } })
  } catch (err) {
    Swal.fire('Lỗi', 'Không thể lưu cài đặt', 'error')
  }
}

const tabs = [
  { id: 'general', name: 'Cấu Hình Chung', icon: 'M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z', iconPath2: 'M15 12a3 3 0 11-6 0 3 3 0 016 0z' },
  { id: 'system', name: 'Hệ Thống & Giao Diện', icon: 'M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z', iconPath2: 'M15 12a3 3 0 11-6 0 3 3 0 016 0z' },
  { id: 'contact', name: 'Liên Hệ', icon: 'M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z' },
  { id: 'seo', name: 'SEO & Meta', icon: 'M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z' },
  { id: 'financial', name: 'Tài Chính', icon: 'M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z' },
  { id: 'promos', name: 'Khuyến Mãi & Thông Báo', icon: 'M11 4a2 2 0 114 0v1a1 1 0 001 1h3a1 1 0 011 1v3a1 1 0 01-1 1h-1a2 2 0 100 4h1a1 1 0 011 1v3a1 1 0 01-1 1h-3a1 1 0 01-1-1v-1a2 2 0 10-4 0v1a1 1 0 01-1 1H7a1 1 0 01-1-1v-3a1 1 0 00-1-1H4a2 2 0 110-4h1a1 1 0 001-1V7a1 1 0 011-1h3a1 1 0 001-1V4z' },
  { id: 'payments', name: 'Cổng Thanh Toán', icon: 'M3 10h18M7 15h1m4 0h1m-7 4h12a3 3 0 003-3V8a3 3 0 00-3-3H6a3 3 0 00-3 3v8a3 3 0 003 3z' },
  { id: 'affiliate', name: 'Hoa Hồng Đại Lý', icon: 'M17 9V7a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2m2 4h10a2 2 0 002-2v-6a2 2 0 00-2-2H9a2 2 0 00-2 2v6a2 2 0 002 2zm7-5a2 2 0 11-4 0 2 2 0 014 0z' },
  { id: 'notifications', name: 'Thông Báo & Email', icon: 'M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9' },
  { id: 'github', name: 'Tài Khoản GitHub', icon: 'M12 2C6.477 2 2 6.477 2 12c0 4.42 2.865 8.166 6.839 9.489.5.092.682-.217.682-.482 0-.237-.008-.866-.013-1.7-2.782.604-3.369-1.34-3.369-1.34-.454-1.156-1.11-1.464-1.11-1.464-.908-.62.069-.608.069-.608 1.003.07 1.531 1.03 1.531 1.03.892 1.529 2.341 1.087 2.91.831.092-.646.35-1.086.636-1.336-2.22-.253-4.555-1.11-4.555-4.943 0-1.091.39-1.984 1.029-2.683-.103-.253-.446-1.27.098-2.647 0 0 .84-.269 2.75 1.025A9.578 9.578 0 0112 6.836c.85.004 1.705.114 2.504.336 1.909-1.294 2.747-1.025 2.747-1.025.546 1.379.203 2.394.1 2.647.64.699 1.028 1.592 1.028 2.683 0 3.842-2.339 4.687-4.566 4.935.359.309.678.919.678 1.852 0 1.336-.012 2.415-.012 2.743 0 .267.18.578.688.48C19.138 20.161 22 16.416 22 12c0-5.523-4.477-10-10-10z' },
  { id: 'integrations', name: 'Tích Hợp Script', icon: 'M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4' }
]

onMounted(() => {
  fetchConfigs()
})
</script>

<template>
  <div class="bg-[#030712] text-slate-300 min-h-[calc(100vh-8rem)] rounded-[2rem] p-6 lg:p-10 shadow-[0_0_50px_rgba(0,0,0,0.5)] relative overflow-hidden -mt-2 lg:-mt-4 border border-white/5">
    <!-- Dark Luxury Ambient Light -->
    <div class="absolute top-0 right-0 w-[500px] h-[500px] bg-indigo-600/10 rounded-full blur-[150px] pointer-events-none mix-blend-screen"></div>
    <div class="absolute bottom-0 left-0 w-[400px] h-[400px] bg-purple-600/10 rounded-full blur-[150px] pointer-events-none mix-blend-screen"></div>

    <div class="relative z-10 w-full max-w-5xl mx-auto space-y-8">
      
      <!-- Header -->
      <div class="flex flex-col md:flex-row justify-between md:items-end gap-4 mb-8">
        <div>
          <h2 class="text-3xl md:text-4xl font-black text-white tracking-tight mb-2 flex items-center gap-3">
            <span class="p-2 bg-indigo-500/20 text-indigo-400 rounded-xl">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-8 w-8" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" /><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /></svg>
            </span>
            Cài Đặt Hệ Thống
          </h2>
          <p class="text-slate-400 text-lg">Quản lý toàn bộ cấu hình lõi của website.</p>
        </div>
      </div>

      <div class="flex flex-col lg:flex-row gap-8">
        
        <!-- Sidebar Tabs -->
        <div class="lg:w-64 flex-shrink-0">
          <nav class="flex flex-row lg:flex-col gap-2 overflow-x-auto pb-4 lg:pb-0 custom-scrollbar">
            <button 
              v-for="tab in tabs" :key="tab.id"
              @click="activeTab = tab.id"
              :class="[
                'flex items-center gap-3 px-4 py-3.5 rounded-2xl transition-all duration-300 font-bold whitespace-nowrap',
                activeTab === tab.id 
                  ? 'bg-indigo-500/20 text-indigo-400 border border-indigo-500/30 shadow-[0_0_20px_rgba(99,102,241,0.15)]' 
                  : 'bg-white/5 text-slate-400 hover:bg-white/10 hover:text-white border border-transparent'
              ]"
            >
              <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="tab.icon" />
                <path v-if="tab.iconPath2" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="tab.iconPath2" />
              </svg>
              {{ tab.name }}
            </button>
          </nav>
        </div>

        <!-- Form Content -->
        <div class="flex-1 bg-white/[0.02] border border-white/5 rounded-[2rem] p-6 md:p-10 backdrop-blur-xl relative">
          <form @submit.prevent="save" class="space-y-8 relative z-10">
            
            <!-- GENERAL SETTINGS -->
            <div v-show="activeTab === 'general'" class="space-y-6 animate-fade-in">
              <h3 class="text-2xl font-bold text-white mb-6 border-b border-white/10 pb-4">Cấu Hình Chung</h3>
              
              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Tên Website</label>
                <input v-model="configs.SITE_NAME" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 outline-none transition-all text-white placeholder-slate-600 font-medium" placeholder="Ví dụ: SMM Panel VIP">
              </div>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div class="space-y-2">
                  <label class="block text-sm font-bold text-slate-400">Logo URL</label>
                  <input v-model="configs.SITE_LOGO" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium" placeholder="https://example.com/logo.png">
                </div>
                <div class="space-y-2">
                  <label class="block text-sm font-bold text-slate-400">Favicon URL</label>
                  <input v-model="configs.SITE_FAVICON" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium" placeholder="https://example.com/favicon.ico">
                </div>
              </div>
              
              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Ký hiệu tiền tệ</label>
                <input v-model="configs.CURRENCY_SYMBOL" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium" placeholder="₫ hoặc $ hoặc VNĐ">
              </div>
            </div>

            <!-- CONTACT SETTINGS -->
            <div v-show="activeTab === 'contact'" class="space-y-6 animate-fade-in">
              <h3 class="text-2xl font-bold text-white mb-6 border-b border-white/10 pb-4">Thông Tin Liên Hệ</h3>
              
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div class="space-y-2">
                  <label class="block text-sm font-bold text-slate-400">Email Hỗ Trợ</label>
                  <input v-model="configs.CONTACT_EMAIL" type="email" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium" placeholder="support@domain.com">
                </div>
                <div class="space-y-2">
                  <label class="block text-sm font-bold text-slate-400">Số Điện Thoại</label>
                  <input v-model="configs.CONTACT_PHONE" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium" placeholder="0123456789">
                </div>
              </div>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div class="space-y-2">
                  <label class="block text-sm font-bold text-slate-400">Facebook Link</label>
                  <input v-model="configs.CONTACT_FACEBOOK" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium" placeholder="https://facebook.com/...">
                </div>

                <div class="space-y-2">
                  <label class="block text-sm font-bold text-slate-400">Telegram Link</label>
                  <input v-model="configs.CONTACT_TELEGRAM" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium" placeholder="https://t.me/...">
                </div>
              </div>

              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Zalo Link</label>
                <input v-model="configs.CONTACT_ZALO" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium" placeholder="https://zalo.me/...">
              </div>
            </div>

            <!-- SEO SETTINGS -->
            <div v-show="activeTab === 'seo'" class="space-y-6 animate-fade-in">
              <h3 class="text-2xl font-bold text-white mb-6 border-b border-white/10 pb-4">SEO & Thẻ Meta</h3>
              
              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Tiêu Đề Trang (Meta Title)</label>
                <input v-model="configs.SEO_TITLE" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium">
              </div>

              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Mô Tả (Meta Description)</label>
                <textarea v-model="configs.SEO_DESCRIPTION" rows="3" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium resize-none"></textarea>
              </div>

              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Từ Khóa (Meta Keywords)</label>
                <input v-model="configs.SEO_KEYWORDS" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium" placeholder="smm panel, buff like, ...">
              </div>
            </div>

            <!-- FINANCIAL SETTINGS -->
            <div v-show="activeTab === 'financial'" class="space-y-6 animate-fade-in">
              <h3 class="text-2xl font-bold text-white mb-6 border-b border-white/10 pb-4">Cấu Hình Tài Chính</h3>
              
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <!-- USD Rate -->
                <div class="space-y-2">
                  <label class="block text-sm font-bold text-emerald-400">Tỷ giá USD sang VND</label>
                  <div class="relative group">
                    <span class="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500 font-bold">$</span>
                    <input v-model="configs.USD_TO_VND_RATE" type="number" class="w-full pl-10 pr-14 py-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none transition-all font-bold text-white text-lg" required>
                    <span class="absolute right-4 top-1/2 -translate-y-1/2 text-slate-500 font-bold">VNĐ</span>
                  </div>
                  <p class="text-xs text-slate-500 mt-2">Dùng để quy đổi giá từ nguồn (USD) sang VNĐ.</p>
                </div>

                <!-- Profit -->
                <div class="space-y-2">
                  <label class="block text-sm font-bold text-emerald-400">Tỷ lệ Lợi Nhuận (%)</label>
                  <div class="relative group">
                    <input v-model="configs.PROFIT_PERCENTAGE" type="number" step="0.1" class="w-full pr-12 pl-4 py-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none transition-all font-bold text-white text-lg" required>
                    <span class="absolute right-4 top-1/2 -translate-y-1/2 text-slate-500 font-bold">%</span>
                  </div>
                  <p class="text-xs text-slate-500 mt-2">Áp dụng khi đồng bộ dịch vụ mới.</p>
                </div>
              </div>
            </div>

            <!-- SYSTEM & THEME SETTINGS -->
            <div v-show="activeTab === 'system'" class="space-y-6 animate-fade-in">
              <h3 class="text-2xl font-bold text-white mb-6 border-b border-white/10 pb-4">Hệ Thống & Giao Diện</h3>
              
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <!-- Maintenance Mode -->
                <div class="space-y-2 p-6 bg-black/20 rounded-2xl border border-white/10 flex flex-col justify-between">
                  <div>
                    <label class="block text-lg font-bold text-rose-400 mb-2">Chế Độ Bảo Trì</label>
                    <p class="text-sm text-slate-500 mb-4">Khi bật, tất cả người dùng sẽ thấy trang bảo trì. Chỉ Admin mới có thể truy cập.</p>
                  </div>
                  <select v-model="configs.MAINTENANCE_MODE" class="w-full p-4 bg-white/5 border border-white/10 rounded-xl focus:ring-2 focus:ring-rose-500 outline-none transition-all text-white font-bold">
                    <option value="false" class="bg-[#0b1120]">Tắt (Hoạt động bình thường)</option>
                    <option value="true" class="bg-[#0b1120]">Bật (Đang bảo trì)</option>
                  </select>
                </div>

                <!-- Registration -->
                <div class="space-y-2 p-6 bg-black/20 rounded-2xl border border-white/10 flex flex-col justify-between">
                  <div>
                    <label class="block text-lg font-bold text-indigo-400 mb-2">Cho Phép Đăng Ký</label>
                    <p class="text-sm text-slate-500 mb-4">Kiểm soát việc người dùng mới có thể tạo tài khoản hay không.</p>
                  </div>
                  <select v-model="configs.ALLOW_REGISTRATION" class="w-full p-4 bg-white/5 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-bold">
                    <option value="true" class="bg-[#0b1120]">Mở (Cho phép đăng ký)</option>
                    <option value="false" class="bg-[#0b1120]">Đóng (Không cho đăng ký)</option>
                  </select>
                </div>

                <!-- CAPTCHA -->
                <div class="space-y-2 p-6 bg-black/20 rounded-2xl border border-white/10 flex flex-col justify-between md:col-span-2 lg:col-span-1">
                  <div>
                    <label class="block text-lg font-bold text-amber-400 mb-2">Bật Captcha (Chống Bot)</label>
                    <p class="text-sm text-slate-500 mb-4">Yêu cầu người dùng giải toán trước khi Đăng nhập hoặc Đăng ký.</p>
                  </div>
                  <select v-model="configs.ENABLE_CAPTCHA" class="w-full p-4 bg-white/5 border border-white/10 rounded-xl focus:ring-2 focus:ring-amber-500 outline-none transition-all text-white font-bold">
                    <option value="true" class="bg-[#0b1120]">Bật (Bảo mật cao)</option>
                    <option value="false" class="bg-[#0b1120]">Tắt (Tiện lợi)</option>
                  </select>
                </div>
              </div>

              <!-- Theme Color -->
              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Màu Chủ Đạo (Theme Primary Color)</label>
                <div class="flex items-center gap-4">
                  <input v-model="configs.THEME_COLOR" type="color" class="w-14 h-14 rounded-xl cursor-pointer bg-black/20 border border-white/10">
                  <input v-model="configs.THEME_COLOR" type="text" class="flex-1 p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium uppercase" placeholder="#0EA5E9">
                </div>
                <p class="text-xs text-slate-500">Màu sắc này sẽ áp dụng cho tất cả nút bấm và hiệu ứng viền trên trang Client.</p>
              </div>
            </div>

            <!-- AFFILIATE SETTINGS -->
            <div v-show="activeTab === 'affiliate'" class="space-y-6 animate-fade-in">
              <h3 class="text-2xl font-bold text-white mb-6 border-b border-white/10 pb-4">Cấu Hình Hoa Hồng Đại Lý</h3>
              
              <div class="space-y-2">
                <label class="block text-sm font-bold text-emerald-400">Các bậc hoa hồng (JSON)</label>
                <textarea v-model="configs.AFFILIATE_TIERS" rows="6" class="w-full p-4 bg-black/20 border border-emerald-500/20 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none transition-all font-mono text-slate-300 text-sm leading-relaxed" placeholder='[{"min":100,"pct":10},{"min":25,"pct":7},{"min":5,"pct":5},{"min":0,"pct":2}]'></textarea>
                <div class="text-xs text-slate-500 mt-2 p-4 bg-white/5 rounded-xl border border-white/10 space-y-2">
                  <p><strong class="text-emerald-400">Hướng dẫn:</strong> Đây là mảng JSON cấu hình các mốc hoa hồng.</p>
                  <ul class="list-disc pl-4 space-y-1">
                    <li><code class="text-indigo-400">min</code>: Số bạn bè đã mời thành công (mốc đạt được)</li>
                    <li><code class="text-indigo-400">pct</code>: Phần trăm hoa hồng tương ứng (vd: 10 là 10%)</li>
                  </ul>
                  <p class="text-amber-500">Lưu ý: Mảng phải đúng chuẩn định dạng JSON ngoặc vuông và ngoặc nhọn. Không thừa dấu phẩy ở cuối.</p>
                </div>
              </div>
            </div>

            <!-- PROMOS & BANNERS -->
            <div v-show="activeTab === 'promos'" class="space-y-6 animate-fade-in">
              <h3 class="text-2xl font-bold text-white mb-6 border-b border-white/10 pb-4">Khuyến Mãi & Thông Báo</h3>
              
              <div class="space-y-2">
                <label class="block text-sm font-bold text-emerald-400">Khuyến Mãi Nạp Chung (%)</label>
                <div class="relative group">
                  <input v-model="configs.GLOBAL_DEPOSIT_BONUS" type="number" class="w-full pr-12 pl-4 py-4 bg-black/20 border border-emerald-500/20 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none transition-all font-bold text-white text-lg" placeholder="0">
                  <span class="absolute right-4 top-1/2 -translate-y-1/2 text-slate-500 font-bold">%</span>
                </div>
                <p class="text-xs text-emerald-500/80 mt-2">Áp dụng cho tất cả người dùng khi nạp tiền. Bạn có thể set khuyến mãi riêng cho từng người trong trang Quản lý Người Dùng.</p>
              </div>

              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Chữ Chạy Ngang (Marquee Banner)</label>
                <input v-model="configs.MARQUEE_TEXT" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-fuchsia-500 outline-none transition-all text-white font-medium" placeholder="Nhập nội dung banner chạy ngang trên đỉnh web...">
                <p class="text-xs text-slate-500">Bỏ trống nếu muốn ẩn banner.</p>
              </div>

              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Thông Báo Popup Đăng Nhập (Hỗ trợ HTML)</label>
                <textarea v-model="configs.POPUP_CONTENT" rows="5" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-fuchsia-500 outline-none transition-all text-white font-medium" placeholder="Nội dung hiển thị lên 1 bảng Popup khi khách đăng nhập thành công..."></textarea>
                <p class="text-xs text-slate-500">Hỗ trợ mã HTML cơ bản (br, b, i, a). Bỏ trống để tắt.</p>
              </div>

              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Thông báo GHIM Trang Chủ (Hỗ trợ HTML)</label>
                <textarea v-model="configs.HOME_NOTICE_PINNED" rows="5" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-fuchsia-500 outline-none transition-all text-white font-medium" placeholder="Nội dung hiển thị ở mục Thông báo GHIM trên trang chủ..."></textarea>
                <p class="text-xs text-slate-500">Hỗ trợ mã HTML. Nếu để trống, sẽ hiển thị thông báo mặc định của hệ thống.</p>
              </div>

              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Thông báo Gần Đây Trang Chủ (Hỗ trợ HTML)</label>
                <textarea v-model="configs.HOME_NOTICE_RECENT" rows="5" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-fuchsia-500 outline-none transition-all text-white font-medium" placeholder="Nội dung hiển thị ở mục Thông báo gần đây trên trang chủ..."></textarea>
                <p class="text-xs text-slate-500">Hỗ trợ mã HTML. Nếu để trống, sẽ hiển thị thông báo mặc định của hệ thống.</p>
              </div>
            </div>

            <!-- PAYMENTS -->
            <div v-show="activeTab === 'payments'" class="space-y-6 animate-fade-in">
              <h3 class="text-2xl font-bold text-white mb-6 border-b border-white/10 pb-4">Cổng Thanh Toán (PayOS)</h3>
              <p class="text-sm text-slate-400 mb-6">Bạn có thể lấy các thông tin này từ trang quản lý của PayOS (my.payos.vn).</p>

              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Client ID</label>
                <input v-model="configs.PAYOS_CLIENT_ID" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-mono" placeholder="Nhập Client ID...">
              </div>

              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">API Key</label>
                <input v-model="configs.PAYOS_API_KEY" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-mono" placeholder="Nhập API Key...">
              </div>

              <div class="space-y-2">
                <label class="block text-sm font-bold text-slate-400">Checksum Key</label>
                <input v-model="configs.PAYOS_CHECKSUM_KEY" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-mono" placeholder="Nhập Checksum Key...">
                <p class="text-xs text-slate-500">Dùng để xác thực Webhook tự động cộng tiền. Không để lộ key này.</p>
              </div>
            </div>

            <!-- NOTIFICATIONS & EMAIL -->
            <div v-show="activeTab === 'notifications'" class="space-y-8 animate-fade-in">
              <div>
                <h3 class="text-2xl font-bold text-white mb-6 border-b border-white/10 pb-4">Cấu Hình Gửi Mail (SMTP)</h3>
                <p class="text-sm text-slate-400 mb-6">Sử dụng để gửi OTP khôi phục mật khẩu. Dùng App Password của Gmail.</p>

                <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
                  <div class="space-y-2">
                    <label class="block text-sm font-bold text-slate-400">SMTP Host</label>
                    <input v-model="configs.SMTP_HOST" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-mono" placeholder="smtp.gmail.com">
                  </div>
                  <div class="space-y-2">
                    <label class="block text-sm font-bold text-slate-400">SMTP Port</label>
                    <input v-model="configs.SMTP_PORT" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-mono" placeholder="587">
                  </div>
                </div>

                <div class="space-y-2 mb-6">
                  <label class="block text-sm font-bold text-slate-400">Email Gửi (Gmail)</label>
                  <input v-model="configs.SMTP_USERNAME" type="email" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-mono" placeholder="emailcuaban@gmail.com">
                </div>

                <div class="space-y-2">
                  <label class="block text-sm font-bold text-slate-400">Mật khẩu ứng dụng (App Password)</label>
                  <input v-model="configs.SMTP_PASSWORD" type="password" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-mono" placeholder="xxxx xxxx xxxx xxxx">
                </div>
              </div>

              <div>
                <h3 class="text-2xl font-bold text-white mb-6 border-b border-white/10 pb-4">Thông Báo Telegram (Admin)</h3>
                <p class="text-sm text-slate-400 mb-6">Hệ thống sẽ gửi thông báo qua Bot Telegram khi có Đăng ký mới, Nạp tiền, hoặc Mua đơn hàng > 10.000đ.</p>

                <div class="space-y-2 mb-6">
                  <label class="block text-sm font-bold text-slate-400">Bot Token</label>
                  <input v-model="configs.TELEGRAM_BOT_TOKEN" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-mono" placeholder="123456789:ABCdefGHIjklMNOpqrSTUvwxyz">
                </div>

                <div class="space-y-2">
                  <label class="block text-sm font-bold text-slate-400">Chat ID</label>
                  <input v-model="configs.TELEGRAM_CHAT_ID" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-mono" placeholder="-100123456789">
                </div>
              </div>
            </div>

            <!-- GITHUB OAUTH SETTINGS -->
            <div v-show="activeTab === 'github'" class="space-y-6 animate-fade-in">
              <h3 class="text-2xl font-bold text-white mb-6 border-b border-white/10 pb-4">Tài Khoản GitHub OAuth2</h3>
              
              <div class="grid grid-cols-1 gap-6">
                <div class="space-y-2">
                  <label class="block text-sm font-bold text-slate-400">GitHub Client ID</label>
                  <input v-model="configs.GITHUB_CLIENT_ID" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium">
                </div>
                
                <div class="space-y-2">
                  <label class="block text-sm font-bold text-slate-400">GitHub Client Secret</label>
                  <input v-model="configs.GITHUB_CLIENT_SECRET" type="password" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium">
                </div>
                
                <div class="space-y-2">
                  <label class="block text-sm font-bold text-slate-400">Đường Dẫn Thành Công (Success URL)</label>
                  <input v-model="configs.GITHUB_SUCCESS_URL" type="text" class="w-full p-4 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none transition-all text-white font-medium" placeholder="http://localhost:5173/git-thanh-cong">
                </div>
              </div>
            </div>

            <!-- INTEGRATIONS -->
            <div v-show="activeTab === 'integrations'" class="space-y-6 animate-fade-in">
              <h3 class="text-2xl font-bold text-white mb-6 border-b border-white/10 pb-4">Tích Hợp Script & JS</h3>
              
              <div class="space-y-2">
                <label class="block text-sm font-bold text-amber-400 flex items-center gap-2">
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4" /></svg>
                  Custom Javascript / LiveChat / Google Analytics
                </label>
                <textarea v-model="configs.CUSTOM_JS" rows="8" class="w-full p-4 bg-black/40 border-2 border-white/10 rounded-xl focus:ring-2 focus:ring-amber-500 outline-none transition-all text-emerald-400 font-mono text-sm leading-relaxed" placeholder="<!-- Dán mã Google Analytics hoặc Tawk.to vào đây... -->"></textarea>
                <p class="text-xs text-slate-500">Mã này sẽ được chèn vào thẻ &lt;body&gt; của trang web Client.</p>
              </div>
            </div>

            <!-- Submit Button -->
            <div class="pt-8 mt-8 border-t border-white/10 flex justify-end">
              <button type="submit" :disabled="loading" class="group relative px-8 py-4 bg-indigo-600 hover:bg-indigo-500 text-white font-bold rounded-xl transition-all duration-300 shadow-[0_0_20px_rgba(79,70,229,0.4)] hover:shadow-[0_0_30px_rgba(79,70,229,0.6)] disabled:opacity-70 disabled:cursor-not-allowed flex items-center gap-3 w-full sm:w-auto justify-center overflow-hidden">
                <div class="absolute inset-0 bg-white/20 group-hover:translate-x-full -translate-x-full transition-transform duration-500 ease-out"></div>
                <div class="relative z-10 flex items-center gap-2">
                  <svg v-if="loading" class="animate-spin h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
                  <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd" /></svg>
                  <span class="tracking-wider">{{ loading ? 'ĐANG LƯU...' : 'LƯU TẤT CẢ CÀI ĐẶT' }}</span>
                </div>
              </button>
            </div>
            
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.3s ease-out forwards;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.custom-scrollbar::-webkit-scrollbar {
  height: 4px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 10px;
}
</style>
