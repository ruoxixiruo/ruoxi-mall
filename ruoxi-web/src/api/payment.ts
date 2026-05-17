import request from './request'

export const paymentApi = {
  pay: (orderId: number) =>
    request.post(`/payment/pay/${orderId}`)
}
