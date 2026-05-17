import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { cartApi } from '@/api/cart'
import type { CartVO } from '@/types'

export const useCartStore = defineStore('cart', () => {
  const items = ref<CartVO[]>([])
  const count = computed(() => items.value.filter(i => i.selected).reduce((s, i) => s + i.quantity, 0))
  const selectedTotal = computed(() =>
    items.value.filter(i => i.selected).reduce((s, i) => s + i.price * i.quantity, 0)
  )

  async function fetchCart() {
    const res: any = await cartApi.list()
    items.value = res.data || []
  }

  async function addToCart(productId: number, skuId: number | null, quantity: number) {
    await cartApi.add(productId, skuId, quantity)
    await fetchCart()
  }

  async function updateQuantity(cartId: number, qty: number) {
    await cartApi.updateQty(cartId, qty)
    await fetchCart()
  }

  async function removeItem(cartId: number) {
    await cartApi.remove(cartId)
    await fetchCart()
  }

  async function toggleSelect(cartId: number) {
    await cartApi.toggleSelect(cartId)
    await fetchCart()
  }

  return { items, count, selectedTotal, fetchCart, addToCart, updateQuantity, removeItem, toggleSelect }
})
