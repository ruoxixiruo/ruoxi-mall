import request from './request'

export const adminApi = {
  // 商品
  listProducts: (params: Record<string, any>) => request.get('/admin/product', { params }),
  createProduct: (formData: FormData) => request.post('/admin/product', formData, { headers: { 'Content-Type': 'multipart/form-data' } }),
  updateProduct: (id: number, formData: FormData) => request.put(`/admin/product/${id}`, formData, { headers: { 'Content-Type': 'multipart/form-data' } }),
  deleteProduct: (id: number) => request.delete(`/admin/product/${id}`),
  toggleProductStatus: (id: number, status: number) => request.put(`/admin/product/${id}/status?status=${status}`, {}),
  toggleSkuStatus: (skuId: number, status: number) => request.put(`/admin/product/sku/${skuId}/status?status=${status}`, {}),

  // 文件上传
  uploadImage: (file: File, dir = 'product') => {
    const fd = new FormData()
    fd.append('file', file)
    fd.append('dir', dir)
    return request.post('/admin/file/upload/image', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
  },

  // 分类
  listCategories: () => request.get('/admin/category'),
  createCategory: (data: any) => request.post('/admin/category', data),
  updateCategory: (id: number, data: any) => request.put(`/admin/category/${id}`, data),
  deleteCategory: (id: number) => request.delete(`/admin/category/${id}`),

  // 用户
  listUsers: (params: any) => request.get('/admin/user', { params }),
  createUser: (data: any) => request.post('/admin/user', data),
  toggleUserStatus: (id: number, status: number) => request.put(`/admin/user/${id}/status`, null, { params: { status } }),
  resetPassword: (id: number) => request.put(`/admin/user/${id}/password`),

  // 优惠券
  listCoupons: () => request.get('/admin/coupon'),
  createCoupon: (data: any) => request.post('/admin/coupon', data),
  updateCoupon: (id: number, data: any) => request.put(`/admin/coupon/${id}`, data),
  deleteCoupon: (id: number) => request.delete(`/admin/coupon/${id}`),
}
