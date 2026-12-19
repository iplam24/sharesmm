<script setup lang="ts">
import { globalConfigs } from '../composables/usePublicConfigs'
</script>

<template>
  <div class="min-h-screen bg-slate-900 flex items-center justify-center p-4 relative overflow-hidden">
    <!-- Dark Luxury Ambient Light -->
    <div class="absolute top-0 right-0 w-[500px] h-[500px] bg-indigo-600/10 rounded-full blur-[150px] pointer-events-none mix-blend-screen"></div>
    <div class="absolute bottom-0 left-0 w-[400px] h-[400px] bg-purple-600/10 rounded-full blur-[150px] pointer-events-none mix-blend-screen"></div>

    <div class="max-w-lg w-full bg-white/[0.02] backdrop-blur-xl border border-white/5 rounded-3xl p-8 md:p-12 text-center relative z-10 shadow-2xl">
      <div class="w-24 h-24 bg-gradient-to-tr from-indigo-500/20 to-purple-500/20 rounded-full flex items-center justify-center mx-auto mb-6 border border-white/10 shadow-[0_0_30px_rgba(99,102,241,0.2)]">
        <span class="text-5xl">🛠️</span>
      </div>
      <h1 class="text-3xl font-black text-white mb-4 tracking-tight">{{ globalConfigs.SITE_NAME || 'SMM Panel' }} Đang Bảo Trì</h1>
      <p class="text-slate-400 text-lg mb-8 leading-relaxed">
        Hệ thống hiện đang được nâng cấp để mang lại trải nghiệm tốt nhất cho bạn. Vui lòng quay lại sau ít phút!
      </p>
      
      <div class="flex justify-center gap-4">
        <a :href="'tel:' + globalConfigs.CONTACT_PHONE" v-if="globalConfigs.CONTACT_PHONE" class="px-6 py-3 bg-[#10b981]/20 hover:bg-[#10b981]/30 text-[#10b981] font-bold rounded-xl transition-all border border-[#10b981]/30">Điện thoại</a>
        <a :href="'mailto:' + globalConfigs.CONTACT_EMAIL" v-if="globalConfigs.CONTACT_EMAIL" class="px-6 py-3 bg-[#f59e0b]/20 hover:bg-[#f59e0b]/30 text-[#f59e0b] font-bold rounded-xl transition-all border border-[#f59e0b]/30">Email</a>
        <a :href="globalConfigs.CONTACT_FACEBOOK || '#'" v-if="globalConfigs.CONTACT_FACEBOOK" class="px-6 py-3 bg-[#1877F2]/20 hover:bg-[#1877F2]/30 text-[#1877F2] font-bold rounded-xl transition-all border border-[#1877F2]/30">Facebook</a>
        <a :href="globalConfigs.CONTACT_TELEGRAM || '#'" v-if="globalConfigs.CONTACT_TELEGRAM" class="px-6 py-3 bg-[#0088cc]/20 hover:bg-[#0088cc]/30 text-[#0088cc] font-bold rounded-xl transition-all border border-[#0088cc]/30">Telegram</a>
      </div>
    </div>
  </div>
</template>
