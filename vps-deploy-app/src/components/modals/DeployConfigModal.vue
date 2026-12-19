<template>
  <div v-if="store.showConfigModal" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 animate-fade-in">
    <div class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 w-full max-w-2xl rounded-2xl shadow-xl flex flex-col max-h-[85vh] overflow-hidden animate-scale-in relative">

      <!-- Loading Overlay inside Modal -->
      <div v-if="store.configLoading" class="absolute inset-0 bg-white/80 dark:bg-[#111111]/80 backdrop-blur-sm z-50 flex flex-col items-center justify-center">
        <svg class="animate-spin h-10 w-10 text-blue-600 dark:text-blue-400 mb-4" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
        <p class="text-sm font-bold text-slate-700 dark:text-slate-200">Đang xử lý dữ liệu...</p>
      </div>

      <!-- Modal Header -->
      <div class="flex items-center justify-between p-6 border-b border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-[#0A0A0A]">
        <div>
          <h2 class="text-xl font-bold text-slate-900 dark:text-white flex items-center gap-2">
            Triển khai:
            <span class="text-blue-600 dark:text-blue-400">{{ store.selectedRepo?.name }}</span>
          </h2>
          <!-- Step Indicators -->
          <div class="flex items-center gap-1 mt-3">
            <template v-for="(label, idx) in stepLabels" :key="idx">
              <div class="flex items-center gap-1.5">
                <span :class="store.wizardStep >= idx + 1 ? 'bg-blue-600 text-white' : 'bg-slate-200 dark:bg-slate-800 text-slate-500'"
                  class="w-6 h-6 rounded-full flex items-center justify-center text-xs font-bold transition-all duration-300">
                  {{ idx + 1 }}
                </span>
                <div v-if="idx < stepLabels.length - 1" :class="store.wizardStep >= idx + 2 ? 'bg-blue-600' : 'bg-slate-200 dark:bg-slate-800'" class="w-6 h-1 rounded-full transition-all duration-300"></div>
              </div>
            </template>
          </div>
          <p class="text-xs text-slate-500 mt-1.5">{{ stepLabels[store.wizardStep - 1] }}</p>
        </div>
        <button @click="emit('closeConfig')" class="w-8 h-8 flex items-center justify-center rounded-full bg-slate-100 dark:bg-slate-800 text-slate-500 hover:text-slate-900 dark:text-slate-400 dark:hover:text-white hover:bg-slate-200 dark:hover:bg-slate-700 transition-all">
          <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
        </button>
      </div>

      <!-- Modal Body -->
      <div class="p-6 overflow-y-auto flex-1 custom-scrollbar">

        <!-- STEP 1: Branch & Directory -->
        <div v-if="store.wizardStep === 1">
          <div class="mb-6">
            <label class="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">Nhánh (Branch)</label>
            <select
              v-model="store.selectedBranch"
              @change="emit('selectBranch', store.selectedBranch)"
              class="w-full bg-slate-50 dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-lg px-4 py-2.5 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-black dark:focus:ring-white transition-shadow appearance-none"
            >
              <option v-for="b in store.branches" :key="b.name" :value="b.name">{{ b.name }}</option>
            </select>
          </div>

          <div>
            <label class="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">Thư mục gốc (Root Directory)</label>
            <p class="text-xs text-slate-500 mb-3">Chọn thư mục chứa mã nguồn chính của bạn.</p>

            <div class="border border-slate-200 dark:border-slate-800 rounded-lg overflow-hidden bg-slate-50 dark:bg-[#111111]">
              <!-- Breadcrumb -->
              <div class="px-4 py-2.5 bg-slate-100 dark:bg-[#1A1A1A] border-b border-slate-200 dark:border-slate-800 flex items-center gap-2 text-sm text-slate-600 dark:text-slate-300">
                <button @click="store.currentPath ? emit('selectBranch', store.selectedBranch) : null" class="hover:text-black dark:hover:text-white font-medium">Root</button>
                <template v-if="store.currentPath">
                  <span>/</span>
                  <span class="font-medium text-black dark:text-white">{{ store.currentPath }}</span>
                </template>
              </div>

              <!-- Directory List -->
              <div class="max-h-60 overflow-y-auto custom-scrollbar p-2 relative">
                <div v-if="store.currentPath" @click="emit('navigateUp')" class="flex items-center gap-3 px-3 py-2 rounded-md hover:bg-slate-200 dark:hover:bg-slate-800 cursor-pointer text-slate-600 dark:text-slate-300 transition-colors">
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M11 17l-5-5 5-5"></path><path d="M18 17l-5-5 5-5"></path></svg>
                  <span class="text-sm font-medium">.. (Quay lại)</span>
                </div>

                <div v-if="store.directories.length === 0 && !store.configLoading" class="p-4 text-center text-sm text-slate-500">
                  Không tìm thấy thư mục con nào.
                </div>
                <div
                  v-for="dir in store.directories" :key="dir.path"
                  @click="dir.type === 'dir' ? emit('navigateToDir', dir.name) : null"
                  :class="dir.type === 'dir' ? 'cursor-pointer hover:bg-slate-200 dark:hover:bg-slate-800' : 'opacity-70 cursor-default'"
                  class="flex items-center gap-3 px-3 py-2 rounded-md text-slate-700 dark:text-slate-200 transition-colors group"
                >
                  <svg v-if="dir.type === 'dir'" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-blue-400 shrink-0"><path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"></path></svg>
                  <svg v-else-if="dir.name.endsWith('.js') || dir.name.endsWith('.ts') || dir.name.endsWith('.vue')" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-yellow-500 shrink-0"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path><polyline points="14 2 14 8 20 8"></polyline><line x1="16" y1="13" x2="8" y2="13"></line><line x1="16" y1="17" x2="8" y2="17"></line><polyline points="10 9 9 9 8 9"></polyline></svg>
                  <svg v-else-if="dir.name.endsWith('.json') || dir.name.endsWith('.yml') || dir.name.endsWith('.yaml') || dir.name.endsWith('.xml') || dir.name.endsWith('.env')" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-emerald-500 shrink-0"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path><polyline points="14 2 14 8 20 8"></polyline><line x1="12" y1="18" x2="12" y2="12"></line><line x1="9" y1="15" x2="15" y2="15"></line></svg>
                  <svg v-else xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-slate-400 shrink-0"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path><polyline points="14 2 14 8 20 8"></polyline></svg>

                  <span class="text-sm truncate">{{ dir.name }}</span>
                  <svg v-if="dir.type === 'dir'" xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="ml-auto opacity-0 group-hover:opacity-100 transition-opacity shrink-0"><polyline points="9 18 15 12 9 6"></polyline></svg>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- STEP 2: Platform -->
        <div v-if="store.wizardStep === 2" class="space-y-6 animate-fade-in-up">
          <div>
            <h3 class="text-lg font-semibold text-slate-900 dark:text-white mb-1">Môi trường (Platform)</h3>
            <p class="text-sm text-slate-500">Hệ thống đã tự động nhận diện Framework. Bạn có thể thay đổi nếu sai.</p>
          </div>

          <div class="grid grid-cols-2 md:grid-cols-4 gap-3">
            <div @click="store.platform = 'Vue'; store.platformVersion = '20'"
              :class="store.platform.includes('Vue') || store.platform.includes('React') || store.platform.includes('Angular') ? 'border-black dark:border-white bg-slate-50 dark:bg-white/5' : 'border-slate-200 dark:border-slate-800 hover:border-slate-300 dark:hover:border-slate-700'"
              class="border rounded-xl p-3 cursor-pointer transition-all flex flex-col items-center justify-center gap-2 text-center">
              <div class="w-10 h-10 rounded-full bg-blue-500/20 flex items-center justify-center text-blue-500">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 12h4l2-9 5 18 2-9h5"/></svg>
              </div>
              <div class="font-medium text-xs text-slate-900 dark:text-white">Frontend<br/>(Vue/React)</div>
            </div>

            <div @click="store.platform = 'Node.js'; store.platformVersion = '20'"
              :class="store.platform.includes('Node') || store.platform.includes('Express') ? 'border-black dark:border-white bg-slate-50 dark:bg-white/5' : 'border-slate-200 dark:border-slate-800 hover:border-slate-300 dark:hover:border-slate-700'"
              class="border rounded-xl p-3 cursor-pointer transition-all flex flex-col items-center justify-center gap-2 text-center">
              <div class="w-10 h-10 rounded-full bg-emerald-500/20 flex items-center justify-center text-emerald-500">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/></svg>
              </div>
              <div class="font-medium text-xs text-slate-900 dark:text-white">Node.js<br/>(Backend)</div>
            </div>

            <div @click="store.platform = 'Spring Boot'; store.platformVersion = '17'"
              :class="store.platform.includes('Spring') || store.platform.includes('Java') ? 'border-black dark:border-white bg-slate-50 dark:bg-white/5' : 'border-slate-200 dark:border-slate-800 hover:border-slate-300 dark:hover:border-slate-700'"
              class="border rounded-xl p-3 cursor-pointer transition-all flex flex-col items-center justify-center gap-2 text-center">
              <div class="w-10 h-10 rounded-full bg-red-500/20 flex items-center justify-center text-red-500">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="12 2 22 8.5 22 15.5 12 22 2 15.5 2 8.5 12 2"></polygon><line x1="12" y1="22" x2="12" y2="15.5"></line><polyline points="22 8.5 12 15.5 2 8.5"></polyline><polyline points="2 15.5 12 8.5 22 15.5"></polyline><line x1="12" y1="2" x2="12" y2="8.5"></line></svg>
              </div>
              <div class="font-medium text-xs text-slate-900 dark:text-white">Java<br/>(Spring Boot)</div>
            </div>

            <div @click="store.platform = 'PHP (Laravel)'; store.platformVersion = '8.2'"
              :class="store.platform.includes('PHP') || store.platform.includes('Laravel') ? 'border-black dark:border-white bg-slate-50 dark:bg-white/5' : 'border-slate-200 dark:border-slate-800 hover:border-slate-300 dark:hover:border-slate-700'"
              class="border rounded-xl p-3 cursor-pointer transition-all flex flex-col items-center justify-center gap-2 text-center">
              <div class="w-10 h-10 rounded-full bg-indigo-500/20 flex items-center justify-center text-indigo-500">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path></svg>
              </div>
              <div class="font-medium text-xs text-slate-900 dark:text-white">PHP<br/>(Raw/Laravel)</div>
            </div>
          </div>

          <div class="mt-4">
            <label class="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-1.5">Phiên bản tối thiểu (Min Version)</label>
            <input v-model="store.platformVersion" type="text" :placeholder="(store.platform.includes('Spring') || store.platform.includes('Java')) ? 'Ví dụ: 17, 21, 24...' : (store.platform.includes('PHP') || store.platform.includes('Laravel') ? 'Ví dụ: 8.2, 8.1, 8.0...' : 'Ví dụ: 20, 22, 24...')" class="w-full bg-slate-50 dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-lg px-4 py-2 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-black dark:focus:ring-white">
            <p class="text-xs text-slate-500 mt-1">Hệ thống sẽ kiểm tra VPS, nếu đã có bản cao hơn hoặc bằng bản này, hệ thống sẽ bỏ qua cài đặt.</p>
          </div>

          <div class="space-y-2">
            <label class="text-sm font-medium text-slate-700 dark:text-slate-300">Port chạy ứng dụng (Không bắt buộc)</label>
            <input v-model="store.appPort" type="number" :placeholder="(store.platform.includes('Spring') || store.platform.includes('Java')) ? 'Ví dụ: 8080' : (store.platform.includes('PHP') || store.platform.includes('Laravel') ? 'Ví dụ: 8000' : 'Ví dụ: 3000')" class="w-full bg-slate-50 dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-lg px-4 py-2 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-black dark:focus:ring-white">
          </div>
        </div>

        <!-- STEP 3: VPS Info -->
        <div v-if="store.wizardStep === 3" class="space-y-5 animate-fade-in-up">
          <div>
            <h3 class="text-lg font-semibold text-slate-900 dark:text-white mb-1">Máy chủ VPS</h3>
            <p class="text-sm text-slate-500">Hệ thống sẽ SSH vào VPS để thiết lập môi trường.</p>
          </div>

          <div v-if="store.savedServers && store.savedServers.length > 0">
            <label class="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-1.5">Chọn máy chủ đã lưu</label>
            <select @change="selectSavedServer($event)" class="w-full bg-slate-50 dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-lg px-4 py-2 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-black dark:focus:ring-white">
              <option value="">-- Nhập máy chủ mới --</option>
              <option v-for="(server, index) in store.savedServers" :key="index" :value="index">
                {{ server.name ? server.name + ' (' + server.user + '@' + server.ip + ')' : server.user + '@' + server.ip }}
              </option>
            </select>
          </div>

          <div>
            <label class="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-1.5">Địa chỉ IP / Hostname</label>
            <input v-model="store.vpsIp" type="text" placeholder="Ví dụ: 192.168.1.100" class="w-full bg-slate-50 dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-lg px-4 py-2 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-black dark:focus:ring-white">
          </div>
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-1.5">User</label>
              <input v-model="store.vpsUser" type="text" placeholder="root" class="w-full bg-slate-50 dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-lg px-4 py-2 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-black dark:focus:ring-white">
            </div>
            <div>
              <label class="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-1.5">Password</label>
              <input v-model="store.vpsPassword" type="password" placeholder="••••••••" class="w-full bg-slate-50 dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-lg px-4 py-2 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-black dark:focus:ring-white">
            </div>
          </div>

          <div>
            <label class="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-1.5">Tên Deploy Key (hiển thị trên GitHub)</label>
            <input v-model="store.deployKeyTitle" type="text" :placeholder="store.vpsIp ? 'VPS Deploy - ' + store.vpsIp : 'Ví dụ: VPS Production 1'" class="w-full bg-slate-50 dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-lg px-4 py-2 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-black dark:focus:ring-white">
            <p class="text-xs text-slate-500 mt-1">Để trống hệ thống sẽ tự động tạo tên: <strong>VPS Deploy - {{ store.vpsIp || 'IP' }}</strong></p>
          </div>

          <div class="p-4 bg-amber-50 dark:bg-amber-900/10 border border-amber-200 dark:border-amber-900/30 rounded-lg flex items-start gap-3 mt-4">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-amber-500 shrink-0 mt-0.5"><path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path><line x1="12" y1="9" x2="12" y2="13"></line><line x1="12" y1="17" x2="12.01" y2="17"></line></svg>
            <p class="text-xs text-amber-800 dark:text-amber-400">Thông tin máy chủ chỉ được sử dụng để SSH và sẽ được lưu tạm thời. Hãy đảm bảo mật khẩu chính xác.</p>
          </div>
        </div>

        <!-- STEP 4: Database Info -->
        <div v-if="store.wizardStep === 4" class="space-y-5 animate-fade-in-up">
          <div>
            <h3 class="text-lg font-semibold text-slate-900 dark:text-white mb-1">Cơ sở dữ liệu (Database)</h3>
            <p class="text-sm text-slate-500">Cấu hình Database sẽ tự động được thiết lập trên VPS (bỏ qua nếu chỉ deploy Frontend).</p>
          </div>

          <div>
            <label class="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-1.5">Loại Database</label>
            <select v-model="store.dbType" class="w-full bg-slate-50 dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-lg px-4 py-2 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-black dark:focus:ring-white">
              <option value="None">Không sử dụng Database (Chỉ Deploy Code)</option>
              <option value="MySQL">MySQL</option>
              <option value="PostgreSQL">PostgreSQL</option>
              <option value="MongoDB">MongoDB</option>
            </select>
          </div>

          <div v-if="store.dbType !== 'None'" class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-1.5">Tên Database (DB Name)</label>
              <input v-model="store.dbName" type="text" placeholder="Ví dụ: myapp_db" class="w-full bg-slate-50 dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-lg px-4 py-2 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-black dark:focus:ring-white">
            </div>
            <div>
              <label class="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-1.5">User Database</label>
              <input v-model="store.dbUsername" type="text" placeholder="Ví dụ: myuser" class="w-full bg-slate-50 dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-lg px-4 py-2 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-black dark:focus:ring-white">
            </div>
            <div class="col-span-2">
              <label class="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-1.5">Mật khẩu (DB Password)</label>
              <input v-model="store.dbPassword" type="password" placeholder="••••••••" class="w-full bg-slate-50 dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-lg px-4 py-2 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-black dark:focus:ring-white">
            </div>
          </div>

          <div v-if="store.dbType !== 'None'" class="mt-4">
            <label class="flex items-center gap-3 cursor-pointer">
              <input v-model="store.dbPublicAccess" type="checkbox" class="w-5 h-5 rounded border-slate-300 text-black dark:text-white focus:ring-black dark:focus:ring-white dark:bg-[#111111] dark:border-slate-800">
              <span class="text-sm font-medium text-slate-700 dark:text-slate-300">Mở Port 3306 (Public Access)</span>
            </label>
          </div>

          <div v-if="store.dbType !== 'None'" class="p-4 bg-blue-50 dark:bg-blue-900/10 border border-blue-200 dark:border-blue-900/30 rounded-lg flex items-start gap-3 mt-4">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-blue-500 shrink-0 mt-0.5"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="16" x2="12" y2="12"></line><line x1="12" y1="8" x2="12.01" y2="8"></line></svg>
            <p class="text-xs text-blue-800 dark:text-blue-400 font-medium">DB Name và Mật khẩu phải giống hệt cấu hình trong mã nguồn (.env hoặc application.yml).</p>
          </div>

          <div v-else class="p-4 bg-slate-100 dark:bg-slate-800/50 border border-slate-200 dark:border-slate-700/50 rounded-lg flex items-start gap-3 mt-4">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-slate-500 shrink-0 mt-0.5"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>
            <p class="text-xs text-slate-600 dark:text-slate-400 font-medium">Không sử dụng Database. Hệ thống sẽ chỉ lấy mã nguồn, build và deploy.</p>
          </div>
        </div>

        <!-- STEP 5: CI/CD & Auto Nginx (Premium) -->
        <div v-if="store.wizardStep === 5" class="space-y-5 animate-fade-in-up">
          <div>
            <h3 class="text-lg font-semibold text-slate-900 dark:text-white mb-1">CI/CD & Tự động hóa</h3>
            <p class="text-sm text-slate-500">
              <template v-if="!store.isPremium">
                Tính năng này chỉ dành cho <span class="font-semibold text-emerald-600 dark:text-emerald-400">gói Pro</span> hoặc <span class="font-semibold text-purple-600 dark:text-purple-400">Enterprise</span>.
              </template>
              <template v-else>
                Kích hoạt để tự động deploy khi có push/PR hoặc tự động cấu hình Nginx.
              </template>
            </p>
          </div>

          <div v-if="!store.isPremium" class="p-4 bg-amber-50 dark:bg-amber-900/10 border border-amber-200 dark:border-amber-500/30 rounded-xl flex items-start gap-3">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-amber-500 shrink-0 mt-0.5"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="8" x2="12" y2="12"></line><line x1="12" y1="16" x2="12.01" y2="16"></line></svg>
            <div>
              <p class="text-sm font-semibold text-amber-800 dark:text-amber-300">CI/CD chỉ dành cho gói Pro/Enterprise</p>
              <p class="text-xs text-amber-700 dark:text-amber-400 mt-1">Gói Free vẫn có {{ store.remainingAutoDeploys }}/{{ store.dailyAutoDeployLimit }} lượt deploy thủ công hôm nay.</p>
            </div>
          </div>

          <!-- Auto CI Toggle -->
          <div class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-xl p-5 hover:border-blue-300 dark:hover:border-blue-600 transition-colors" :class="{ 'opacity-60': !store.isPremium }">
            <div class="flex items-start gap-4">
              <div class="w-12 h-12 rounded-xl bg-blue-100 dark:bg-blue-500/10 flex items-center justify-center shrink-0">
                <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-blue-600 dark:text-blue-400"><circle cx="12" cy="18" r="3"></circle><circle cx="6" cy="6" r="3"></circle><circle cx="18" cy="6" r="3"></circle><path d="M18 9v1a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2V9"></path><line x1="12" y1="12" x2="12" y2="15"></line></svg>
              </div>
              <div class="flex-1">
                <div class="flex items-center justify-between">
                  <div>
                    <h4 class="text-base font-bold text-slate-900 dark:text-white">Auto Deploy CI/CD</h4>
                    <p class="text-sm text-slate-500 mt-0.5">Tự động deploy khi có push hoặc merge PR trên GitHub</p>
                  </div>
                  <label class="relative inline-flex items-center cursor-pointer ml-4">
                    <input v-model="store.autoCi" type="checkbox" class="sr-only peer" :disabled="!store.isPremium">
                    <div class="w-11 h-6 bg-slate-200 peer-focus:outline-none peer-focus:ring-2 peer-focus:ring-blue-300 dark:peer-focus:ring-blue-800 rounded-full peer dark:bg-slate-700 peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-slate-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all dark:border-slate-600 peer-checked:bg-blue-600 peer-disabled:opacity-50"></div>
                  </label>
                </div>
                <template v-if="!store.isPremium">
                  <p class="mt-3 text-xs text-slate-500">
                    Nâng cấp Pro/Enterprise để bật webhook CI/CD. Gói Free chỉ hỗ trợ deploy thủ công.
                  </p>
                </template>
                <template v-else-if="store.autoCi">
                  <div class="flex items-center gap-2 mt-3 text-emerald-600 dark:text-emerald-400 text-xs font-semibold">
                    <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>
                    Webhook sẽ được đăng ký với GitHub sau khi deploy thành công
                  </div>
                </template>
              </div>
            </div>
          </div>

          <!-- Auto Nginx Toggle -->
          <div class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-xl p-5 hover:border-purple-300 dark:hover:border-purple-600 transition-colors" :class="{ 'opacity-60': !store.isPremium }">
            <div class="flex items-start gap-4">
              <div class="w-12 h-12 rounded-xl bg-purple-100 dark:bg-purple-500/10 flex items-center justify-center shrink-0">
                <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-purple-600 dark:text-purple-400"><path d="M12 2v20M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path></svg>
              </div>
              <div class="flex-1">
                <div class="flex items-center justify-between">
                  <div>
                    <h4 class="text-base font-bold text-slate-900 dark:text-white">Auto Nginx & SSL</h4>
                    <p class="text-sm text-slate-500 mt-0.5">Tự động cấu hình Nginx và SSL sau khi deploy xong</p>
                  </div>
                  <label class="relative inline-flex items-center cursor-pointer ml-4">
                    <input v-model="store.autoNginx" type="checkbox" class="sr-only peer" :disabled="!store.isPremium">
                    <div class="w-11 h-6 bg-slate-200 peer-focus:outline-none peer-focus:ring-2 peer-focus:ring-purple-300 dark:peer-focus:ring-purple-800 rounded-full peer dark:bg-slate-700 peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-slate-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all dark:border-slate-600 peer-checked:bg-purple-600 peer-disabled:opacity-50"></div>
                  </label>
                </div>
                <div v-if="!store.isPremium" class="mt-3">
                  <span class="px-2.5 py-1 bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300 rounded-lg text-xs font-semibold">Yêu cầu: Gói Pro</span>
                </div>
                <div v-else-if="store.autoNginx" class="mt-3">
                  <div class="flex items-center gap-2 text-purple-600 dark:text-purple-400 text-xs font-semibold">
                    <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>
                    Nginx config sẽ được tạo tự động sau khi deploy xong
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- STEP 6: Terminal Logs -->
        <div v-if="store.wizardStep === 6" class="space-y-4 animate-fade-in-up">
          <div>
            <h3 class="text-lg font-semibold text-slate-900 dark:text-white mb-1">Đang triển khai hệ thống...</h3>
            <p class="text-sm text-slate-500">Tiến trình này có thể mất vài phút. Vui lòng không đóng cửa sổ này.</p>
          </div>

          <div id="terminal-view" class="w-full h-72 bg-[#1E1E1E] rounded-xl border border-slate-800 p-4 font-mono text-sm overflow-y-auto">
            <div v-for="(log, idx) in store.deployLogs" :key="idx" class="mb-1">
              <span class="text-slate-500 mr-2">></span>
              <span
                :class="{
                  'text-green-400 font-bold': log.includes('[DONE]'),
                  'text-red-400 font-bold': log.includes('[ERROR]'),
                  'text-emerald-300': log.includes('thành công'),
                  'text-slate-300': !log.includes('[DONE]') && !log.includes('[ERROR]') && !log.includes('thành công')
                }"
              >
                {{ log }}
              </span>
            </div>

            <div v-if="!store.deployLogs[store.deployLogs.length - 1]?.includes('[DONE]') && !store.deployLogs[store.deployLogs.length - 1]?.includes('[ERROR]')" class="animate-pulse flex items-center mt-2">
              <span class="text-slate-500 mr-2">></span>
              <span class="w-2 h-4 bg-white block"></span>
            </div>
          </div>
        </div>

      </div>

      <!-- Footer Actions -->
      <div v-if="store.wizardStep < 6" class="p-6 border-t border-slate-100 dark:border-slate-800/60 bg-slate-50/50 dark:bg-[#111111]/50 flex justify-between items-center rounded-b-2xl">
        <button
          v-if="store.wizardStep > 1"
          @click="emit('prevStep')"
          class="px-5 py-2.5 text-sm font-medium text-slate-600 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white transition-colors"
        >
          Quay lại
        </button>
        <button
          v-else
          @click="emit('closeConfig')"
          class="px-5 py-2.5 text-sm font-medium text-slate-600 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white transition-colors"
        >
          Hủy
        </button>

        <!-- Continue / Deploy button logic -->
        <div class="flex items-center gap-3">
          <button
            v-if="store.wizardStep === 4 && !store.isEditing"
            @click="emit('nextStep')"
            class="px-6 py-2.5 text-sm font-medium bg-blue-600 hover:bg-blue-500 text-white rounded-lg transition-colors flex items-center gap-2 disabled:opacity-50"
            :disabled="store.configLoading"
          >
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M13 2 3 14h8l-1 8 11-14h-8l1-6Z"></path></svg>
            CI/CD & Auto Nginx
          </button>

          <button
            v-if="store.wizardStep < 4 && !store.isEditing"
            @click="emit('nextStep')"
            class="px-6 py-2.5 text-sm font-medium bg-black dark:bg-white text-white dark:text-black rounded-lg hover:bg-slate-800 dark:hover:bg-slate-200 transition-colors flex items-center gap-2 disabled:opacity-50"
            :disabled="store.configLoading"
          >
            <svg v-if="store.configLoading" class="animate-spin h-4 w-4" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
            Tiếp tục
          </button>

          <button
            v-if="store.wizardStep === 5"
            @click="emit('startDeploy')"
            class="px-6 py-2.5 text-sm font-medium bg-emerald-600 text-white rounded-lg hover:bg-emerald-700 transition-colors flex items-center gap-2"
          >
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>
            Thực thi Deploy
          </button>

          <button
            v-if="store.wizardStep === 4 && store.isEditing"
            @click="emit('startDeploy')"
            class="px-6 py-2.5 text-sm font-medium bg-emerald-600 text-white rounded-lg hover:bg-emerald-700 transition-colors flex items-center gap-2"
          >
            Lưu cấu hình
          </button>
        </div>
      </div>

      <div v-if="store.wizardStep === 6" class="p-6 border-t border-slate-100 dark:border-slate-800/60 bg-slate-50/50 dark:bg-[#111111]/50 flex justify-end items-center rounded-b-2xl">
        <button
          @click="emit('closeConfig')"
          class="px-6 py-2.5 text-sm font-medium bg-slate-200 dark:bg-slate-800 text-slate-800 dark:text-slate-200 rounded-lg hover:bg-slate-300 dark:hover:bg-slate-700 transition-colors flex items-center gap-2"
        >
          Đóng cửa sổ
        </button>
      </div>

    </div>
  </div>
</template>

<script setup>
import { useDashboardStore } from '../../stores/useDashboardStore'

const store = useDashboardStore()
const emit = defineEmits(['closeConfig', 'selectBranch', 'navigateUp', 'navigateToDir', 'nextStep', 'prevStep', 'startDeploy'])

const stepLabels = [
  'Branch & Thư mục',
  'Nền tảng',
  'Máy chủ VPS',
  'Cơ sở dữ liệu',
  'CI/CD & Auto Nginx',
  'Đang triển khai'
]

const selectSavedServer = (e) => {
  const index = e.target.value
  if (index !== '') {
    const server = store.savedServers[index]
    store.vpsIp = server.ip
    store.vpsUser = server.user
    store.vpsPassword = server.password
  }
}
</script>
