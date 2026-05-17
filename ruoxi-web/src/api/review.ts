import request from './request'

export const reviewApi = {
  list: (productId: number) => request.get(`/review/product/${productId}`),
  create: (data: { productId: number; content: string; rating: number }) => request.post('/review', data),
  append: (productId: number, content: string) => request.post(`/review/product/${productId}/append`, { content }),
  like: (reviewId: number) => request.post(`/review/${reviewId}/like`),
  reply: (reviewId: number, content: string) => request.post(`/review/${reviewId}/reply`, { content }),
}
