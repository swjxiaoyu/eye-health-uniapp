// 本地 Mock 版 http：不发起真实网络请求，
// 统一返回页面展示所需的静态数据结构。

function makeList(length, mapper) {
  return Array.from({ length }, (_, i) => mapper(i))
}

function mockData(url, params = {}) {
  switch (url) {
    // 统计计数
    case '/admin/users/count':
      return { count: 1234 }
    case '/admin/goods/count':
      return { count: 256 }
    case '/admin/orders/count':
      return { count: 87 }

    // 用户列表
    case '/admin/users':
      return {
        total: 38,
        records: makeList(Math.min(10, params.size || 10), (i) => ({
          id: (params.page - 1) * (params.size || 10) + i + 1,
          name: `用户${i + 1}`,
          phone: `1380000${(1000 + i).toString().slice(-4)}`,
          email: `user${i + 1}@example.com`,
        })),
      }

    // 商品列表
    case '/admin/goods':
      return {
        total: 42,
        records: makeList(Math.min(10, params.size || 10), (i) => ({
          id: (params.page - 1) * (params.size || 10) + i + 1,
          name: `护眼商品${i + 1}`,
          category: ['supplement', 'equipment', 'medicine'][i % 3],
          price: (99 + i * 3).toFixed(2),
          stock: 100 - i * 2,
        })),
      }

    // 订单列表
    case '/admin/orders':
      return {
        total: 63,
        records: makeList(Math.min(10, params.size || 10), (i) => ({
          id: `ORD${Date.now()}${i}`,
          userName: `用户${i + 1}`,
          amount: (199 + i * 5).toFixed(2),
          paymentMethod: ['wallet', 'alipay', 'wechat'][i % 3],
          status: params.status || ['pending', 'paid', 'shipped', 'completed'][i % 4],
          createdAt: new Date(Date.now() - i * 3600 * 1000).toISOString().slice(0, 19).replace('T', ' '),
        })),
      }

    // 优惠券列表
    case '/admin/coupons':
      return {
        total: 12,
        records: makeList(Math.min(10, params.size || 10), (i) => ({
          name: `新人礼券${i + 1}`,
          code: `CPN${1000 + i}`,
          type: params.type || ['discount', 'percent', 'cash'][i % 3],
          amount: i % 3 === 1 ? `${90 - i}%` : 20 + i,
          threshold: 199 + i * 10,
          issued: 1000 + i * 10,
          remain: 800 - i * 10,
          validTime: '2025-01-01 ~ 2025-12-31',
          status: params.status || ['active', 'ended', 'expired'][i % 3],
        })),
      }

    // 健康档案列表
    case '/admin/health/archives':
      return {
        records: makeList(10, (i) => ({
          userName: `用户${i + 1}`,
          type: params.type || ['exam', 'medicine', 'habit', 'health'][i % 4],
          title: `档案标题 ${i + 1}`,
          source: ['医院', '自填', '设备'][i % 3],
          createdAt: new Date(Date.now() - i * 7200 * 1000).toISOString().slice(0, 19).replace('T', ' '),
        })),
      }

    // 设置保存
    case '/admin/settings':
      return { success: true }

    default:
      return {}
  }
}

const http = {
  get(url, options = {}) {
    return new Promise((resolve) => {
      setTimeout(() => resolve({ data: mockData(url, options.params) }), 200)
    })
  },
  post(url, body) {
    return new Promise((resolve) => {
      setTimeout(() => resolve({ data: mockData(url, body) }), 200)
    })
  },
}

export default http

