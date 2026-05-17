import request from './request'

export const favoriteApi = {
  toggle: (productId: number) => request.post(`/favorite/${productId}`),
  list: () => request.get('/favorite'),
  remove: (productId: number) => request.delete(`/favorite/${productId}`),
}
