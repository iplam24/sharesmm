<script setup lang="ts">
import { computed, ref, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuth } from '../composables/useAuth'
import { globalConfigs } from '../composables/usePublicConfigs'
import AnimatedHeading from '../components/AnimatedHeading.vue'
import FadeIn from '../components/FadeIn.vue'
import FloatingContact from '../components/FloatingContact.vue'
import Swal from 'sweetalert2'

const route = useRoute()
const router = useRouter()
const { login, register, loading, error, forgotPassword, resetPassword } = useAuth()

const activeTab = ref<'login' | 'register' | 'forgot'>('login')
const forgotStep = ref<1 | 2>(1)

const loginForm = ref({
  username: '',
  password: ''
})

const registerForm = ref({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const forgotForm = ref({
  username: '',
  otp: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordInputLength = ref(0)
const heroTitle = ref(`Kiến tạo tương lai\nBằng tầm nhìn và hành động.`)
const heroSubtitle = computed(() => globalConfigs.value.SEO_TITLE || 'Chúng tôi đồng hành cùng các nhà tiên phong để kiến tạo những giải pháp đột phá. Bằng hệ thống tự động hóa siêu tốc và tối ưu chi phí, nền tảng giúp bạn vận hành dịch vụ chuyên nghiệp hơn mỗi ngày.')
const logoText = computed(() => globalConfigs.value.SITE_NAME || 'VEX')

watch([
  () => loginForm.value.password,
  () => registerForm.value.password,
  () => registerForm.value.confirmPassword,
  () => forgotForm.value.newPassword,
  () => forgotForm.value.confirmPassword
], () => {
  if (activeTab.value === 'login') {
    passwordInputLength.value = loginForm.value.password.length
    return
  }
  if (activeTab.value === 'register') {
    passwordInputLength.value = Math.max(registerForm.value.password.length, registerForm.value.confirmPassword.length)
    return
  }
  passwordInputLength.value = Math.max(forgotForm.value.newPassword.length, forgotForm.value.confirmPassword.length)
})

const passwordStrength = computed(() => {
  const pass = activeTab.value === 'register' ? registerForm.value.password : forgotForm.value.newPassword
  if (!pass) return { score: 0, label: 'Chưa nhập', color: 'bg-white dark:bg-white/10 text-gray-400' }

  let score = 0
  if (pass.length >= 6) score++
  if (/[A-Z]/.test(pass) || /[0-9]/.test(pass)) score++
  if (/[^A-Za-z0-9]/.test(pass)) score++
  if (pass.length >= 10) score++

  if (score === 1) return { score, label: 'Yếu', color: 'bg-white/[0.02] dark:bg-white/[0.02] text-gray-300' }
  if (score === 2) return { score, label: 'Trung bình', color: 'bg-white/[0.02] dark:bg-white/[0.02] text-gray-200' }
  if (score === 3) return { score, label: 'Khá', color: 'bg-white/[0.02] dark:bg-white/[0.02] text-white' }
  return { score, label: 'Mạnh', color: 'bg-white/[0.02] dark:bg-white/[0.02] text-white' }
})

onMounted(() => {
  if (route.query.tab === 'register') {
    activeTab.value = 'register'
  } else if (route.query.tab === 'forgot') {
    activeTab.value = 'forgot'
  }
})

watch(() => route.query.tab, (newTab) => {
  if (newTab === 'register' || newTab === 'login' || newTab === 'forgot') {
    activeTab.value = newTab
  }
})

const switchTab = (tab: 'login' | 'register' | 'forgot') => {
  activeTab.value = tab
  router.replace({ query: { ...route.query, tab } })
  if (tab !== 'forgot') {
    forgotStep.value = 1
  }
}

const handleLogin = async () => {
  if (!loginForm.value.username || !loginForm.value.password) {
    await Swal.fire('Lỗi', 'Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu', 'warning')
    return
  }
  try {
    await login({ username: loginForm.value.username, password: loginForm.value.password })
  } catch (err: any) {}
}

const handleRegister = async () => {
  if (!registerForm.value.username || !registerForm.value.email || !registerForm.value.password) {
    await Swal.fire('Lỗi', 'Vui lòng nhập đầy đủ thông tin bắt buộc', 'warning')
    return
  }

  if (registerForm.value.username.length < 6 || registerForm.value.username.length > 12) {
    await Swal.fire('Lỗi', 'Tài khoản phải dài từ 6 đến 12 ký tự', 'warning')
    return
  }

  if (!/^[a-z0-9]+$/.test(registerForm.value.username)) {
    await Swal.fire('Lỗi', 'Tài khoản chỉ được chứa chữ cái viết thường và số, không chứa dấu cách hoặc ký tự tiếng Việt', 'warning')
    return
  }

  const emailRegex = /^[A-Za-z0-9+_.-]+@(.+)$/
  if (!emailRegex.test(registerForm.value.email)) {
    await Swal.fire('Lỗi', 'Email không đúng định dạng', 'warning')
    return
  }

  if (registerForm.value.password.includes(' ')) {
    await Swal.fire('Lỗi', 'Mật khẩu không được chứa khoảng trắng', 'warning')
    return
  }

  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    await Swal.fire('Lỗi', 'Mật khẩu xác nhận không khớp', 'warning')
    return
  }

  try {
    await register({
      username: registerForm.value.username,
      email: registerForm.value.email,
      password: registerForm.value.password,
      refCode: route.query.ref as string
    })
  } catch (err: any) {}
}

const handleSendOtp = async () => {
  if (!forgotForm.value.username) {
    await Swal.fire('Lỗi', 'Vui lòng nhập tên đăng nhập của bạn', 'warning')
    return
  }
  try {
    const msg = await forgotPassword(forgotForm.value.username)
    await Swal.fire('Thành công', msg, 'success')
    forgotStep.value = 2
  } catch (err: any) {
    await Swal.fire('Thất bại', error.value || 'Không thể gửi OTP', 'error')
  }
}

const handleResetPassword = async () => {
  if (!forgotForm.value.otp || !forgotForm.value.newPassword) {
    await Swal.fire('Lỗi', 'Vui lòng nhập mã OTP và mật khẩu mới', 'warning')
    return
  }
  if (forgotForm.value.newPassword !== forgotForm.value.confirmPassword) {
    await Swal.fire('Lỗi', 'Mật khẩu xác nhận không khớp', 'warning')
    return
  }
  try {
    const msg = await resetPassword({
      username: forgotForm.value.username,
      otp: forgotForm.value.otp,
      newPassword: forgotForm.value.newPassword
    })
    await Swal.fire('Thành công', msg, 'success')
    forgotStep.value = 1
    forgotForm.value = { username: '', otp: '', newPassword: '', confirmPassword: '' }
    activeTab.value = 'login'
  } catch (err: any) {
    await Swal.fire('Thất bại', error.value || 'Đặt lại mật khẩu thất bại', 'error')
  }
}
</script>

<template>
  <div class="relative min-h-screen w-full overflow-hidden bg-black text-white flex flex-col font-sans">
    <video
      class="absolute inset-0 z-0 h-full w-full object-cover"
      src="https://d8j0ntlcm91z4.cloudfront.net/user_38xzZboKViGWJOttwIXH07lWA1P/hf_20260403_050628_c4e32401-fab4-4a27-b7a8-6e9291cd5959.mp4"
      autoplay
      loop
      muted
      playsinline
    ></video>

    <FloatingContact />

    <header class="relative z-10 px-6 md:px-12 lg:px-16 pt-6">
      <nav class="liquid-glass rounded-xl px-4 py-2 flex items-center justify-between">
        <div class="flex items-center gap-3 min-w-0">
          <img v-if="globalConfigs.SITE_LOGO" :src="globalConfigs.SITE_LOGO" alt="Logo" class="h-9 max-w-36 object-contain" />
          <span v-else class="text-2xl font-semibold tracking-tight truncate">{{ logoText }}</span>
        </div>

        <div class="hidden md:flex items-center gap-8 text-gray-300">
          <a href="#" class="text-sm transition-colors hover:text-white">Tổng quan</a>
          <a href="#" class="text-sm transition-colors hover:text-white">Dịch vụ SMM</a>
          <a href="#" class="text-sm transition-colors hover:text-white">Bảng giá</a>
          <a href="#" class="text-sm transition-colors hover:text-white">Hỗ trợ</a>
        </div>

        <button
          type="button"
          class="bg-white/[0.02] dark:bg-white/[0.02] text-black px-6 py-2 rounded-lg text-sm font-medium transition-colors hover:bg-gray-100"
          @click="switchTab(activeTab === 'login' ? 'register' : 'login')"
        >
          {{ activeTab === 'login' ? 'Đăng ký ngay' : 'Đăng nhập' }}
        </button>
      </nav>
    </header>

    <main class="relative z-10 px-6 md:px-12 lg:px-16 flex-1 flex flex-col justify-end pb-12 lg:pb-16">
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-8 lg:items-end">
        <section>
          <FadeIn :delay="100" :duration="1000">
            <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-white dark:bg-white/5 border border-white/10 text-[11px] font-semibold uppercase tracking-wider text-gray-300 mb-6">
              <span class="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse"></span>
              Hệ thống vận hành ổn định
            </div>
          </FadeIn>

          <h1 class="text-4xl md:text-5xl lg:text-6xl xl:text-7xl font-normal mb-4" style="letter-spacing: -0.04em;">
            <AnimatedHeading :text="heroTitle" :initial-delay="200" :char-delay="30" :duration="500" />
          </h1>

          <FadeIn :delay="800" :duration="1000">
            <p class="text-base md:text-lg text-gray-300 mb-5 max-w-xl leading-relaxed">
              {{ heroSubtitle }}
            </p>
          </FadeIn>

          <FadeIn :delay="1200" :duration="1000">
            <div class="flex flex-wrap gap-4">
              <button
                type="button"
                class="bg-white/[0.02] dark:bg-white/[0.02] text-black px-8 py-3 rounded-lg font-medium transition-colors hover:bg-gray-100"
                @click="switchTab('login')"
              >
                Bắt đầu ngay
              </button>
              <button
                type="button"
                class="liquid-glass border border-white/20 text-white px-8 py-3 rounded-lg font-medium transition-all hover:bg-white dark:hover:bg-slate-900/40 hover:text-black"
                @click="switchTab('register')"
              >
                Khám phá dịch vụ
              </button>
            </div>
          </FadeIn>

          <FadeIn :delay="1600" :duration="1000">
            <div class="mt-12 pt-8 border-t border-white/10 grid grid-cols-3 gap-6 max-w-lg">
              <div>
                <p class="text-2xl font-semibold text-white tracking-tight">99.9%</p>
                <p class="text-xs text-gray-400 mt-1 uppercase tracking-wider">Hệ thống tự động</p>
              </div>
              <div>
                <p class="text-2xl font-semibold text-white tracking-tight">10ms</p>
                <p class="text-xs text-gray-400 mt-1 uppercase tracking-wider">Tốc độ xử lý</p>
              </div>
              <div>
                <p class="text-2xl font-semibold text-white tracking-tight">24/7</p>
                <p class="text-xs text-gray-400 mt-1 uppercase tracking-wider">Hỗ trợ 24/7</p>
              </div>
            </div>
          </FadeIn>
        </section>

        <section class="flex items-end justify-start lg:justify-end">
          <FadeIn :delay="1400" :duration="1000">
            <div class="liquid-glass border border-white/20 w-full max-w-md rounded-xl p-6 md:p-8">
              <div class="mb-6">
                <p class="text-xs font-semibold uppercase tracking-[0.18em] text-gray-300 mb-3">
                  Siêu tốc. Bảo mật. Tự động.
                </p>
                <h2 class="text-2xl md:text-3xl font-normal tracking-tight text-white mb-2">
                  <span v-if="activeTab === 'login'">Đăng nhập</span>
                  <span v-else-if="activeTab === 'register'">Tạo tài khoản</span>
                  <span v-else>Khôi phục mật khẩu</span>
                </h2>
                <p class="text-sm text-gray-300 leading-relaxed">
                  <span v-if="activeTab === 'login'">Truy cập tài khoản để tiếp tục sử dụng dịch vụ.</span>
                  <span v-else-if="activeTab === 'register'">Tạo tài khoản mới để bắt đầu với hệ thống.</span>
                  <span v-else>Lấy lại quyền truy cập bằng mã OTP qua email.</span>
                </p>
              </div>

              <div class="relative mb-6 grid grid-cols-3 gap-1 rounded-lg bg-white dark:bg-white/5 border border-white/10 p-1">
                <button type="button" @click="switchTab('login')" class="rounded-md px-3 py-2 text-xs font-semibold transition-all" :class="activeTab === 'login' ? 'bg-white/[0.02] dark:bg-white/[0.02] text-black shadow-md' : 'text-gray-400 hover:text-white'">Đăng nhập</button>
                <button type="button" @click="switchTab('register')" class="rounded-md px-3 py-2 text-xs font-semibold transition-all" :class="activeTab === 'register' ? 'bg-white/[0.02] dark:bg-white/[0.02] text-black shadow-md' : 'text-gray-400 hover:text-white'">Đăng ký</button>
                <button type="button" @click="switchTab('forgot')" class="rounded-md px-3 py-2 text-xs font-semibold transition-all" :class="activeTab === 'forgot' ? 'bg-white/[0.02] dark:bg-white/[0.02] text-black shadow-md' : 'text-gray-400 hover:text-white'">Quên MK</button>
              </div>

              <form v-if="activeTab === 'login'" @submit.prevent="handleLogin" class="space-y-5 animate-fade-in">
                <div>
                  <label class="auth-label">Tên đăng nhập</label>
                  <input v-model="loginForm.username" type="text" class="auth-input" placeholder="Nhập tài khoản..." required />
                </div>
                <div>
                  <div class="flex justify-between mb-2">
                    <label class="auth-label mb-0">Mật khẩu</label>
                    <button type="button" @click="switchTab('forgot')" class="text-xs font-semibold text-gray-300 hover:text-white transition-colors">Quên mật khẩu?</button>
                  </div>
                  <input v-model="loginForm.password" type="password" class="auth-input" placeholder="••••••••" required />
                </div>
                <button type="submit" :disabled="loading" class="auth-primary-button">
                  <span v-if="loading" class="w-4 h-4 border-2 border-black/30 border-t-black rounded-full animate-spin"></span>
                  {{ loading ? 'Đang xác thực...' : 'Đăng nhập ngay' }}
                </button>
              </form>

              <form v-if="activeTab === 'register'" @submit.prevent="handleRegister" class="space-y-4 animate-fade-in">
                <div>
                  <label class="auth-label">Tên đăng nhập</label>
                  <input v-model="registerForm.username" type="text" class="auth-input h-11" placeholder="6-12 ký tự..." required />
                </div>
                <div>
                  <label class="auth-label">Địa chỉ Email</label>
                  <input v-model="registerForm.email" type="email" class="auth-input h-11" placeholder="email@vi-du.com" required />
                </div>
                <div>
                  <label class="auth-label">Mật khẩu</label>
                  <input v-model="registerForm.password" type="password" class="auth-input h-11" placeholder="••••••••" required />
                </div>

                <div class="space-y-2">
                  <div class="flex justify-between items-center px-1">
                    <span class="text-[10px] font-semibold text-gray-400 uppercase tracking-[0.14em]">Độ mạnh</span>
                    <span class="text-[10px] font-semibold uppercase tracking-[0.14em]" :class="passwordStrength.color.split(' ')[1]">{{ passwordStrength.label }}</span>
                  </div>
                  <div class="flex gap-1 h-1.5 px-0.5">
                    <div
                      v-for="i in 4"
                      :key="i"
                      class="flex-1 rounded-full transition-all"
                      :class="i <= passwordStrength.score ? passwordStrength.color.split(' ')[0] : 'bg-white dark:bg-white/10'"
                    ></div>
                  </div>
                </div>

                <div>
                  <label class="auth-label">Xác nhận mật khẩu</label>
                  <input v-model="registerForm.confirmPassword" type="password" class="auth-input h-11" placeholder="••••••••" required />
                </div>
                <button type="submit" :disabled="loading" class="auth-primary-button">
                  <span v-if="loading" class="w-4 h-4 border-2 border-black/30 border-t-black rounded-full animate-spin"></span>
                  Tạo tài khoản mới
                </button>
              </form>

              <div v-if="activeTab === 'forgot'" class="space-y-5 animate-fade-in">
                <div v-if="forgotStep === 1" class="space-y-5">
                  <div>
                    <label class="auth-label">Tên đăng nhập</label>
                    <input v-model="forgotForm.username" type="text" class="auth-input" placeholder="Nhập tài khoản cần khôi phục..." />
                  </div>
                  <button type="button" @click="handleSendOtp" :disabled="loading" class="auth-primary-button">
                    <span v-if="loading" class="w-4 h-4 border-2 border-black/30 border-t-black rounded-full animate-spin"></span>
                    Gửi mã OTP qua Email
                  </button>
                </div>

                <div v-else class="space-y-4">
                  <div class="rounded border border-white/15 bg-white dark:bg-white/10 p-3 text-xs text-gray-300 leading-relaxed">
                    Mã OTP đã được gửi đến email đăng ký của bạn. Vui lòng kiểm tra hộp thư.
                  </div>
                  <div>
                    <label class="auth-label">Mã OTP</label>
                    <input v-model="forgotForm.otp" type="text" class="auth-input h-11 font-mono text-center tracking-[0.5em]" placeholder="000000" />
                  </div>
                  <div>
                    <label class="auth-label">Mật khẩu mới</label>
                    <input v-model="forgotForm.newPassword" type="password" class="auth-input h-11" placeholder="••••••••" />
                  </div>
                  <div>
                    <label class="auth-label">Xác nhận mật khẩu</label>
                    <input v-model="forgotForm.confirmPassword" type="password" class="auth-input h-11" placeholder="••••••••" />
                  </div>
                  <button type="button" @click="handleResetPassword" :disabled="loading" class="auth-primary-button">
                    Xác nhận đổi mật khẩu
                  </button>
                </div>

                <button type="button" @click="switchTab('login')" class="w-full text-center text-xs font-semibold text-gray-300 hover:text-white transition-colors">
                  Quay lại đăng nhập
                </button>
              </div>
            </div>
          </FadeIn>
        </section>
      </div>
    </main>
  </div>
</template>

<style scoped>
.auth-label {
  display: block;
  margin-bottom: 0.5rem;
  color: rgb(209 213 219);
  font-size: 0.75rem;
  font-weight: 600;
  line-height: 1;
  letter-spacing: 0.05em;
  text-transform: uppercase;
}

.auth-input {
  width: 100%;
  height: 3rem;
  border-radius: 0.5rem;
  border: 1px solid rgba(255, 255, 255, 0.2);
  background: rgba(0, 0, 0, 0.35);
  padding: 0 1rem;
  color: #ffffff;
  caret-color: #ffffff;
  outline: none;
  transition: all 300ms cubic-bezier(0.4, 0, 0.2, 1);
}

.auth-input::placeholder {
  color: rgb(156 163 175);
}

.auth-input:focus {
  border-color: rgba(255, 255, 255, 0.55);
  background: rgba(0, 0, 0, 0.55);
  box-shadow: 0 0 15px rgba(255, 255, 255, 0.14);
}

.auth-primary-button {
  display: flex;
  width: 100%;
  height: 3rem;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  border-radius: 0.5rem;
  background: #ffffff;
  color: #000000;
  font-weight: 600;
  transition: all 300ms cubic-bezier(0.4, 0, 0.2, 1);
}

.auth-primary-button:hover:not(:disabled) {
  background: rgb(243 244 246);
  box-shadow: 0 0 15px rgba(255, 255, 255, 0.2);
}

.auth-primary-button:disabled {
  cursor: not-allowed;
  opacity: 0.7;
}

.animate-fade-in {
  animation: fadeIn 0.4s ease-out forwards;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>

