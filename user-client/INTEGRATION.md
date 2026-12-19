# Integrating VEX Hero Section into Vue 3 & Tailwind v4

This guide explains how to integrate the VEX Hero section into the existing Vue 3, TypeScript, Vite, and Tailwind CSS v4 codebase.

---

## 1. Typography Integration

### A. Google Font Import
Add the following `<link>` tags to the `<head>` of your `index.html` file to import the Inter font:

```html
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600&display=swap" rel="stylesheet">
```

### B. Global CSS Setup (Tailwind v4 Configuration)
Update `src/style.css` (or your main CSS stylesheet) to configure the Inter font family globally and add liquid-glass style overrides:

```css
@import "tailwindcss";

/* Configure Tailwind v4 Theme Font Sans */
@theme {
  --font-sans: 'Inter', sans-serif;
}

/* Global Font Smoothing and Base Styles */
body {
  font-family: 'Inter', sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* Liquid Glass CSS */
.liquid-glass {
  background: rgba(0, 0, 0, 0.4);
  background-blend-mode: luminosity;
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
  border: none;
  box-shadow: inset 0 1px 1px rgba(255, 255, 255, 0.1);
  position: relative;
  overflow: hidden;
}

.liquid-glass::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  padding: 1.4px;
  background: linear-gradient(180deg,
    rgba(255,255,255,0.3) 0%, rgba(255,255,255,0.1) 20%,
    rgba(255,255,255,0) 40%, rgba(255,255,255,0) 60%,
    rgba(255,255,255,0.1) 80%, rgba(255,255,255,0.3) 100%);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  pointer-events: none;
}
```

---

## 2. Core Animation Components (Vue 3 Equivalents)

### A. `FadeIn.vue`
A wrapper component that transitions from `opacity-0` to `opacity-100` after a configurable delay using Vue state and native CSS transitions.

Create `src/components/FadeIn.vue`:
```vue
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
    :class="[
      'transition-opacity ease-out',
      isVisible ? 'opacity-100' : 'opacity-0'
    ]"
    :style="{ transitionDuration: `${props.duration}ms` }"
  >
    <slot />
  </div>
</template>
```

### B. `AnimatedHeading.vue`
Splits text by `\n` into lines, and then into individual characters. Animates each character with a stagger delay using CSS transition triggers.

Create `src/components/AnimatedHeading.vue`:
```vue
<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

const props = withDefaults(defineProps<{
  text: string
  initialDelay?: number // start after ms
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

// Split by literal \n
const lines = computed(() => props.text.split('\n'))

// Precompute line lengths to correctly stagger across line wraps
const lineLengths = computed(() => lines.value.map(line => line.length))

const getStaggerDelay = (lineIndex: number, charIndex: number) => {
  // Stagger formula: (lineIndex * lineLength * charDelay) + (charIndex * charDelay)
  let accumulatedChars = 0
  for (let i = 0; i < lineIndex; i++) {
    accumulatedChars += lineLengths.value[i]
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
```

---

## 3. Hero Layout Integration

Use this layout to display the VEX Hero Section at any route (e.g. `src/views/LandingView.vue`).

```vue
<script setup lang="ts">
import AnimatedHeading from '../components/AnimatedHeading.vue'
import FadeIn from '../components/FadeIn.vue'
</script>

<template>
  <div class="relative min-h-screen w-full overflow-hidden bg-black text-white flex flex-col justify-between">
    <!-- 1. Video Background (Raw background, no dimming overlay) -->
    <video
      class="absolute inset-0 w-full h-full object-cover z-0"
      src="https://d8j0ntlcm91z4.cloudfront.net/user_38xzZboKViGWJOttwIXH07lWA1P/hf_20260403_050628_c4e32401-fab4-4a27-b7a8-6e9291cd5959.mp4"
      autoplay
      loop
      muted
      playsinline
    ></video>

    <!-- 2. Navbar -->
    <header class="relative z-10 px-6 md:px-12 lg:px-16 pt-6">
      <nav class="liquid-glass rounded-xl px-4 py-2 flex items-center justify-between">
        <!-- Left: Logo -->
        <span class="text-2xl font-semibold tracking-tight">VEX</span>

        <!-- Center Links (Desktop only) -->
        <div class="hidden md:flex items-center gap-8">
          <a href="#" class="text-sm transition-colors hover:text-gray-300">Story</a>
          <a href="#" class="text-sm transition-colors hover:text-gray-300">Investing</a>
          <a href="#" class="text-sm transition-colors hover:text-gray-300">Building</a>
          <a href="#" class="text-sm transition-colors hover:text-gray-300">Advisory</a>
        </div>

        <!-- Right: CTA -->
        <button class="bg-white text-black px-6 py-2 rounded-lg text-sm font-medium transition-colors hover:bg-gray-100">
          Start a Chat
        </button>
      </nav>
    </header>

    <!-- 3. Hero Content (Aligned to the bottom) -->
    <main class="relative z-10 px-6 md:px-12 lg:px-16 flex-1 flex flex-col justify-end pb-12 lg:pb-16">
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-8 lg:items-end">
        
        <!-- Left Column: Heading, Subheading & Actions -->
        <div>
          <!-- Character-by-character animated heading -->
          <h1 class="text-4xl md:text-5xl lg:text-6xl xl:text-7xl font-normal mb-4" style="letter-spacing: -0.04em;">
            <AnimatedHeading 
              text="Shaping tomorrow\nwith vision and action." 
              :initial-delay="200" 
              :char-delay="30" 
              :duration="500" 
            />
          </h1>

          <!-- FadeIn Subheading -->
          <FadeIn :delay="800" :duration="1000">
            <p class="text-base md:text-lg text-gray-300 mb-5">
              We back visionaries and craft ventures that define what comes next.
            </p>
          </FadeIn>

          <!-- FadeIn Actions -->
          <FadeIn :delay="1200" :duration="1000">
            <div class="flex flex-wrap gap-4">
              <button class="bg-white text-black px-8 py-3 rounded-lg font-medium transition-colors hover:bg-gray-100">
                Start a Chat
              </button>
              <button class="liquid-glass border border-white/20 text-white px-8 py-3 rounded-lg font-medium transition-all hover:bg-white hover:text-black">
                Explore Now
              </button>
            </div>
          </FadeIn>
        </div>

        <!-- Right Column: Tag Card -->
        <div class="flex items-end justify-start lg:justify-end">
          <FadeIn :delay="1400" :duration="1000">
            <div class="liquid-glass border border-white/20 px-6 py-3 rounded-xl">
              <span class="text-lg md:text-xl lg:text-2xl font-light">
                Investing. Building. Advisory.
              </span>
            </div>
          </FadeIn>
        </div>

      </div>
    </main>
  </div>
</template>
```
