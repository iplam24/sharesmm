<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

const props = withDefaults(defineProps<{
  text: string
  initialDelay?: number // start after ms (default: 200)
  charDelay?: number    // delay between chars (default: 30ms)
  duration?: number     // transition duration (default: 500ms)
}>(), {
  initialDelay: 200,
  charDelay: 30,
  duration: 500
})

const animated = ref(false)

onMounted(() => {
  setTimeout(() => {
    animated.value = true
  }, props.initialDelay)
})

// Split the heading text by real newline or escaped \n
const lines = computed(() => {
  return props.text.split(/\r?\n|\\n/)
})

const getStaggerDelay = (lineIndex: number, charIndex: number) => {
  let accumulatedChars = 0
  for (let i = 0; i < lineIndex; i++) {
    accumulatedChars += lines.value[i].length
  }
  const totalIndex = accumulatedChars + charIndex
  return `${totalIndex * props.charDelay}ms`
}
</script>

<template>
  <div class="leading-tight">
    <div 
      v-for="(line, lineIdx) in lines" 
      :key="lineIdx" 
      class="block overflow-hidden"
    >
      <span
        v-for="(char, charIdx) in line"
        :key="charIdx"
        class="inline-block transition-all ease-out"
        :class="[
          animated 
            ? 'opacity-100 translate-x-0' 
            : 'opacity-0 -translate-x-[18px]'
        ]"
        :style="{
          transitionDuration: `${props.duration}ms`,
          transitionDelay: getStaggerDelay(lineIdx, charIdx)
        }"
      >
        <!-- Render space as \u00A0 non-breaking space -->
        {{ char === ' ' ? '\u00A0' : char }}
      </span>
    </div>
  </div>
</template>
