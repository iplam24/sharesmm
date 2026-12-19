<script setup lang="ts">
import { ref, onMounted } from 'vue'

const props = withDefaults(defineProps<{
  delay?: number       // delay in ms
  duration?: number    // duration in ms
}>(), {
  delay: 0,
  duration: 1000
})

const isVisible = ref(false)

onMounted(() => {
  setTimeout(() => {
    isVisible.value = true
  }, props.delay)
})
</script>

<template>
  <div
    class="transition-opacity ease-[cubic-bezier(0.4,0,0.2,1)]"
    :class="isVisible ? 'opacity-100' : 'opacity-0'"
    :style="{ transitionDuration: `${props.duration}ms` }"
  >
    <slot />
  </div>
</template>
