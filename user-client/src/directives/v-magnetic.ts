import type { DirectiveBinding } from 'vue'

const handleMouseMove = (e: MouseEvent, el: HTMLElement, strength: number = 0.5) => {
  const rect = el.getBoundingClientRect()
  const x = e.clientX - rect.left - rect.width / 2
  const y = e.clientY - rect.top - rect.height / 2
  
  el.style.transform = `translate(${x * strength}px, ${y * strength}px)`
}

const handleMouseLeave = (el: HTMLElement) => {
  el.style.transform = `translate(0px, 0px)`
}

export const magnetic = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const strength = binding.value || 0.4
    el.style.transition = 'transform 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275)'
    
    // Add magnetic class for global styling if needed
    el.classList.add('magnetic-el')

    el._magneticMouseMove = (e: MouseEvent) => handleMouseMove(e, el, strength)
    el._magneticMouseLeave = () => handleMouseLeave(el)

    el.addEventListener('mousemove', el._magneticMouseMove)
    el.addEventListener('mouseleave', el._magneticMouseLeave)
  },
  unmounted(el: HTMLElement) {
    if (el._magneticMouseMove) {
      el.removeEventListener('mousemove', el._magneticMouseMove)
    }
    if (el._magneticMouseLeave) {
      el.removeEventListener('mouseleave', el._magneticMouseLeave)
    }
  }
}

// extend HTMLElement to avoid TS errors
declare global {
  interface HTMLElement {
    _magneticMouseMove?: (e: MouseEvent) => void;
    _magneticMouseLeave?: () => void;
  }
}
