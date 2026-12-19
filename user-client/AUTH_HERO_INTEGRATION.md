# AUTH_HERO_INTEGRATION.md

Mục tiêu: dùng hero video VEX làm giao diện ưu tiên cho trang đăng nhập hiện tại của hệ thống, không tạo landing page rời, không làm mất logic đăng nhập/đăng ký/quên mật khẩu đang có.

## 1. Phạm Vi Áp Dụng

Ưu tiên tích hợp vào:

- `src/views/AuthLandingView.vue`
- Route hiện tại:
  - `/xac-thuc/dang-nhap`
  - `/xac-thuc/dang-ky`
  - `/dang-nhap`
  - `/dang-ky`

Không ưu tiên tạo `/landing`, không đổi dashboard `/`, không phá `UserLayout`.

## 2. Thông Tin Hệ Thống Phải Giữ

Trang đăng nhập hiện tại đang có sẵn các dữ liệu và logic sau, phải giữ nguyên:

- `globalConfigs.SITE_LOGO`
- `globalConfigs.SITE_NAME`
- `globalConfigs.SEO_TITLE`
- `FloatingContact`
- `useAuth()` gồm:
  - `login`
  - `register`
  - `forgotPassword`
  - `resetPassword`
  - `loading`
  - `error`
- Form state hiện tại:
  - `loginForm.username`
  - `loginForm.password`
  - `registerForm.username`
  - `registerForm.email`
  - `registerForm.password`
  - `registerForm.confirmPassword`
  - `forgotForm.username`
  - `forgotForm.otp`
  - `forgotForm.newPassword`
  - `forgotForm.confirmPassword`
- Tab hiện tại:
  - `login`
  - `register`
  - `forgot`
- Validation đăng ký hiện tại:
  - username 6-12 ký tự
  - chỉ chữ thường và số
  - email đúng định dạng
  - password không chứa khoảng trắng
  - confirm password phải khớp
- Referral hiện tại:
  - `refCode: route.query.ref as string`
- Password strength UI hiện tại.

## 3. Nguyên Tắc Thiết Kế

Hero video là nền chính của trang đăng nhập.

Không dùng:

- dark overlay
- gradient overlay
- semi-transparent dim layer phủ lên video
- màu tím / indigo làm màu chủ đạo mới
- hiệu ứng nền cũ nếu làm video bị tối hoặc lệch spec

Được dùng:

- `.liquid-glass` cho navbar, form card, tag card
- text trắng
- `text-gray-300` cho text phụ
- `border-white/20`
- black background fallback

## 4. Video Background

Video phải nằm trong `AuthLandingView.vue` ở layer nền:

```vue
<video
  class="absolute inset-0 w-full h-full object-cover z-0"
  src="https://d8j0ntlcm91z4.cloudfront.net/user_38xzZboKViGWJOttwIXH07lWA1P/hf_20260403_050628_c4e32401-fab4-4a27-b7a8-6e9291cd5959.mp4"
  autoplay
  loop
  muted
  playsinline
></video>
```

Yêu cầu:

- full-screen
- absolute positioned
- object-cover
- autoplay
- loop
- muted
- playsInline / `playsinline`
- không overlay làm tối video

## 5. Typography Global

Sửa `index.html`, thêm vào `<head>`:

```html
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600&display=swap" rel="stylesheet">
```

Sửa `src/style.css`:

```css
@theme {
  --font-sans: 'Inter', sans-serif;
}

body {
  font-family: 'Inter', sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}
```

Nếu `src/style.css` đang import font bằng `@import url(...)`, ưu tiên dùng `<link>` trong `index.html` theo spec này.

## 6. Liquid Glass Global CSS

Thêm vào `src/style.css`:

```css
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

## 7. Navbar Cho Trang Đăng Nhập

Navbar đặt trên video trong `AuthLandingView.vue`:

- wrapper: `px-6 md:px-12 lg:px-16 pt-6`
- nav: `liquid-glass rounded-xl px-4 py-2 flex items-center justify-between`
- left:
  - nếu có `globalConfigs.SITE_LOGO`: hiện logo hệ thống
  - nếu không có logo: hiện `globalConfigs.SITE_NAME || 'VEX'`
- center desktop links:
  - `Story`
  - `Investing`
  - `Building`
  - `Advisory`
- right button:
  - nếu đang tab login: button chuyển sang đăng ký
  - nếu đang tab register/forgot: button chuyển sang đăng nhập

Ví dụ nội dung động:

```vue
<span v-if="!globalConfigs.SITE_LOGO" class="text-2xl font-semibold tracking-tight">
  {{ globalConfigs.SITE_NAME || 'VEX' }}
</span>
```

## 8. Hero Content Kết Hợp Với Form Login

Layout chính của `AuthLandingView.vue`:

- root: `relative min-h-screen w-full overflow-hidden bg-black text-white flex flex-col`
- video ở `z-0`
- navbar ở `relative z-10`
- main ở `relative z-10 px-6 md:px-12 lg:px-16 flex-1 flex flex-col justify-end pb-12 lg:pb-16`
- grid desktop: `lg:grid lg:grid-cols-2 lg:items-end gap-8`

### Left Column

Giữ hero content theo spec nhưng dùng thông tin hệ thống:

Heading ưu tiên:

```txt
{{ globalConfigs.SITE_NAME || 'Shaping tomorrow' }}
with vision and action.
```

Nếu muốn bám exact spec 100%, dùng nguyên văn:

```txt
Shaping tomorrow
with vision and action.
```

Subheading ưu tiên dùng dữ liệu hệ thống:

```vue
{{ globalConfigs.SEO_TITLE || 'We back visionaries and craft ventures that define what comes next.' }}
```

Buttons:

- `Start a Chat`: chuyển tab login hoặc focus form đăng nhập
- `Explore Now`: chuyển tab register

### Right Column

Thay tag card bằng auth form card.

Form card dùng:

```txt
liquid-glass border border-white/20 px-6 py-6 rounded-xl
```

Bên trong giữ nguyên 3 form:

- login form
- register form
- forgot password form

Không xóa logic submit:

- `handleLogin`
- `handleRegister`
- `handleSendOtp`
- `handleResetPassword`

## 9. AnimatedHeading Vue Component

Tạo `src/components/AnimatedHeading.vue`.

Component phải:

- nhận `text`
- split theo `\n`
- split từng ký tự
- space render thành `\u00A0`
- mỗi ký tự bắt đầu `opacity: 0`, `translateX(-18px)`
- khi mounted thì chuyển thành `opacity: 1`, `translateX(0)`
- initial delay: `200ms`
- char delay: `30ms`
- duration: `500ms`

Stagger formula:

```ts
(lineIndex * lineLength * charDelay) + (charIndex * charDelay)
```

Trong Vue có thể dùng `ref(false)` + `onMounted()` + `setTimeout()` thay React state.

## 10. FadeIn Vue Component

Tạo `src/components/FadeIn.vue`.

Component phải:

- nhận `delay`
- nhận `duration`
- ban đầu `opacity-0`
- sau delay chuyển `opacity-100`
- dùng `transition-opacity`
- duration đặt bằng inline style

Delay theo spec:

- subheading: `800ms`, duration `1000ms`
- button row: `1200ms`, duration `1000ms`
- form card: `1400ms`, duration `1000ms`

## 11. Mapping Spec Sang Trang Login

| Spec gốc | Áp dụng cho hệ thống |
|---|---|
| VEX logo | `globalConfigs.SITE_LOGO` hoặc `globalConfigs.SITE_NAME || 'VEX'` |
| Start a Chat navbar | chuyển tab login/register tùy trạng thái |
| Hero heading | exact text hoặc dùng `SITE_NAME` ở dòng đầu |
| Hero subheading | `globalConfigs.SEO_TITLE` fallback sang text spec |
| Right tag card | đổi thành form đăng nhập/đăng ký/quên mật khẩu |
| Liquid glass tag | liquid glass auth form card |
| React components | Vue 3 components equivalent |

## 12. Những Gì Nên Gỡ Hoặc Không Dùng Trong AuthLandingView

Khi đổi sang hero video login page, nên bỏ hoặc không render các phần cũ nếu gây nhiễu:

- `particleCanvasRef`
- `cipherCanvasRef`
- `tech-grid-bg`
- `floating-blob`
- `noise-bg` nếu nó tạo cảm giác overlay/dimming
- background gradient cũ trong `AuthLayout.vue` nếu nó phủ lên video

Nếu cần giữ `FloatingContact`, đặt `z-20` để nổi trên hero.

## 13. AuthLayout Lưu Ý

`AuthLayout.vue` hiện đang có background gradient và blob.

Khi `AuthLandingView.vue` tự quản lý full-screen video background, cần đảm bảo `AuthLayout.vue` không phủ thêm lớp nền làm sai spec.

Có 2 cách:

### Cách ưu tiên

Giữ `AuthLayout.vue` tối giản cho auth route:

```vue
<template>
  <router-view />
</template>
```

### Cách an toàn hơn

Chỉ disable background cũ khi child là `AuthLandingView.vue`.

Không để gradient/overlay cũ làm tối video.

## 14. Form Login Card Style

Form card nên dùng màu đúng spec:

- background: `.liquid-glass`
- border: `border border-white/20`
- text chính: `text-white`
- text phụ: `text-gray-300`
- input:
  - nền `bg-black/35` hoặc `.liquid-glass`
  - border `border-white/20`
  - text `text-white`
  - placeholder `placeholder:text-gray-400`
- primary button:
  - `bg-white text-black hover:bg-gray-100`
- secondary/tab active:
  - ưu tiên trắng/đen/gray thay vì blue/purple/indigo

## 15. Không Được Làm

- Không chuyển project Vue sang React.
- Không thêm `lucide-react`.
- Không thêm UI library.
- Không đổi API auth.
- Không đổi route auth hiện tại nếu không cần.
- Không xóa validation hiện tại.
- Không xóa referral query `ref`.
- Không làm video bị dim bởi overlay.
- Không dùng purple/indigo làm màu chủ đạo mới.

## 16. Success Criteria

Hoàn thành khi:

- `/xac-thuc/dang-nhap` hiển thị video hero full-screen.
- Login/register/forgot vẫn hoạt động như cũ.
- `globalConfigs.SITE_LOGO`, `SITE_NAME`, `SEO_TITLE` được dùng trong hero/auth page.
- Font Inter áp dụng toàn cục.
- `.liquid-glass` áp dụng cho navbar và auth form.
- Heading animate từng ký tự đúng spec.
- Subheading/buttons/form card fade-in đúng delay.
- Không còn overlay làm tối video.
- Build pass với `npm run build`.
