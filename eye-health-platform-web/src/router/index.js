import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const Home = () => import('@/views/home/Home.vue')
const Mall = () => import('@/views/mall/Mall.vue')
const ProductDetail = () => import('@/views/product/ProductDetail.vue')
const Cart = () => import('@/views/cart/Cart.vue')
const OrderConfirm = () => import('@/views/order/OrderConfirm.vue')
const Payment = () => import('@/views/payment/Payment.vue')
const PaymentSuccess = () => import('@/views/payment/PaymentSuccess.vue')
const HealthRecord = () => import('@/views/health/HealthRecord.vue')
const HealthRecordDetail = () => import('@/views/health/HealthRecordDetail.vue')
const HealthRecordAdd = () => import('@/views/health/HealthRecordAdd.vue')
const HealthRecordEdit = () => import('@/views/health/HealthRecordEdit.vue')
const AiRecommend = () => import('@/views/ai/AiRecommend.vue')
const MultimodalChat = () => import('@/views/ai/MultimodalChat.vue')
const ProductTrace = () => import('@/views/product/ProductTrace.vue')
const DataAuthorization = () => import('@/views/user/DataAuthorization.vue')
const Profile = () => import('@/views/profile/Profile.vue')
const EditProfile = () => import('@/views/profile/EditProfile.vue')
const Login = () => import('@/views/auth/Login.vue')
const Register = () => import('@/views/auth/Register.vue')
const MyOrders = () => import('@/views/order/MyOrders.vue')
const OrderDetail = () => import('@/views/order/OrderDetail.vue')
const AddressManage = () => import('@/views/address/AddressManage.vue')
const AddressAdd = () => import('@/views/address/AddressAdd.vue')
const AddressEdit = () => import('@/views/address/AddressEdit.vue')
const MyFavorites = () => import('@/views/favorite/MyFavorites.vue')
const Coupons = () => import('@/views/coupon/Coupons.vue')
const CustomerService = () => import('@/views/service/CustomerService.vue')
const VisionTest = () => import('@/views/health/VisionTest.vue')
const MyReviews = () => import('@/views/review/MyReviews.vue')
const OrderRating = () => import('@/views/order/OrderRating.vue')
const LogisticsTracking = () => import('@/views/order/LogisticsTracking.vue')
const AccountSettings = () => import('@/views/profile/AccountSettings.vue')
const MainLayout = () => import('@/layouts/MainLayout.vue')

const routes = [
  {
    path: '/login',
    name: 'login',
    component: Login,
    meta: { public: true }
  },
  {
    path: '/register',
    name: 'register',
    component: Register,
    meta: { public: true }
  },
  {
    path: '/',
    component: MainLayout,
    children: [
      { path: '', name: 'home', component: Home, meta: { title: '首页', public: true } },
      { path: 'mall', name: 'mall', component: Mall, meta: { title: '商城', public: true } },
      { path: 'product/:id', name: 'product-detail', component: ProductDetail, meta: { title: '产品详情', public: true } },
      { path: 'product-trace/:id', name: 'product-trace', component: ProductTrace, meta: { title: '区块链溯源', public: true } },
      { path: 'cart', name: 'cart', component: Cart, meta: { title: '购物车' } },
      { path: 'order-confirm', name: 'order-confirm', component: OrderConfirm, meta: { title: '订单确认' } },
      { path: 'payment/:orderId', name: 'payment', component: Payment, meta: { title: '支付' } },
      { path: 'payment-success', name: 'payment-success', component: PaymentSuccess, meta: { title: '支付成功' } },
      { path: 'health', name: 'health-record', component: HealthRecord, meta: { title: '健康档案' } },
      { path: 'health/:id', name: 'health-record-detail', component: HealthRecordDetail, meta: { title: '档案详情' } },
      { path: 'health/add', name: 'health-record-add', component: HealthRecordAdd, meta: { title: '添加档案' } },
      { path: 'health/edit/:id', name: 'health-record-edit', component: HealthRecordEdit, meta: { title: '编辑档案' } },
      { path: 'vision-test', name: 'vision-test', component: VisionTest, meta: { title: '视力检测' } },
      { path: 'ai-recommend', name: 'ai-recommend', component: AiRecommend, meta: { title: 'AI智能推荐' } },
      { path: 'ai-chat', name: 'multimodal-chat', component: MultimodalChat, meta: { title: 'AI对话' } },
      { path: 'data-authorization', name: 'data-authorization', component: DataAuthorization, meta: { title: '数据授权管理' } },
      { path: 'profile', name: 'profile', component: Profile, meta: { title: '个人中心' } },
      { path: 'profile/edit', name: 'edit-profile', component: EditProfile, meta: { title: '编辑资料' } },
      { path: 'orders', name: 'my-orders', component: MyOrders, meta: { title: '我的订单' } },
      { path: 'order/:id', name: 'order-detail', component: OrderDetail, meta: { title: '订单详情' } },
      { path: 'order-rating', name: 'order-rating', component: OrderRating, meta: { title: '订单评价' } },
      { path: 'logistics/:orderId', name: 'logistics-tracking', component: LogisticsTracking, meta: { title: '物流跟踪' } },
      { path: 'address', name: 'address-manage', component: AddressManage, meta: { title: '收货地址' } },
      { path: 'address/add', name: 'address-add', component: AddressAdd, meta: { title: '添加地址' } },
      { path: 'address/edit/:id', name: 'address-edit', component: AddressEdit, meta: { title: '编辑地址' } },
      { path: 'favorites', name: 'my-favorites', component: MyFavorites, meta: { title: '我的收藏' } },
      { path: 'coupons', name: 'coupons', component: Coupons, meta: { title: '优惠券' } },
      { path: 'reviews', name: 'my-reviews', component: MyReviews, meta: { title: '我的评价' } },
      { path: 'service', name: 'customer-service', component: CustomerService, meta: { title: '客服中心' } },
      { path: 'account-settings', name: 'account-settings', component: AccountSettings, meta: { title: '账户设置' } },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  
  // 公开页面，不需要登录
  if (to.meta.public) {
    return next()
  }
  
  // 子路由会继承父路由的meta，所以需要检查matched数组
  const isPublic = to.matched.some(record => record.meta.public)
  if (isPublic) {
    return next()
  }
  
  // 需要登录的页面
  if (!authStore.isAuthenticated) {
    next({ name: 'login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router










