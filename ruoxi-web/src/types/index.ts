export interface UserVO {
  id: number
  username: string
  email: string
  phone: string
  avatar: string
  status: number
  role: number
  createdAt: string
}

export interface AddressVO {
  id: number
  receiver: string
  phone: string
  province: string
  city: string
  district: string
  detail: string
  isDefault: number
}

export interface ProductVO {
  id: number
  categoryId: number
  categoryName: string
  name: string
  description: string
  detailHtml: string
  price: number
  stock: number
  imageUrl: string
  images: ImageVO[]
  skus: SkuVO[]
}

export interface ImageVO {
  id: number
  imageUrl: string
  isMain: number
  sortOrder: number
}

export interface SkuVO {
  id: number
  name: string
  price: number
  stock: number
  skuCode: string
  imageUrl: string
  status: number
}
}

export interface CartVO {
  id: number
  productId: number
  skuId: number | null
  productName: string
  skuName: string
  productImage: string
  price: number
  quantity: number
  selected: number
  stock: number
}

export interface OrderVO {
  id: number
  userId: number
  orderNo: string
  totalPrice: number
  discountAmount: number
  payAmount: number
  userCouponId: number | null
  status: number
  statusText: string
  receiver: string
  phone: string
  address: string
  createdAt: string
  items: OrderItemVO[]
}

export interface OrderItemVO {
  productId: number
  productName: string
  price: number
  quantity: number
}

export interface CouponVO {
  id: number
  couponId: number
  name: string
  type: number
  value: number
  minAmount: number
  endTime: string
  status: number
  description: string
}

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
}
