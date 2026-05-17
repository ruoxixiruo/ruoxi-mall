import request from './request'

export const cartApi = {
  add: (productId: number, skuId: number | null, quantity: number) =>
    request.post('/cart', null, { params: { productId, skuId, quantity } }),
  list: () =>
    request.get('/cart'),
  updateQty: (id: number, quantity: number) =>
    request.put(`/cart/${id}`, null, { params: { quantity } }),
  toggleSelect: (id: number) =>
    request.put(`/cart/${id}/select`),
  remove: (id: number) =>
    request.delete(`/cart/${id}`)
}
