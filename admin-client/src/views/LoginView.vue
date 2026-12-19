<script setup lang="ts">
import { ref } from 'vue'
import { useAuth } from '../composables/useAuth'

const loginForm = ref({ username: '', password: '' })
const { login, loading, error } = useAuth()

const handleLogin = async () => {
  await login(loginForm.value)
}
</script>

<template>
  <div class="min-h-screen bg-slate-900 flex justify-center items-center p-4 relative overflow-hidden">
    <!-- Background Effects -->
    <div class="absolute top-0 left-0 w-full h-full overflow-hidden pointer-events-none">
      <div class="absolute -top-[20%] -left-[10%] w-[50%] h-[50%] bg-indigo-600/30 rounded-full blur-[120px]"></div>
      <div class="absolute bottom-[10%] -right-[10%] w-[60%] h-[60%] bg-purple-600/20 rounded-full blur-[150px]"></div>
      <div class="absolute top-[40%] left-[60%] w-[30%] h-[30%] bg-blue-500/20 rounded-full blur-[100px]"></div>
    </div>

    <!-- Login Card -->
    <div class="relative z-10 bg-slate-800/50 backdrop-blur-2xl p-10 sm:p-12 rounded-[2.5rem] shadow-2xl border border-white/10 w-full max-w-md">
      <div class="text-center mb-10">
        <div class="relative inline-block mb-6">
          <div class="absolute inset-0 bg-gradient-to-tr from-indigo-500 to-purple-500 rounded-2xl blur-lg opacity-60"></div>
          <div class="relative w-20 h-20 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-2xl flex items-center justify-center text-white font-black text-4xl shadow-xl border border-white/20">
            <span class="drop-shadow-md">A</span>
          </div>
        </div>
        <h2 class="text-3xl font-extrabold text-white tracking-tight mb-2">Admin Portal</h2>
        <p class="text-slate-500 font-medium">Hệ thống quản trị trung tâm</p>
      </div>
      
      <div v-if="error" class="mb-6 p-4 bg-rose-500/10 border border-rose-500/30 rounded-2xl flex items-center gap-3 text-rose-200 text-sm font-medium animate-fade-in">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-rose-400 shrink-0" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clip-rule="evenodd" /></svg>
        <p>{{ error }}</p>
      </div>

      <form @submit.prevent="handleLogin" class="space-y-6">
        <div class="space-y-2">
          <label class="block text-sm font-bold text-slate-300 ml-1">Tài khoản</label>
          <div class="relative group">
            <div class="absolute inset-y-0 left-0 pl-4 flex items-center pointer-events-none text-slate-500 group-focus-within:text-indigo-400 transition-colors">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M10 9a3 3 0 100-6 3 3 0 000 6zm-7 9a7 7 0 1114 0H3z" clip-rule="evenodd" /></svg>
            </div>
            <input v-model="loginForm.username" type="text" class="w-full pl-11 pr-4 py-4 bg-slate-900/50 border border-white/10 rounded-2xl focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 focus:bg-slate-800/80 outline-none transition-all text-white placeholder-slate-500 font-medium" placeholder="Nhập tên đăng nhập" required>
          </div>
        </div>
        
        <div class="space-y-2">
          <label class="block text-sm font-bold text-slate-300 ml-1">Mật khẩu</label>
          <div class="relative group">
            <div class="absolute inset-y-0 left-0 pl-4 flex items-center pointer-events-none text-slate-500 group-focus-within:text-indigo-400 transition-colors">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M5 9V7a5 5 0 0110 0v2a2 2 0 012 2v5a2 2 0 01-2 2H5a2 2 0 01-2-2v-5a2 2 0 012-2zm8-2v2H7V7a3 3 0 016 0z" clip-rule="evenodd" /></svg>
            </div>
            <input v-model="loginForm.password" type="password" class="w-full pl-11 pr-4 py-4 bg-slate-900/50 border border-white/10 rounded-2xl focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 focus:bg-slate-800/80 outline-none transition-all text-white placeholder-slate-500 font-medium tracking-wider" placeholder="••••••••" required>
          </div>
        </div>

        <button type="submit" :disabled="loading" class="w-full relative group overflow-hidden bg-gradient-to-r from-indigo-500 to-purple-600 text-white font-bold text-lg py-4 rounded-2xl transition-all duration-300 shadow-[0_0_20px_rgba(99,102,241,0.3)] hover:shadow-[0_0_30px_rgba(99,102,241,0.5)] mt-8 disabled:opacity-70 disabled:cursor-not-allowed transform hover:-translate-y-1">
          <div class="absolute inset-0 w-full h-full bg-white/[0.02] backdrop-blur-xl/20 group-hover:translate-x-full -translate-x-full transition-transform duration-500 ease-out z-0"></div>
          <div class="relative z-10 flex items-center justify-center gap-2">
            <svg v-if="loading" class="animate-spin h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
            <span class="tracking-wide">{{ loading ? 'Đang xác thực...' : 'Đăng Nhập' }}</span>
            <svg v-if="!loading" xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 group-hover:translate-x-1 transition-transform" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M10.293 3.293a1 1 0 011.414 0l6 6a1 1 0 010 1.414l-6 6a1 1 0 01-1.414-1.414L14.586 11H3a1 1 0 110-2h11.586l-4.293-4.293a1 1 0 010-1.414z" clip-rule="evenodd" /></svg>
          </div>
        </button>
      </form>
    </div>
  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.3s ease-out forwards;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
