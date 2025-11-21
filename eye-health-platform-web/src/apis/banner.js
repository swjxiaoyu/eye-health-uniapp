import http from './http'

const bannerApi = {
  // 获取轮播图列表
  getBanners() {
    return http.get('/banner/list')
  },
}

export default bannerApi











