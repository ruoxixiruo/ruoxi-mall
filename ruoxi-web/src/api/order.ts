import request from './request'

export const orderApi = {
  create: (userCouponId?: number | null, addressId?: number | null) =>
    request.post('/order', null, { params: { userCouponId, addressId } }),
  list: (params: Record<string, any>) => {
    const clean: Record<string, any> = {}
    for (const k of Object.keys(params)) {
      if (params[k] != null) clean[k] = params[k]
    }
    return request.get('/order', { params: clean })
  },
  detail: (id: number) =>
    request.get(`/order/${id}`),
  pay: (id: number) =>
    request.put(`/order/${id}/pay`),
  ship: (id: number) =>
    request.put(`/order/${id}/ship`),
  complete: (id: number) =>
    request.put(`/order/${id}/complete`),
  cancel: (id: number) =>
    request.put(`/order/${id}/cancel`),
  remove: (id: number) =>
    request.delete(`/order/${id}`)
}
