<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useSmmApi } from '../composables/useSmmApi'
import { useAuth } from '../composables/useAuth'
import { useRoute, useRouter } from 'vue-router'
import Swal from 'sweetalert2'
import apiClient from '../services/apiClient'
import confetti from 'canvas-confetti'

const {
  getServices,
  services,
  loading,
  addOrder,
  getBalance,
  convertFacebookUid,
  balance,
  currency
} = useSmmApi()

// Missing Utility Definitions
const sound = {
  playSuccess: () => {
    const audio = new Audio('/success.mp3');
    audio.play().catch(() => {});
  },
  playError: () => {
    const audio = new Audio('/error.mp3');
    audio.play().catch(() => {});
  }
}

const triggerHaptic = (pattern: number | number[]) => {
  if (window.navigator && window.navigator.vibrate) {
    window.navigator.vibrate(pattern);
  }
}

const showNotification = (title: string, text: string, icon: 'success' | 'error' | 'warning' | 'info') => {
  Swal.fire({
    title,
    text,
    icon,
    toast: true,
    position: 'top-end',
    showConfirmButton: false,
    timer: 3000
  });
}

const { getMe } = useAuth()
const route = useRoute()
const router = useRouter()

const selectedServiceId = ref<number | null>(null)

const form = ref({
  link: '',
  quantity: '',
  comments: '',
  reaction: ''
})

const isSubmitting = ref(false)
const isFetchingUid = ref(false)
const favoriteServices = ref<number[]>([])
const currentUserDiscount = ref<number>(0)

const selectedNetwork = computed(() => route.query.network as string || '')
const selectedCategory = computed(() => route.query.category as string || '')

const platformAccentClass = computed(() => {
  const net = selectedNetwork.value.toLowerCase()
  if (net.includes('facebook')) return 'accent-glow-facebook'
  if (net.includes('tiktok')) return 'accent-glow-tiktok'
  if (net.includes('instagram')) return 'accent-glow-instagram'
  if (net.includes('youtube')) return 'accent-glow-youtube'
  return ''
})

const platformButtonColor = computed(() => {
  const net = selectedNetwork.value.toLowerCase()
  if (net.includes('facebook')) return 'bg-blue-600 hover:bg-blue-700 shadow-blue-500/20'
  if (net.includes('tiktok')) return 'bg-pink-600 hover:bg-pink-700 shadow-pink-500/20'
  if (net.includes('instagram')) return 'bg-gradient-to-r from-purple-600 via-pink-600 to-orange-500 hover:from-purple-700 hover:via-pink-700 hover:to-orange-600 shadow-pink-500/20'
  if (net.includes('youtube')) return 'bg-red-600 hover:bg-red-700 shadow-red-500/20'
  return 'bg-blue-600 hover:bg-blue-700'
})

const platformIndicatorColor = computed(() => {
  const net = selectedNetwork.value.toLowerCase()
  if (net.includes('facebook')) return 'bg-blue-600'
  if (net.includes('tiktok')) return 'bg-pink-500'
  if (net.includes('instagram')) return 'bg-gradient-to-r from-purple-500 to-pink-500'
  if (net.includes('youtube')) return 'bg-red-600'
  return 'bg-blue-600'
})

const filteredServices = computed(() => {
  if (!selectedCategory.value) return []
  
  let result = []
  if (selectedNetwork.value === '⭐ DỊCH VỤ YÊU THÍCH') {
    result = services.value.filter(s => favoriteServices.value.includes(Number(s.service)))
  } else {
    result = services.value.filter((service) => service.category === selectedCategory.value)
  }
  
  return result.sort((a, b) => Number(a.service) - Number(b.service))
})

const selectedService = computed(() => {
  if (!selectedServiceId.value) return null
  return services.value.find((service) => Number(service.service) === selectedServiceId.value) || null
})

const totalCharge = computed(() => {
  if (!selectedService.value || !form.value.quantity) return 0
  const rate = Number(selectedService.value.rate)
  const qty = Number(form.value.quantity)
  if (isNaN(qty)) return 0
  const originalAmount = (rate * qty) / 1000
  const discountFactor = 1 - (currentUserDiscount.value / 100)
  return Math.round(originalAmount * discountFactor)
})

const originalCharge = computed(() => {
  if (!selectedService.value || !form.value.quantity) return 0
  const rate = Number(selectedService.value.rate)
  const qty = Number(form.value.quantity)
  if (isNaN(qty)) return 0
  return Math.round((rate * qty) / 1000)
})

watch(() => route.query, () => {
  selectedServiceId.value = null
})

watch(selectedService, (service) => {
  if (!service) return
  form.value.quantity = service.min
  form.value.comments = ''
  form.value.reaction = ''
})

const needsComments = computed(() => {
  return Boolean(selectedService.value && (selectedService.value.type === 'Custom Comments' || selectedService.value.name.toLowerCase().includes('bình luận')))
})

const needsReaction = computed(() => {
  return Boolean(selectedService.value && (selectedService.value.name.toLowerCase().includes('cảm xúc') || selectedService.value.name.toLowerCase().includes('reaction')))
})

watch(() => form.value.comments, (newVal) => {
  if (needsComments.value) {
    const lines = newVal.split('\n').filter(l => l.trim() !== '')
    if (lines.length > 0 && lines.length < Number(selectedService.value?.min)) {
        sound.playError()
        triggerHaptic(50)
        showNotification('Lỗi', `Số lượng tối thiểu là ${selectedService.value?.min}`, 'error')
    }
    form.value.quantity = Math.max(Number(selectedService.value?.min || 1), lines.length).toString()
  }
})

const fetchUid = async () => {
  if (!form.value.link || !form.value.link.includes('facebook.com')) {
    await Swal.fire('Cảnh báo', 'Vui lòng nhập link Facebook hợp lệ.', 'warning')
    return
  }

  isFetchingUid.value = true
  try {
    const uid = await convertFacebookUid(form.value.link)
    form.value.link = uid
    sound.playSuccess()
    triggerHaptic([30, 50, 30])
    showNotification('Thành Công', 'Đã lấy UID thành công.', 'success')
  } catch (err: any) {
    await Swal.fire('Thất bại', err.response?.data?.error || err.message || 'Không thể lấy UID.', 'error')
  } finally {
    isFetchingUid.value = false
  }
}

const submitOrder = async () => {
  if (!selectedServiceId.value || !form.value.link || !form.value.quantity) return
  const service = selectedService.value
  if (!service) return

  const qty = Number(form.value.quantity)

  if (qty < Number(service.min) || qty > Number(service.max)) {
    sound.playError()
    triggerHaptic(50)
    showNotification('Lỗi', `Số lượng yêu cầu từ ${service.min} đến ${service.max}`, 'error')
    return
  }

  isSubmitting.value = true
  try {
    const response = await addOrder(selectedServiceId.value, form.value.link.trim(), qty, form.value.comments, form.value.reaction)
    confetti({
      particleCount: 150,
      spread: 80,
      origin: { y: 0.6 }
    })
    sound.playSuccess()
    showNotification('Thành công', `Đã tạo đơn thành công! Mã đơn: #${response.order}`, 'success')
    form.value.link = ''
    form.value.comments = ''
    form.value.reaction = ''
    form.value.quantity = service.min
    await getBalance()
  } catch (err: any) {
    sound.playError()
    showNotification('Thất bại', err.message || 'Có lỗi xảy ra, vui lòng thử lại.', 'error')
  } finally {
    isSubmitting.value = false
  }
}

const toggleFavorite = async (serviceId: number) => {
  try {
    const res = await apiClient.post(`/user/profile/favorites/toggle/${serviceId}`)
    favoriteServices.value = res.data.favorites
    window.dispatchEvent(new CustomEvent('favorite-updated', { detail: res.data.favorites }))
  } catch (err) {
    console.error(err)
  }
}

const selectService = (id: number) => {
  selectedServiceId.value = id
}

onMounted(async () => {
  const me = await getMe()
  if (me && me.favoriteServices) {
    favoriteServices.value = me.favoriteServices
  }
  if (me && me.discountPercent) {
    currentUserDiscount.value = me.discountPercent
  }
  await getServices()
  
  if (!route.query.category && services.value.length > 0) {
    const firstCat = services.value[0].category
    const network = firstCat.split(' | ')[0]
    router.replace({ query: { network, category: firstCat } })
  }
})

import { useOrders } from '../composables/useOrders'
const activeTab = ref<'new-order' | 'mass-order' | 'history'>('new-order')
const { orders: catOrders, loading: loadingOrders, fetchHistory, cancelOrder } = useOrders()

const massOrderText = ref('')
const massOrderResults = ref<{ line: string, status: string, message: string }[]>([])
const isMassSubmitting = ref(false)

const submitMassOrder = async () => {
  if (!massOrderText.value.trim()) {
    await Swal.fire('Lỗi', 'Vui lòng nhập danh sách đơn.', 'error')
    return
  }

  const lines = massOrderText.value.split('\n').filter(l => l.trim() !== '')
  if (lines.length > 50) {
    await Swal.fire('Lỗi', 'Tối đa 50 đơn cho mỗi lần chạy.', 'error')
    return
  }

  isMassSubmitting.value = true
  massOrderResults.value = []
  
  for (const line of lines) {
    try {
      const parts = line.split('|').map(p => p.trim())
      if (parts.length < 3) throw new Error('Sai định dạng (ID | Link | Số lượng)')
      
      const [serviceIdStr, link, qtyStr] = parts
      const serviceId = parseInt(serviceIdStr)
      const qty = parseInt(qtyStr)
      
      if (isNaN(serviceId) || isNaN(qty)) throw new Error('ID hoặc Số lượng không hợp lệ')
      
      const res = await addOrder(serviceId, link, qty)
      massOrderResults.value.push({ line, status: 'success', message: `Thành công (Đơn #${res.order})` })
    } catch (err: any) {
      sound.playError()
      triggerHaptic(100)
      massOrderResults.value.push({ line, status: 'error', message: err.message || 'Lỗi không xác định' })
    }
  }
  
  isMassSubmitting.value = false
  await getBalance()
  await Swal.fire('Hoàn tất', 'Đã xử lý xong danh sách đơn hàng.', 'success')
}

watch(selectedCategory, (newCat) => {
  if (activeTab.value === 'history' && newCat) {
    fetchHistory(0, 20, newCat)
  }
})

const switchTab = (tab: 'new-order' | 'mass-order' | 'history') => {
  activeTab.value = tab
  if (tab === 'history' && selectedCategory.value) {
    fetchHistory(0, 20, selectedCategory.value)
  }
}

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
      if (selectedCategory.value) {
        await fetchHistory(catOrders.value.number, 20, selectedCategory.value)
      }
    }
  } catch (err: any) {
    await Swal.fire('Thất bại', err.response?.data?.error || 'Không thể hủy đơn này.', 'error')
  }
}

const getStatusClass = (status: string) => {
  const normalized = status.toLowerCase()
  if (normalized === 'completed') return 'bg-emerald-100 text-emerald-700'
  if (normalized === 'processing' || normalized === 'in progress') return 'bg-blue-100 text-blue-700'
  if (normalized === 'pending') return 'bg-amber-100 text-amber-700'
  if (normalized === 'canceled' || normalized === 'refunded') return 'bg-red-100 text-red-700'
  if (normalized === 'partial') return 'bg-orange-100 text-orange-700'
  return 'bg-slate-100 text-slate-700'
}

const canCancel = (status: string) => {
  const normalized = status.toLowerCase()
  return normalized === 'pending' || normalized === 'in progress'
}

// Hologram Receipt Glitch state
const showGlitch = ref(false)
watch([() => form.value.quantity, selectedServiceId], () => {
  showGlitch.value = true
  setTimeout(() => {
    showGlitch.value = false
  }, 450)
})

</script>

<template>
  <div class="w-full pb-10">

    <!-- Dynamic Platform Aura Background -->
    <div class="fixed inset-0 pointer-events-none z-0 overflow-hidden">
      <div class="absolute -top-[10%] -right-[10%] w-[60%] h-[60%] rounded-full blur-[120px] opacity-20 transition-all duration-1000"
           :class="platformIndicatorColor"></div>
      <div class="absolute -bottom-[10%] -left-[10%] w-[40%] h-[40%] rounded-full blur-[100px] opacity-10 transition-all duration-1000 delay-300"
           :class="platformIndicatorColor"></div>
    </div>

    <div v-if="loading" class="py-20 flex justify-center">
      <div class="h-10 w-10 animate-spin rounded-full border-4 border-slate-200 border-t-blue-600"></div>
    </div>

    <div v-else class="space-y-5">
      
      <div class="flex gap-2 p-1.5 bg-gray-100 rounded-xl mb-6 dark:bg-slate-900 border border-gray-200 dark:border-slate-800 transition-colors overflow-x-auto no-scrollbar">
        <button 
          @click="switchTab('new-order')"
          :class="activeTab === 'new-order' ? 'bg-white text-blue-600 shadow-md dark:bg-slate-800 dark:text-blue-400 transform scale-[1.02]' : 'bg-transparent text-gray-600 hover:bg-gray-200 dark:text-slate-400 dark:hover:bg-slate-800/50'"
          class="flex-1 py-3 px-4 whitespace-nowrap font-bold rounded-lg text-[14px] flex items-center justify-center gap-2 transition-all">
          <svg class="w-4 h-4 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 1a1 1 0 000 2h1.22l.305 1.222a.997.997 0 00.01.042l1.358 5.43-.893.892C3.74 11.846 4.632 14 6.414 14H15a1 1 0 000-2H6.414l1-1H14a1 1 0 00.894-.553l3-6A1 1 0 0017 3H6.28l-.31-1.243A1 1 0 005 1H3zM16 16.5a1.5 1.5 0 11-3 0 1.5 1.5 0 013 0zM6.5 18a1.5 1.5 0 100-3 1.5 1.5 0 000 3z"></path></svg>
          Mua dịch vụ
        </button>

        <button 
          @click="switchTab('history')"
          :class="activeTab === 'history' ? 'bg-white text-blue-600 shadow-md dark:bg-slate-800 dark:text-blue-400 transform scale-[1.02]' : 'bg-transparent text-gray-600 hover:bg-gray-200 dark:text-slate-400 dark:hover:bg-slate-800/50'"
          class="flex-1 py-3 px-4 whitespace-nowrap font-bold rounded-lg text-[14px] flex items-center justify-center gap-2 transition-all">
          <svg class="w-4 h-4 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
          Danh Sách Đơn
        </button>
    </div>


      <!-- Current Category Title & Balance -->
      <div class="bg-white rounded-xl shadow-[0_2px_10px_rgba(0,0,0,0.02)] border border-gray-100 p-5 dark:bg-slate-900 dark:border-slate-800 flex justify-between items-center flex-wrap gap-4 relative z-10">
        <div>
          <div class="text-[11px] font-bold text-gray-400 uppercase tracking-wider mb-1.5">DỊCH VỤ</div>
          <div class="text-xl font-black text-gray-800 dark:text-white tracking-tight">
            {{ selectedCategory ? selectedCategory.replace(selectedNetwork + ' | ', '') : 'Vui lòng chọn từ menu' }}
          </div>
        </div>
        <div class="text-right bg-emerald-50 dark:bg-emerald-500/10 px-4 py-2 rounded-lg border border-emerald-100 dark:border-emerald-500/20">
          <div class="text-[11px] font-bold text-emerald-600/70 dark:text-emerald-400/70 uppercase tracking-wider mb-1">SỐ DƯ HIỆN TẠI</div>
          <div class="text-xl font-black text-emerald-600 dark:text-emerald-400 tracking-tight flex items-center justify-end gap-1.5">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
            {{ Number(balance).toLocaleString() }} {{ currency }}
          </div>
        </div>
      </div>

      <div v-if="activeTab === 'new-order'" class="grid grid-cols-1 lg:grid-cols-12 gap-5 relative z-10">
        
        <!-- Màn hình tạo đơn (Cột trái) -->
        <div class="lg:col-span-5 space-y-5">
          <div class="bg-white rounded-xl shadow-[0_2px_10px_rgba(0,0,0,0.02)] border border-gray-100 overflow-hidden dark:bg-slate-900 dark:border-slate-800 transition-all duration-500" :class="platformAccentClass">
            <div class="px-5 pt-5 pb-2">
              <h3 class="font-bold text-gray-800 text-[15px] flex items-center gap-2 dark:text-white">
                <div class="w-1.5 h-5 rounded-full transition-colors duration-500" :class="platformIndicatorColor"></div>
                Thông tin đơn
              </h3>
            </div>
            
            <div class="p-5 space-y-5">
              <div>
                <div class="flex justify-between items-center mb-2">
                  <label class="text-[13px] font-bold text-gray-700 dark:text-slate-200">Link Hoặc UID:</label>
                  <button @click="fetchUid" class="text-[12px] font-bold text-blue-600 hover:underline">
                    {{ isFetchingUid ? 'Đang lấy...' : 'Lấy UID Mới' }}
                  </button>
                </div>
                <input 
                  v-model="form.link" 
                  class="w-full h-[46px] px-4 rounded-xl bg-[#f1f5f9] dark:bg-slate-800 border-2 border-transparent outline-none focus:border-blue-500 focus:bg-white dark:focus:bg-slate-900 focus:ring-4 focus:ring-blue-500/10 text-[14px] transition-all text-gray-800 dark:text-white placeholder:text-gray-400" 
                  placeholder="Nhập link hoặc ID tùy các máy chủ" 
                />
              </div>

              <div v-if="needsReaction">
                <label class="block text-[13px] font-bold text-gray-700 mb-2 dark:text-slate-200">Chọn Cảm Xúc:</label>
                <div class="grid grid-cols-3 sm:grid-cols-6 gap-2">
                  <button v-for="emoji in ['Like', 'Love', 'Haha', 'Wow', 'Sad', 'Angry']" :key="emoji"
                    @click="form.reaction = emoji.toLowerCase()"
                    class="py-2 px-1 rounded-xl border-2 font-bold text-[13px] flex flex-col items-center gap-1 transition-all"
                    :class="form.reaction === emoji.toLowerCase() ? 'border-blue-500 bg-blue-50/50 text-blue-600 dark:bg-blue-500/20 dark:text-blue-400 shadow-sm transform scale-[1.05]' : 'border-transparent bg-[#f1f5f9] text-gray-600 hover:bg-gray-200 dark:bg-slate-800 dark:text-gray-300 dark:hover:bg-slate-700 hover:scale-[1.02]'"
                  >
                    <span class="text-xl">
                      {{ emoji === 'Like' ? '👍' : emoji === 'Love' ? '❤️' : emoji === 'Haha' ? '😆' : emoji === 'Wow' ? '😮' : emoji === 'Sad' ? '😢' : '😡' }}
                    </span>
                    {{ emoji }}
                  </button>
                </div>
              </div>

              <div v-if="needsComments">
                <label class="block text-[13px] font-bold text-gray-700 mb-2 dark:text-slate-200">Bình luận (Mỗi dòng 1 bình luận):</label>
                <textarea 
                  v-model="form.comments"
                  rows="6"
                  class="w-full p-4 rounded-xl bg-[#f1f5f9] dark:bg-slate-800 border-2 border-transparent outline-none focus:border-blue-500 focus:bg-white dark:focus:bg-slate-900 focus:ring-4 focus:ring-blue-500/10 text-[14px] transition-all text-gray-800 dark:text-white placeholder:text-gray-400 resize-none leading-relaxed"
                  placeholder="Nhập nội dung bình luận vào đây..."
                ></textarea>
              </div>

              <div>
                <label class="block text-[13px] font-bold text-gray-700 mb-2 dark:text-slate-200">Số lượng:</label>
                <input 
                  v-model="form.quantity" 
                  type="number" 
                  :disabled="needsComments"
                  class="w-full h-[46px] px-4 rounded-xl bg-[#f1f5f9] dark:bg-slate-800 border-2 border-transparent outline-none focus:border-blue-500 focus:bg-white dark:focus:bg-slate-900 focus:ring-4 focus:ring-blue-500/10 text-[14px] font-bold transition-all text-gray-800 dark:text-white placeholder:text-gray-400 disabled:opacity-60 disabled:cursor-not-allowed" 
                  placeholder="Nhập số lượng cần tăng"
                />
              </div>

              <div class="pt-2">
                <button 
                  v-ripple
                  @click="submitOrder"
                  :disabled="isSubmitting || !selectedServiceId"
                  class="w-full h-[46px] text-white font-bold rounded-xl transition-all disabled:opacity-50 text-[14px] flex items-center justify-center gap-2 shadow-lg hover:-translate-y-0.5 active:translate-y-0 relative overflow-hidden"
                  :class="[isSubmitting || !selectedServiceId ? 'bg-slate-300 dark:bg-slate-700 text-slate-500' : platformButtonColor]"
                >
                  <span v-if="isSubmitting" class="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
                  {{ isSubmitting ? 'Đang xử lý...' : 'Tạo Đơn Ngay' }}
                </button>
                <div v-if="selectedService" class="text-center mt-3 text-[13px] font-bold text-blue-600 flex flex-col items-center gap-1">
                  <div v-if="currentUserDiscount > 0" class="text-gray-500 line-through text-[12px]">
                    Giá gốc: {{ originalCharge.toLocaleString() }} đ
                  </div>
                  <div>
                    Tổng tiền: {{ totalCharge.toLocaleString() }} đ
                    <span v-if="currentUserDiscount > 0" class="text-emerald-500 text-[11px] ml-1 bg-emerald-50 px-1.5 py-0.5 rounded border border-emerald-100">
                      -{{ currentUserDiscount }}%
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Hologram Receipt -->
          <div v-if="selectedService" class="bg-slate-900 dark:bg-slate-950 border border-slate-700 dark:border-slate-800 rounded-xl overflow-hidden p-5 shadow-2xl relative hologram-scanlines hover-shimmer group/hologram transition-all duration-500 hover:border-cyan-500/50 perspective-1000">
            <!-- Glitch screen background/lines -->
            <div class="absolute inset-0 bg-[radial-gradient(circle_at_center,_rgba(6,182,212,0.1),_transparent_75%)] pointer-events-none"></div>
            
            <div class="flex items-center justify-between border-b border-slate-800 pb-3 mb-4">
              <h4 class="text-cyan-400 font-mono text-xs tracking-widest font-black uppercase flex items-center gap-2">
                <span class="w-2 h-2 rounded-full bg-cyan-400 animate-ping"></span>
                TRANSMISSION RECEIPT
              </h4>
              <span class="text-slate-500 font-mono text-[10px]">VER.4.0</span>
            </div>

            <div class="space-y-3 font-mono text-slate-300 text-[12px] leading-relaxed relative" :class="{ 'glitch-anim': showGlitch }">
              <div class="flex justify-between items-center">
                <span class="text-slate-500">PLATFORM:</span>
                <span class="text-white font-bold">{{ selectedNetwork || 'UNKNOWN' }}</span>
              </div>
              <div class="flex justify-between items-start">
                <span class="text-slate-500">SERVICE:</span>
                <span class="text-white text-right font-medium max-w-[180px] truncate">{{ selectedService.name }}</span>
              </div>
              <div class="flex justify-between items-center">
                <span class="text-slate-500">UNIT PRICE:</span>
                <span class="text-cyan-400 font-bold">{{ Number(selectedService.rate).toLocaleString() }} đ / 1k</span>
              </div>
              <div class="flex justify-between items-center">
                <span class="text-slate-500">QUANTITY:</span>
                <span class="text-white font-bold">{{ form.quantity || 0 }} UNITS</span>
              </div>
              <div class="flex justify-between items-center" v-if="currentUserDiscount > 0">
                <span class="text-slate-500">VIP DISCOUNT:</span>
                <span class="text-emerald-400 font-bold">-{{ currentUserDiscount }}%</span>
              </div>
              
              <div class="border-t border-slate-800 my-2 pt-2 flex justify-between items-center">
                <span class="text-cyan-400 font-bold">TOTAL COST:</span>
                <span class="text-cyan-400 text-lg font-black tracking-tight">{{ totalCharge.toLocaleString() }} đ</span>
              </div>

              <div class="flex justify-between items-center text-[10px] text-slate-500 mt-2 border-t border-slate-800/50 pt-2">
                <span>STATUS:</span>
                <span class="text-cyan-400 font-bold animate-pulse">AWAITING TRANSMISSION</span>
              </div>
            </div>
            
            <!-- Laser scanline moving overlay -->
            <div class="absolute inset-x-0 h-0.5 bg-cyan-500/20 top-0 left-0 right-0 shadow-[0_0_8px_rgba(6,182,212,0.8)] pointer-events-none" style="animation: qr-scan 3.5s linear infinite;"></div>
          </div>

          <!-- Lưu ý nên đọc -->
          <div class="bg-white rounded-xl shadow-[0_2px_10px_rgba(0,0,0,0.02)] border border-gray-100 overflow-hidden dark:bg-slate-900 dark:border-slate-800">
            <div class="px-5 py-4 border-b border-gray-100 dark:border-slate-800 flex items-center gap-2">
              <svg class="w-5 h-5 text-emerald-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"></path></svg>
              <h3 class="font-bold text-gray-800 text-[15px] dark:text-white">Lưu ý nên đọc</h3>
            </div>
            <div class="p-5 text-[13.5px] leading-relaxed text-gray-600 dark:text-gray-400">
              Nghiêm cấm buff các đơn có nội dung vi phạm pháp luật, chính trị, đồi trụy...Nếu cố tình buff bạn sẽ bị trừ hết tiền và ban khỏi hệ thống vĩnh viễn, và phải chịu hoàn toàn trách nhiệm trước pháp luật.Nếu đơn đang chạy trên hệ thống mà bạn vẫn mua ở các hệ thống bên khác hoặc đè nhiều đơn, nếu có tình trạng hụt, thiếu số lượng giữa 2 bên thì sẽ không được xử lí.Đơn cài sai thông tin hoặc lỗi trong quá trình tăng hệ thống sẽ không hoàn lại tiền.Nếu gặp lỗi hãy nhắn tin hỗ trợ phía bên phải góc màn hình hoặc vào mục liên hệ hỗ trợ để được hỗ trợ tốt nhất.
            </div>
          </div>

          <!-- Chính sách hủy đơn -->
          <div class="bg-white rounded-xl shadow-[0_2px_10px_rgba(0,0,0,0.02)] border border-gray-100 overflow-hidden dark:bg-slate-900 dark:border-slate-800">
            <div class="px-5 py-4 border-b border-gray-100 dark:border-slate-800 flex items-center gap-2">
              <svg class="w-5 h-5 text-emerald-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path></svg>
              <h3 class="font-bold text-gray-800 text-[15px] dark:text-white">Chính sách hủy đơn</h3>
            </div>
            <div class="p-5 text-[13.5px] leading-relaxed text-gray-600 dark:text-gray-400">
              Các trường hợp huỷ đơn hoặc không chạy
            </div>
          </div>
        </div>

        <!-- Máy chủ (Cột phải) -->
        <div class="lg:col-span-7">
          <div class="bg-white rounded-xl shadow-[0_2px_10px_rgba(0,0,0,0.02)] border border-gray-100 overflow-hidden dark:bg-slate-900 dark:border-slate-800 transition-all duration-500" :class="platformAccentClass">
            <div class="px-5 pt-5 pb-2">
              <h3 class="font-bold text-gray-800 text-[15px] flex items-center gap-2 dark:text-white">
                <div class="w-1.5 h-5 rounded-full transition-colors duration-500" :class="platformIndicatorColor"></div>
                Chọn máy chủ
              </h3>
            </div>
            
            <div class="p-5">
              <div class="bg-[#fff9e6] border border-[#ffecb3] text-[#d97706] text-[13px] p-4 rounded-xl mb-5 dark:bg-orange-900/20 dark:text-orange-400 font-medium flex gap-3 items-start">
                <span>⚠️</span>
                <span>Chú ý đọc lưu ý máy chủ trước khi mua. Nên thử 1 đơn với số lượng nhỏ trước.</span>
              </div>

              <!-- Danh sách máy chủ -->
              <div class="space-y-3">
                <div v-for="(s, index) in filteredServices" :key="s.service"
                     @click="selectService(Number(s.service))"
                     :style="{ animationDelay: `${index * 50}ms` }"
                     :class="[
                       'p-4 rounded-2xl border-2 transition-all cursor-pointer group relative overflow-hidden stagger-item',
                       selectedServiceId === Number(s.service) 
                         ? 'border-blue-500 bg-blue-50/30 dark:bg-blue-500/10 dark:border-blue-500 shadow-md animated-gradient-border' 
                         : 'border-slate-100 dark:border-slate-800 bg-white dark:bg-slate-900 hover:border-blue-200 dark:hover:border-slate-700'
                     ]">
                  <div class="flex justify-between items-start mb-2 relative z-10">
                    <div class="flex items-center gap-2">
                      <span class="text-xs font-bold text-slate-500 dark:text-slate-400">ID: {{ s.service }}</span>
                      <h4 class="font-bold text-slate-800 dark:text-slate-100 text-[13.5px] leading-tight">{{ s.name }}</h4>
                    </div>
                    <button @click.stop="toggleFavorite(Number(s.service))" class="text-lg transition-transform hover:scale-125">
                      {{ favoriteServices.includes(Number(s.service)) ? '⭐' : '☆' }}
                    </button>
                  </div>
                  
                  <div class="flex flex-wrap gap-2 items-center justify-between mt-3">
                    <div class="flex gap-2">
                      <span class="px-2 py-0.5 bg-blue-100 dark:bg-blue-500/20 text-blue-600 dark:text-blue-400 rounded-md text-[11px] font-bold">Min: {{ s.min }}</span>
                      <span class="px-2 py-0.5 bg-indigo-100 dark:bg-indigo-500/20 text-indigo-600 dark:text-indigo-400 rounded-md text-[11px] font-bold">Max: {{ Number(s.max).toLocaleString() }}</span>
                    </div>
                    <div class="text-emerald-600 dark:text-emerald-400 font-black text-sm">
                      {{ Number(s.rate).toLocaleString() }} {{ currency }}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Giao diện Mua hàng loạt -->
      <div v-if="activeTab === 'mass-order'" class="space-y-6 animate-fade-in relative z-10">
        <div class="bg-white dark:bg-slate-900 rounded-xl shadow-sm border border-slate-200 dark:border-slate-800 p-6">
          <h3 class="font-bold text-gray-800 dark:text-white text-[15px] mb-4 flex items-center gap-2">
            <svg class="w-5 h-5 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z"></path></svg>
            Mua Hàng Loạt
          </h3>
          <p class="text-[13px] text-slate-500 mb-4">Định dạng: <code class="bg-slate-100 dark:bg-slate-800 px-1 rounded">service_id | link | quantity</code> (Mỗi đơn 1 dòng, tối đa 50 đơn)</p>
          <textarea v-model="massOrderText" rows="10" class="w-full p-4 rounded-xl bg-[#f1f5f9] dark:bg-slate-800 border-2 border-transparent outline-none focus:border-blue-500 focus:bg-white dark:focus:bg-slate-900 focus:ring-4 focus:ring-blue-500/10 text-sm font-mono transition-all text-gray-800 dark:text-white" placeholder="123 | https://fb.com/123 | 1000&#10;124 | https://fb.com/456 | 500"></textarea>
          <button @click="submitMassOrder" :disabled="isMassSubmitting" class="w-full mt-4 h-[46px] bg-blue-600 hover:bg-blue-700 text-white font-bold rounded-xl transition-all flex items-center justify-center gap-2">
            <span v-if="isMassSubmitting" class="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
            Xử Lý Danh Sách Đơn
          </button>
        </div>
        
        <div v-if="massOrderResults.length > 0" class="bg-white dark:bg-slate-900 rounded-xl shadow-sm border border-slate-200 dark:border-slate-800 p-6">
          <h3 class="font-bold text-gray-800 dark:text-white text-[15px] mb-4">Kết Quả Xử Lý</h3>
          <div class="space-y-2">
            <div v-for="(res, idx) in massOrderResults" :key="idx" class="p-3 rounded-lg flex items-center justify-between text-xs font-medium" :class="res.status === 'success' ? 'bg-emerald-50 text-emerald-700 dark:bg-emerald-500/10 dark:text-emerald-400' : 'bg-red-50 text-red-700 dark:bg-red-500/10 dark:text-red-400'">
              <span class="truncate max-w-[70%]">{{ res.line }}</span>
              <span class="font-bold">{{ res.message }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Giao diện Lịch sử đơn hàng theo mục -->
      <div v-if="activeTab === 'history'" class="bg-white dark:bg-slate-900 rounded-xl shadow-sm border border-slate-200 dark:border-slate-800 overflow-hidden relative z-10 animate-fade-in">
        <div class="p-6 border-b border-slate-100 dark:border-slate-800">
           <h3 class="font-bold text-gray-800 dark:text-white text-[15px] flex items-center gap-2">
             <svg class="w-5 h-5 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
             Lịch Sử Đơn Hàng - {{ selectedCategory }}
           </h3>
        </div>
        
        <div class="overflow-x-auto">
          <table class="w-full text-left text-sm">
            <thead class="bg-slate-50 dark:bg-slate-800/50 text-slate-500 dark:text-slate-400 font-bold uppercase text-[10px] tracking-wider">
              <tr>
                <th class="px-6 py-4">ID</th>
                <th class="px-6 py-4">Link</th>
                <th class="px-6 py-4">Số lượng</th>
                <th class="px-6 py-4">Giá</th>
                <th class="px-6 py-4">Trạng thái</th>
                <th class="px-6 py-4">Ngày tạo</th>
                <th class="px-6 py-4">Hành động</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-100 dark:divide-slate-800">
              <tr v-if="loadingOrders" class="text-center">
                <td colspan="7" class="py-10 text-slate-400">Đang tải...</td>
              </tr>
              <tr v-else-if="!catOrders.content || catOrders.content.length === 0" class="text-center">
                <td colspan="7" class="py-10 text-slate-400">Chưa có đơn hàng nào trong mục này.</td>
              </tr>
              <tr v-for="order in catOrders.content" :key="order.id" class="hover:bg-slate-50 dark:hover:bg-slate-800/30 transition-colors">
                <td class="px-6 py-4 font-bold text-slate-800 dark:text-slate-200">#{{ order.id }}</td>
                <td class="px-6 py-4"><span class="truncate max-w-[150px] block" :title="order.link">{{ order.link }}</span></td>
                <td class="px-6 py-4 font-mono">{{ order.quantity.toLocaleString() }}</td>
                <td class="px-6 py-4 font-bold text-emerald-600 dark:text-emerald-400">{{ Number(order.chargeAmount).toLocaleString() }} đ</td>
                <td class="px-6 py-4">
                  <span class="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider" :class="getStatusClass(order.status)">
                    {{ order.status }}
                  </span>
                </td>
                <td class="px-6 py-4 text-slate-500 dark:text-slate-400 text-xs">{{ order.createdAt ? new Date(order.createdAt).toLocaleString() : '-' }}</td>
                <td class="px-6 py-4">
                  <button v-if="canCancel(order.status)" @click="handleCancel(order.id)" class="text-xs font-bold text-red-500 hover:underline">Hủy đơn</button>
                  <span v-else class="text-slate-400">-</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.no-scrollbar::-webkit-scrollbar {
  display: none;
}
.no-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
.animate-fade-in {
  animation: fadeIn 0.4s ease-out forwards;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>

   