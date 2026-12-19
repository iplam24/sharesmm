<script setup lang="ts">
import { ref, watch, onMounted, onUnmounted } from 'vue'

const props = defineProps<{
  value: number
  duration?: number
}>()

const displayValue = ref(props.value)
let animationFrame = 0

const animateValue = (start: number, end: number, duration: number) => {
  let startTimestamp: number | null = null
  const step = (timestamp: number) => {
    if (!startTimestamp) startTimestamp = timestamp
    const progress = Math.min((timestamp - startTimestamp) / duration, 1)
    
    // easeOutExpo
    const easeProgress = progress === 1 ? 1 : 1 - Math.pow(2, -10 * progress)
    
    displayValue.value = Math.floor(start + (end - start) * easeProgress)
    
    if (progress < 1) {
      animationFrame = requestAnimationFrame(step)
    } else {
      displayValue.value = end
    }
  }
  animationFrame = requestAnimationFrame(step)
}

watch(() => props.value, (newVal, oldVal) => {
  cancelAnimationFrame(animationFrame)
  animateValue(oldVal || 0, newVal, props.duration || 1000)
})

onMounted(() => {
  if (props.value > 0) {
    animateValue(0, props.value, props.duration || 1000)
  }
})

onUnmounted(() => {
  cancelAnimationFrame(animationFrame)
})
</script>

<template>
  <span>{{ displayValue.toLocaleString() }}</span>
</template>
