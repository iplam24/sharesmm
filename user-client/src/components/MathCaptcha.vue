<script setup lang="ts">
import { ref, onMounted } from 'vue'

const emit = defineEmits<{
  (e: 'verify', success: boolean): void
}>()

const num1 = ref(0)
const num2 = ref(0)
const answer = ref('')
const error = ref(false)

const generateMath = () => {
  num1.value = Math.floor(Math.random() * 10) + 1
  num2.value = Math.floor(Math.random() * 10) + 1
  answer.value = ''
  error.value = false
  emit('verify', false) // Reset validation
}

const checkAnswer = () => {
  if (answer.value === '') return
  const isCorrect = parseInt(answer.value) === num1.value + num2.value
  if (isCorrect) {
    error.value = false
    emit('verify', true)
  } else {
    error.value = true
    emit('verify', false)
  }
}

onMounted(() => {
  generateMath()
})
</script>

<template>
  <div class="p-4 bg-slate-50 border border-slate-200 rounded-xl space-y-3">
    <div class="flex items-center justify-between">
      <label class="text-sm font-bold text-slate-700">Mã bảo vệ (Bắt buộc)</label>
      <button type="button" @click="generateMath" class="text-xs text-blue-600 hover:underline">Đổi mã khác</button>
    </div>
    
    <div class="flex items-center gap-3">
      <div class="flex-1 flex items-center justify-center bg-slate-200 rounded-lg h-12 text-xl font-black text-slate-800 tracking-widest select-none">
        {{ num1 }} + {{ num2 }} = ?
      </div>
      <div class="flex-1">
        <input 
          v-model="answer" 
          @input="checkAnswer"
          type="number" 
          placeholder="Nhập kết quả" 
          class="w-full h-12 px-4 rounded-lg border border-slate-300 focus:border-blue-500 focus:ring-2 focus:ring-blue-200 outline-none transition-all font-bold text-center text-lg"
          :class="{ 'border-rose-500 bg-rose-50 focus:ring-rose-200 text-rose-600': error, 'border-emerald-500 bg-emerald-50 focus:ring-emerald-200 text-emerald-600': parseInt(answer) === num1 + num2 }"
        >
      </div>
    </div>
    <p v-if="error" class="text-xs text-rose-500 font-medium text-center">Kết quả không đúng, vui lòng thử lại!</p>
    <p v-if="parseInt(answer) === num1 + num2" class="text-xs text-emerald-600 font-medium text-center">Xác thực thành công!</p>
  </div>
</template>
