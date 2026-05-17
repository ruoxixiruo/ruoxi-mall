import request from './request'

export const couponApi = {
  center: () =>
    request.get('/coupon/center'),
  receive: (couponId: number) =>
    request.post(`/coupon/${couponId}/receive`),
  myCoupons: () =>
    request.get('/coupon'),
  available: (amount: number) =>
    request.get('/coupon/available', { params: { amount } })
}
