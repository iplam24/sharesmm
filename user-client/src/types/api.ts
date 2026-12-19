export interface AuthPayload {
  username: string
  password?: string
  email?: string
  refCode?: string
}

export interface AuthLoginResponse {
  token: string
  username: string
}

export interface CurrentUser {
  username: string
  apiKey: string
  balance: number
  favoriteServices?: number[]
  discountPercent?: number
}

export interface PublicConfigs {
  MAINTENANCE_MODE?: string
  ALLOW_REGISTRATION?: string
  THEME_COLOR?: string
  CUSTOM_JS?: string
  MARQUEE_TEXT?: string
  POPUP_CONTENT?: string
  HOME_NOTICE_PINNED?: string
  HOME_NOTICE_RECENT?: string
  SITE_NAME?: string
  SITE_LOGO?: string
  SITE_FAVICON?: string
  CONTACT_EMAIL?: string
  CONTACT_PHONE?: string
  CONTACT_FACEBOOK?: string
  CONTACT_TELEGRAM?: string
  CONTACT_ZALO?: string
  SEO_TITLE?: string
  SEO_DESCRIPTION?: string
  SEO_KEYWORDS?: string
}

export interface ApiServiceItem {
  service: number
  name: string
  type: string
  category: string
  rate: string
  min: string
  max: string
  refill: boolean
  description?: string
  networkImage?: string
  networkSort?: number
  categorySort?: number
}

export interface CreateOrderResponse {
  order: number
}

export interface OrderStatusResponse {
  charge: string
  start_count: string
  status: string
  remains: string
  currency: string
}

export interface OrderHistoryItem {
  id: number
  link: string
  quantity: number
  chargeAmount: number
  status: string
  remains: number
  createdAt: string
  service: {
    name: string
    type: string
    network: string
  }
}

export interface PagedOrders {
  content: OrderHistoryItem[]
  number: number
  totalPages: number
}

export interface PublicTopDepositItem {
  rank: number
  username: string
  totalAmount: number
  transactionCount: number
}

export interface PublicTopDepositsMonthlyResponse {
  year: number
  month: number
  limit: number
  monthTotalDeposit: number
  items: PublicTopDepositItem[]
}

export interface SoftwareTool {
  id: number
  name: string
  slug?: string
  description?: string
  price: number
  imageUrl?: string
  downloadUrl?: string
  active: boolean
  defaultDurationDays: number
  defaultMaxMachines: number
  createdAt: string
}

export interface LicenseKey {
  id: number
  keyString: string       // Thay 'key' bằng 'keyString'
  tool: SoftwareTool
  durationDays: number
  maxMachines: number
  status: 'SOLD' | 'ACTIVE' | 'EXPIRED' | 'BANNED' // Cập nhật trạng thái 'SOLD'
  expiresAt?: string      // Thay 'expiryDate' bằng 'expiresAt'
  createdAt: string
}

export interface BuyToolResponse {
  // Giữ lại các trường cũ nếu cần, thêm trường 'key' hoặc cập nhật tùy theo API
  orderId?: number;          // Thêm dấu ? vì có vẻ API mới không trả về cái này
  licenseKey?: LicenseKey;   // Giữ lại nếu API vẫn trả về cấu trúc cũ
  key?: string;              // THÊM DÒNG NÀY: Để nhận key string từ API
  balance?: number;
  message?: string;          // Thêm để nhận thông báo từ API
  success?: boolean;
}
