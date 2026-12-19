<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'

const cursorRef = ref<HTMLElement | null>(null)
const ringRef = ref<HTMLElement | null>(null)

let mouseX = window.innerWidth / 2
let mouseY = window.innerHeight / 2
let ringX = window.innerWidth / 2
let ringY = window.innerHeight / 2
let isHovering = false

let rafId = 0

let isMouseDown = false

const onMouseMove = (e: MouseEvent) => {
  mouseX = e.clientX
  mouseY = e.clientY

  // Detect hover on clickable elements
  const target = e.target as HTMLElement
  const isClickable = target.closest('a, button, input, select, textarea, .cursor-pointer, .nav-link')
  isHovering = !!isClickable
}

const onMouseDown = () => {
  isMouseDown = true
}

const onMouseUp = () => {
  isMouseDown = false
}

const tick = () => {
  if (cursorRef.value) {
    const cursorScale = isMouseDown ? 0.75 : 1
    cursorRef.value.style.transform = `translate3d(${mouseX}px, ${mouseY}px, 0) scale(${cursorScale})`
  }

  // Lò xo vật lý (Spring physics) cho vòng ngoài
  const dx = mouseX - ringX
  const dy = mouseY - ringY
  ringX += dx * 0.25 // Tăng tốc độ lò xo để đỡ có cảm giác trễ
  ringY += dy * 0.25

  if (ringRef.value) {
    let scale = isHovering ? 1.5 : 1
    if (isMouseDown) scale = 0.5
    
    const opacity = isHovering ? 0.3 : (isMouseDown ? 0.5 : 0.8)
    ringRef.value.style.transform = `translate3d(${ringX}px, ${ringY}px, 0) scale(${scale})`
    ringRef.value.style.opacity = opacity.toString()
    ringRef.value.style.borderColor = isMouseDown ? '#60a5fa' : ''
  }

  rafId = requestAnimationFrame(tick)
}

onMounted(() => {
  // Hide default cursor
  document.documentElement.style.cursor = 'none'
  const style = document.createElement('style')
  style.id = 'hide-cursor'
  style.innerHTML = `* { cursor: none !important; }`
  document.head.appendChild(style)

  window.addEventListener('mousemove', onMouseMove)
  window.addEventListener('mousedown', onMouseDown)
  window.addEventListener('mouseup', onMouseUp)
  rafId = requestAnimationFrame(tick)
})

onUnmounted(() => {
  document.documentElement.style.cursor = ''
  const style = document.getElementById('hide-cursor')
  if (style) style.remove()

  window.removeEventListener('mousemove', onMouseMove)
  window.removeEventListener('mousedown', onMouseDown)
  window.removeEventListener('mouseup', onMouseUp)
  cancelAnimationFrame(rafId)
})
</script>

<template>
  <div class="hidden lg:block">
    <!-- Chấm bên trong -->
    <div 
      ref="cursorRef"
      class="fixed top-0 left-0 w-2.5 h-2.5 bg-blue-600 dark:bg-blue-500 rounded-full pointer-events-none z-[9999] -ml-[5px] -mt-[5px] dark:mix-blend-screen shadow-[0_0_10px_rgba(59,130,246,0.6)] dark:shadow-[0_0_10px_#3b82f6]"
    ></div>
    
    <!-- Vòng ngoài có lò xo -->
    <div 
      ref="ringRef"
      class="fixed top-0 left-0 w-10 h-10 border-2 border-indigo-500/60 dark:border-indigo-400/80 rounded-full pointer-events-none z-[9998] -ml-[20px] -mt-[20px] transition-colors duration-200 dark:mix-blend-screen shadow-[0_0_15px_rgba(99,102,241,0.3)] dark:shadow-[0_0_15px_rgba(99,102,241,0.5)]"
      style="will-change: transform"
    ></div>
  </div>
</template>
