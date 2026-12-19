# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

**VPS Deploy Panel** — an Electron desktop app (Windows NSIS installer) for managing GitHub repos, deploying apps to remote VPS servers, and configuring Nginx/SSL. The Vue 3 renderer talks to a remote backend; the Electron main process only handles windowing and external link opening.

- App id (`package.json` build.appId): `com.smm.vpsdeploy`
- Product name: `VPS Deploy Panel`
- Default API: `https://tutienlo2d.app/api` — see `src/config/api.config.js` (a comment in that file points to `http://localhost:8080/api` for local dev)

## Commands

```bash
npm install                # install once
npm run dev                # vite dev — boots renderer + Electron main + preload together
npm run build              # vite build — outputs renderer to dist/, main+preload to dist-electron/
npm run dist               # electron-builder — produces release/<ProductName> Setup <version>.exe (NSIS) + win-unpacked
npm run preview            # vite preview (renderer only)
```

There is no test or lint script. There are zero tests in this repo — when asked to "run tests", confirm with the user before adding a test runner.

**Single test:** no unit tests exist; spot-check behavior is done by `npm run dev` and exercising the UI. If you need backend integration, change `API_CONFIG.baseURL` in `src/config/api.config.js`.

## Build pipeline (non-obvious)

`vite.config.js` uses three plugins together:

1. `@vitejs/plugin-vue` — builds the renderer SPA.
2. `vite-plugin-electron` with **two entries**:
   - `electron/main.js` — main process (window creation, IPC, custom protocol).
   - `electron/preload.js` — preload with `onstart` calling `options.reload()` on dev start, so preload changes hot-reload.
3. `vite-plugin-electron-renderer` — exposes Node-aware imports to the renderer during dev.

`dist-electron/main.js` becomes the Electron entry (`package.json` `main` field). `dist/index.html` is loaded by `electron/main.js` in production.

`electron-builder` config lives in `package.json > build`:
- Output directory: `release/`
- Windows target: NSIS, icon `build/icon.png`
- Bundles only `dist/**` and `dist-electron/**`

## file map (what's where)

```
electron/
  main.js            # main process: GPU/cache flags, hidden titlebar, custom protocol, IPC
  preload.js         # exposes window.electronAPI.openExternal (only)
src/
  main.ts            # Vue + Pinia bootstrap
  App.vue            # top-level: login screen / Github-success popup / Dashboard
  style.css          # Tailwind + custom utilities (.app-region-drag, .custom-scrollbar)
  counter.ts         # leftover Vite scaffold — UNUSED, safe to delete when first touching src
  config/
    api.config.js    # API baseURL + timeout — only file you edit to point at a different backend
  composables/
    useAuth.js       # /auth/login, /auth/me, token persisted to localStorage
    useGit.js        # /git/repos, /git/repos/{owner}/{repo}/branches, /git/repos/{owner}/{repo}/contents
                     # NOTE: Dashboard.vue uses raw `fetch()` instead of `useGit` — keep this in mind
                     #       when refactoring; useGit is the composable pattern, even though
                     #       Dashboard.vue bypassed it.
  stores/
    useDashboardStore.ts  # the only Pinia store — contains tabs, modals, wizard, deployed projects,
                          # nginx state, server state, deploy logs. One big module, no actions layer.
  components/
    Dashboard.vue          # post-login shell: 4 main tabs + 2 modals + logout
    tabs/GithubTab.vue     # repo list + search + openConfig
    tabs/DeployedTab.vue   # deployed projects grid (edit/stop/redeploy emitted to Dashboard)
    tabs/NginxTab.vue      # saved nginx configs table
    tabs/ServerTab.vue     # saved VPS servers CRUD
    modals/DeployConfigModal.vue   # 5-step deploy wizard (branch → dir → platform → vps → logs)
    modals/NginxConfigModal.vue    # 3-step nginx wizard (server → domain/route → execute)
```

## Architecture

### Process boundary
Renderer has no Node access (`nodeIntegration: false`, `contextIsolation: true`, preload exposes exactly one API: `window.electronAPI.openExternal(url)` which calls `shell.openExternal` in main). All "real" network work goes to the remote backend over HTTPS from the renderer.

### Auth
- `authToken` and `username` are kept in `localStorage` (NOT secure storage).
- `useAuth.login(username, password)` → `POST /auth/login`.
- On mount, `App.vue` rehydrates `user` from stored values — the user object is just `{ username, token }`, not authoritative.
- Almost every fetch builds a raw `Bearer` header from `localStorage.getItem('authToken')`.

### State (Pinia)
`useDashboardStore` mixes UI state (activeMainTab, modal visibility), wizard state (wizardStep, branches, directories, paths), form data (vpsIp, db fields, nginx routes), async data (repos, deployedProjects, savedServers, nginxConfigs), and premium state (tier, dailyAutoDeployUsed, paymentInfo, deployHistory). Components mutate store refs directly — there is no `actions` namespace; the pattern is composition-API style exported refs. When adding new state, follow the same shape: add `ref(...)`, return it, do not wrap in actions.

### Wizard flow
`DeployConfigModal` is driven by `store.wizardStep` (1..6):
1. Branch & directory
2. Platform
3. VPS info
4. Database
5. **CI/CD & Auto Nginx** — `autoCi` is available to Free (limited) and Premium; `autoNginx` is premium only
6. Terminal logs

After `startDeploy`, the modal switches to step 6 and shows logs; `Dashboard.vue`'s `fetchLogs` polls `/deploy/logs/:id` every 1s and stops when the log contains `[DONE]` or `[ERROR]`.

### Premium / CI/CD
- Three tiers: **Free**, **Pro** (~69k VND/month), **Enterprise** (~199k VND/month).
- **Free** users can enable `Auto Deploy CI/CD` (GitHub webhook) but are limited to **5 auto-deploys per day** — see `dailyAutoDeployLimit` in store. The deploy wizard step 5 disables the toggle when `store.isDailyLimitReached === true` for non-premium users.
- **Pro** lifts the daily limit and unlocks `Auto Nginx & SSL`.
- **Enterprise** additionally unlocks `Server Monitoring` and `Deploy history & rollback`.
- The deploy payload (`post /deploy/start` and `put /deploy/:id`) carries `autoCi` and `autoNginx` flags. After a successful deploy, `Dashboard.vue` runs `store.registerWebhook(...)` if `autoCi` is on (and the user still has quota or is premium), and `store.incrementAutoDeployUsage()` afterwards. If `autoNginx` is on but user is not premium, the call is skipped.
- `autoCi` daily counter enforced client-side via `store.isDailyLimitReached` and reported via `UsageBanner.vue`. Backend must enforce the cap server-side as well — `/usage/increment` is what the backend counts on.
- Tier comes from `store.fetchPremiumStatus()` on Dashboard mount; upgrade UI lives in `src/components/tabs/PremiumTab.vue` (QR-code payment flow). If the backend has no real `/premium/upgrade` endpoint, the request will fail and a toast appears.

### Update check (App.vue)
On mount `App.vue` calls `/client/tool/<package.name>/check-update?version=<package.version>`. If `hasUpdate: true`, an update modal appears with `downloadUrl`. Don't change the slug (`name` in package.json) without coordinating with the update server.

### GitHub OAuth popup
The app registers a custom protocol `vps-deploy`. App.vue treats `window.location.pathname === '/git-thanh-cong'` as the GitHub-success callback view, sets `window.opener`, auto-closes after 2s. If you change the success path on the backend, update this string.

### Component index (after upgrades)
- `src/components/Dashboard.vue` — post-login shell, mounts `<UsageBanner>` + `<Toast>`, tabs for features, modals.
- `src/components/UsageBanner.vue` — daily-usage counter + upgrade CTA.
- `src/components/Toast.vue` — global toast queue rendered from `store.toasts`.
- `src/components/tabs/GithubTab.vue` — repo grid; shows "Auto CI/CD" badge when tier is premium.
- `src/components/tabs/DeployedTab.vue` — deployed projects grid.
- `src/components/tabs/DeployHistoryTab.vue` — premium-gated history + rollback.
- `src/components/tabs/NginxTab.vue` — saved Nginx configs.
- `src/components/tabs/PremiumTab.vue` — current tier summary + QR-code upgrade flow.
- `src/components/tabs/ServerTab.vue` — saved servers, opens `ServerMetricsModal` via injected `openServerMetrics` function.
- `src/components/modals/ServerMetricsModal.vue` — CPU / RAM / Disk / Uptime modal.

## Conventions / gotchas

- **Tailwind dark mode is `class`-based** (`tailwind.config.js` `darkMode: 'class'`); components use `dark:` prefixes everywhere.
- **Hidden titlebar** (`titleBarStyle: 'hidden'`). The 8-px drag strip at the top uses `.app-region-drag` (`-webkit-app-region: drag`), modals/buttons inside the chrome use `.app-region-no-drag`. These utilities are declared in both `App.vue` `<style>` and `src/style.css` `@layer utilities`.
- **GPU/cache flags are intentional** in `electron/main.js`. The comment says "Disable cache and GPU to prevent Windows access denied errors" — don't remove these switches.
- **`userData` is overridden** to `path.join(__dirname, '..', '.electron-data')`. Dev builds write Electron cache/browser data there; it's not a normal AppData location and is mostly for dev debugging.
- **`tsconfig.json` is strict**: `noUnusedLocals`, `noUnusedParameters`, `verbatimModuleSyntax`. Only `src/**/*.{vue,js,ts,jsx,tsx}` is included — `electron/` is plain JS and not type-checked.
- **No `dist-electron` gitignore**: it's checked in by accident (you'll see untracked `dist/` and `dist-electron/` in `git status`). Don't treat changes there as real; they get regenerated by `npm run build`.
- **Inconsistency**: `useGit.js` is the intended API-call composable, but `Dashboard.vue` calls `fetch(...)` directly throughout `script setup`. New API calls should ideally use composables; existing direct fetches work but bypass that pattern.
- **Left-over scaffolding**: `src/counter.ts` is unmodified Vite scaffold. Touch it → consider deleting it.

## How the dev loop works

`npm run dev` boots all three layers at once (HMR for Vue, electron-restart for main, `options.reload()` for preload on startup). After saving a `.vue`, the renderer refreshes; after saving `electron/preload.js`, dev restarts the preload; after saving `electron/main.js`, dev relaunches the entire Electron app. To change the API endpoint for dev, edit `src/config/api.config.js` and save — Vite HMR picks it up.

## Packaging for release

```bash
npm run build           # required first — generates dist/ and dist-electron/
npm run dist            # runs electron-builder, output goes to release/
```

The NSIS installer is `release/VPS Deploy Panel Setup <version>.exe`. Bumping version requires editing `package.json` `version` AND ensuring the update server's response matches — the update check uses `package.json`'s `name` as slug and `version` as current.