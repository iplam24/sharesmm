<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'

const canvasRef = ref<HTMLCanvasElement | null>(null)
let ctx: CanvasRenderingContext2D | null = null

interface Particle {
  x: number
  y: number
  vx: number
  vy: number
  radius: number
  color: string
}

let particles: Particle[] = []
let animationId = 0
let width = 0
let height = 0
let mouseX = -1000
let mouseY = -1000

const initCanvas = () => {
  if (!canvasRef.value) return
  ctx = canvasRef.value.getContext('2d')
  if (!ctx) return

  width = window.innerWidth
  height = window.innerHeight
  canvasRef.value.width = width
  canvasRef.value.height = height

  particles = []
  const particleCount = Math.floor((width * height) / 15000)
  const colors = ['#6366f1', '#3b82f6', '#8b5cf6', '#14b8a6']

  for (let i = 0; i < particleCount; i++) {
    particles.push({
      x: Math.random() * width,
      y: Math.random() * height,
      vx: (Math.random() - 0.5) * 0.8,
      vy: (Math.random() - 0.5) * 0.8,
      radius: Math.random() * 2 + 0.5,
      color: colors[Math.floor(Math.random() * colors.length)]
    })
  }
}

const draw = () => {
  if (!ctx) return
  ctx.clearRect(0, 0, width, height)

  for (let i = 0; i < particles.length; i++) {
    const p = particles[i]

    // Update position
    p.x += p.vx
    p.y += p.vy

    // Bounce off walls
    if (p.x < 0 || p.x > width) p.vx *= -1
    if (p.y < 0 || p.y > height) p.vy *= -1

    // Mouse interaction
    const dx = mouseX - p.x
    const dy = mouseY - p.y
    const dist = Math.sqrt(dx * dx + dy * dy)
    
    if (dist < 150) {
      // Repel from mouse slightly
      const force = (150 - dist) / 150
      p.x -= (dx / dist) * force * 1.5
      p.y -= (dy / dist) * force * 1.5
      
      // Draw line to mouse
      ctx.beginPath()
      ctx.strokeStyle = `rgba(99, 102, 241, ${force * 0.2})`
      ctx.lineWidth = 1
      ctx.moveTo(p.x, p.y)
      ctx.lineTo(mouseX, mouseY)
      ctx.stroke()
    }

    // Draw lines to nearby particles
    for (let j = i + 1; j < particles.length; j++) {
      const p2 = particles[j]
      const pdx = p.x - p2.x
      const pdy = p.y - p2.y
      const pdist = Math.sqrt(pdx * pdx + pdy * pdy)
      
      if (pdist < 100) {
        ctx.beginPath()
        ctx.strokeStyle = `rgba(99, 102, 241, ${(100 - pdist) / 100 * 0.15})`
        ctx.lineWidth = 0.5
        ctx.moveTo(p.x, p.y)
        ctx.lineTo(p2.x, p2.y)
        ctx.stroke()
      }
    }

    // Draw particle
    ctx.beginPath()
    ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2)
    ctx.fillStyle = p.color
    ctx.fill()
  }

  animationId = requestAnimationFrame(draw)
}

const onMouseMove = (e: MouseEvent) => {
  mouseX = e.clientX
  mouseY = e.clientY
}

const onMouseLeave = () => {
  mouseX = -1000
  mouseY = -1000
}

const onResize = () => {
  initCanvas()
}

onMounted(() => {
  initCanvas()
  draw()
  window.addEventListener('resize', onResize)
  window.addEventListener('mousemove', onMouseMove)
  window.addEventListener('mouseout', onMouseLeave)
})

onUnmounted(() => {
  cancelAnimationFrame(animationId)
  window.removeEventListener('resize', onResize)
  window.removeEventListener('mousemove', onMouseMove)
  window.removeEventListener('mouseout', onMouseLeave)
})
</script>

<template>
  <canvas 
    ref="canvasRef" 
    class="fixed inset-0 pointer-events-none z-[-1] opacity-60"
  ></canvas>
</template>
