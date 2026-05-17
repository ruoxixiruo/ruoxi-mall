import request from './request'

export const productApi = {
  list: (params: Record<string, any>) =>
    request.get('/product', { params }),
  detail: (id: number) =>
    request.get(`/product/${id}`),
  recommend: () =>
    request.get('/product/recommend'),
  recommendHot: () =>
    request.get('/product/recommend/hot'),
  recommendRelated: (id: number) =>
    request.get(`/product/${id}/recommend`),
  categories: () =>
    request.get('/product/categories')
}
