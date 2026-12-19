<template>
  <div class="min-h-screen w-full flex bg-white">
    <router-view v-slot="{ Component }">
      <transition name="fade" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </div>
</template>

<style scoped>
.auth-bg {
  background:
    radial-gradient(700px 350px at 15% 0%, rgba(56, 189, 248, 0.25), transparent 60%),
    radial-gradient(700px 350px at 85% 100%, rgba(14, 116, 144, 0.18), transparent 60%),
    #f8fafc;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}
</style>
