import type { DirectiveBinding } from 'vue'

const handleMouseMove = (e: MouseEvent, el: HTMLElement, options: any) => {
  const rect = el.getBoundingClientRect()
  const x = e.clientX - rect.left
  const y = e.clientY - rect.top

  const xc = rect.width / 2
  const yc = rect.height / 2

  const dx = x - xc
  const dy = y - yc

  const rotateY = (dx / xc) * options.max
  const rotateX = (-dy / yc) * options.max

  el.style.transform = `perspective(${options.perspective}px) rotateX(${rotateX}deg) rotateY(${rotateY}deg) scale3d(${options.scale}, ${options.scale}, ${options.scale})`

  if (options.glare) {
    let glareEl = el.querySelector('.tilt-glare-inner') as HTMLElement
    if (glareEl) {
      const angle = Math.atan2(dy, dx) * (180 / Math.PI) - 90
      const distance = Math.sqrt(dx * dx + dy * dy)
      const maxDist = Math.sqrt(xc * xc + yc * yc)
      const opacity = (distance / maxDist) * options.maxGlare
      glareEl.style.transform = `rotate(${angle}deg) translate(-50%, -50%)`
      glareEl.style.opacity = `${opacity}`
    }
  }
}

const handleMouseLeave = (_e: MouseEvent, el: HTMLElement, options: any) => {
  el.style.transform = `perspective(${options.perspective}px) rotateX(0deg) rotateY(0deg) scale3d(1, 1, 1)`
  if (options.glare) {
    let glareEl = el.querySelector('.tilt-glare-inner') as HTMLElement
    if (glareEl) {
      glareEl.style.opacity = '0'
    }
  }
}

export const tilt = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const options = Object.assign({
      max: 15,
      perspective: 1000,
      scale: 1.05,
      speed: 300,
      glare: true,
      maxGlare: 0.3
    }, binding.value || {})

    el.style.transition = `transform ${options.speed}ms cubic-bezier(.03,.98,.52,.99)`
    el.style.transformStyle = 'preserve-3d'
    el.style.willChange = 'transform'

    if (options.glare) {
      const glareWrapper = document.createElement('div')
      glareWrapper.className = 'tilt-glare'
      glareWrapper.style.position = 'absolute'
      glareWrapper.style.top = '0'
      glareWrapper.style.left = '0'
      glareWrapper.style.width = '100%'
      glareWrapper.style.height = '100%'
      glareWrapper.style.overflow = 'hidden'
      glareWrapper.style.pointerEvents = 'none'
      glareWrapper.style.borderRadius = getComputedStyle(el).borderRadius

      const glareInner = document.createElement('div')
      glareInner.className = 'tilt-glare-inner'
      glareInner.style.position = 'absolute'
      glareInner.style.top = '50%'
      glareInner.style.left = '50%'
      glareInner.style.backgroundImage = 'linear-gradient(0deg, rgba(255,255,255,0) 0%, rgba(255,255,255,1) 100%)'
      glareInner.style.width = `${el.offsetWidth * 2}px`
      glareInner.style.height = `${el.offsetWidth * 2}px`
      glareInner.style.transform = 'rotate(180deg) translate(-50%, -50%)'
      glareInner.style.transformOrigin = '0% 0%'
      glareInner.style.opacity = '0'
      glareInner.style.transition = `opacity ${options.speed}ms cubic-bezier(.03,.98,.52,.99)`
      glareInner.style.pointerEvents = 'none'

      glareWrapper.appendChild(glareInner)
      el.appendChild(glareWrapper)
      
      // Store observer to resize glare inner
      const resizeObserver = new ResizeObserver(() => {
        glareInner.style.width = `${el.offsetWidth * 2}px`
        glareInner.style.height = `${el.offsetWidth * 2}px`
      })
      resizeObserver.observe(el)
      ;(el as any)._tiltResizeObserver = resizeObserver
    }

    const mouseMoveListener = (e: MouseEvent) => handleMouseMove(e, el, options)
    const mouseLeaveListener = (e: MouseEvent) => handleMouseLeave(e, el, options)

    el.addEventListener('mousemove', mouseMoveListener)
    el.addEventListener('mouseleave', mouseLeaveListener)
    el.addEventListener('mouseenter', () => {
      el.style.transition = 'none'
      if (options.glare) {
        let glareEl = el.querySelector('.tilt-glare-inner') as HTMLElement
        if (glareEl) glareEl.style.transition = 'none'
      }
    })

    ;(el as any)._tiltOptions = options
    ;(el as any)._tiltMouseMove = mouseMoveListener
    ;(el as any)._tiltMouseLeave = mouseLeaveListener
  },
  unmounted(el: HTMLElement) {
    if ((el as any)._tiltMouseMove) {
      el.removeEventListener('mousemove', (el as any)._tiltMouseMove)
      el.removeEventListener('mouseleave', (el as any)._tiltMouseLeave)
    }
    if ((el as any)._tiltResizeObserver) {
      ;(el as any)._tiltResizeObserver.disconnect()
    }
  }
}
