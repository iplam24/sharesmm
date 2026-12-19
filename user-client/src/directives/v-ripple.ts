

const handleRipple = (event: MouseEvent | TouchEvent, el: HTMLElement) => {
  const rect = el.getBoundingClientRect()
  
  let clientX, clientY
  if (event instanceof MouseEvent) {
    clientX = event.clientX
    clientY = event.clientY
  } else {
    clientX = event.touches[0].clientX
    clientY = event.touches[0].clientY
  }
  
  const x = clientX - rect.left
  const y = clientY - rect.top
  
  const circle = document.createElement('span')
  const diameter = Math.max(rect.width, rect.height)
  const radius = diameter / 2
  
  circle.style.width = circle.style.height = `${diameter}px`
  circle.style.left = `${x - radius}px`
  circle.style.top = `${y - radius}px`
  circle.classList.add('ripple-effect')
  
  const existingRipple = el.querySelector('.ripple-effect')
  if (existingRipple) {
    existingRipple.remove()
  }
  
  el.appendChild(circle)
  
  setTimeout(() => {
    circle.remove()
  }, 600)
}

export const rippleDirective = {
  mounted(el: HTMLElement) {
    el.classList.add('ripple-container')
    el.addEventListener('mousedown', (e) => handleRipple(e, el))
    el.addEventListener('touchstart', (e) => handleRipple(e, el), { passive: true })
  },
  unmounted(el: HTMLElement) {
    // Event listeners are automatically removed when elements are garbage collected
    // but we can manually remove them if we stored references.
    // For simplicity, we just clean up classes
    el.classList.remove('ripple-container')
  }
}
