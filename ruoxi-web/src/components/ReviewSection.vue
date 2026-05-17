<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { reviewApi } from '@/api/review'
import { useUserStore } from '@/stores/user'

const props = defineProps<{ productId: number }>()
const user = useUserStore()

interface ReviewVO {
  id: number; userId: number; username: string; content: string;
  rating: number; likesCount: number; liked: boolean; createdAt: string;
  replies?: ReviewVO[];
}
const reviews = ref<ReviewVO[]>([])
const visibleCount = ref(3)
const showAll = () => { visibleCount.value = reviews.value.length }
const visibleReviews = computed(() => reviews.value.slice(0, visibleCount.value))
const newContent = ref('')
const newRating = ref(5)
const replyContent = ref<Record<number, string>>({})
const showReply = ref<Set<number>>(new Set())

async function load() {
  const res: any = await reviewApi.list(props.productId)
  reviews.value = res.data || res || []
}

async function submitReview() {
  if (!newContent.value.trim()) return
  await reviewApi.create({ productId: props.productId, content: newContent.value, rating: newRating.value })
  newContent.value = ''
  newRating.value = 5
  load()
}

async function toggleLike(review: ReviewVO) {
  await reviewApi.like(review.id)
  review.liked = !review.liked
  review.likesCount += review.liked ? 1 : -1
}

async function submitReply(reviewId: number) {
  const content = replyContent.value[reviewId]?.trim()
  if (!content) return
  await reviewApi.reply(reviewId, content)
  replyContent.value[reviewId] = ''
  showReply.value.delete(reviewId)
  load()
}

function stars(n: number) {
  return '★'.repeat(n) + '☆'.repeat(5 - n)
}

function timeAgo(d: string) {
  const diff = Date.now() - new Date(d).getTime()
  const mins = Math.floor(diff / 60000)
  if (mins < 60) return mins + '分钟前'
  const hours = Math.floor(mins / 60)
  if (hours < 24) return hours + '小时前'
  return Math.floor(hours / 24) + '天前'
}

onMounted(load)
</script>

<template>
  <div class="review-section">
    <h2>商品评价 ({{ reviews.length }})</h2>

    <!-- 发表评价 -->
    <div v-if="user.isLoggedIn" class="review-form">
      <div class="rating-row">
        <span class="stars">{{ stars(newRating) }}</span>
        <span class="rating-hint" v-if="newRating === 5">非常好</span>
        <span class="rating-hint" v-else-if="newRating >= 4">好</span>
        <span class="rating-hint" v-else-if="newRating >= 3">一般</span>
        <span class="rating-hint" v-else-if="newRating >= 2">差</span>
        <span class="rating-hint" v-else>非常差</span>
        <input type="range" v-model.number="newRating" min="1" max="5" style="width:100px;margin-left:8px" />
      </div>
      <textarea v-model="newContent" placeholder="分享您的使用体验..." rows="3" />
      <button class="btn btn-primary btn-sm" @click="submitReview">发表评价</button>
    </div>
    <p v-else class="text-sm text-secondary"><router-link to="/login">登录</router-link>后可以评价</p>

    <!-- 评价列表 -->
    <div v-if="reviews.length" class="review-list">
      <div v-for="r in visibleReviews" :key="r.id" class="review-item">
        <div class="review-avatar">{{ r.username?.charAt(0) }}</div>
        <div class="review-body">
          <div class="review-header">
            <strong>{{ r.username }}</strong>
            <span class="stars small">{{ stars(r.rating) }}</span>
            <span class="time">{{ timeAgo(r.createdAt) }}</span>
          </div>
          <p class="review-content">{{ r.content }}</p>
          <div class="review-actions">
            <button class="btn-like" :class="{ liked: r.liked }" @click="user.isLoggedIn ? toggleLike(r) : null">
              {{ r.liked ? '👍' : '👍' }} {{ r.likesCount || '' }}
            </button>
            <button v-if="user.isAdmin" class="btn-reply"
              @click="showReply.has(r.id) ? showReply.delete(r.id) : showReply.add(r.id)">
              回复
            </button>
          </div>

          <!-- 管理员回复 -->
          <div v-if="r.replies?.length" class="reply-list">
            <div v-for="rp in r.replies" :key="rp.id" class="reply-item">
              <strong class="admin-tag">商家</strong>
              <span>{{ rp.content }}</span>
              <span class="time">{{ timeAgo(rp.createdAt) }}</span>
              <button class="btn-like" :class="{ liked: rp.liked }"
                @click="user.isLoggedIn ? toggleLike(rp) : null" style="margin-left:8px">
                👍 {{ rp.likesCount || '' }}
              </button>
            </div>
          </div>

          <!-- 回复输入框 -->
          <div v-if="showReply.has(r.id)" class="reply-form">
            <textarea v-model="replyContent[r.id]" placeholder="输入回复..." rows="2" />
            <button class="btn btn-primary btn-sm" @click="submitReply(r.id)">回复</button>
          </div>
        </div>
      </div>
    </div>
    <div v-if="reviews.length > visibleCount" class="show-more" @click="showAll">
      查看更多评价 (共{{ reviews.length }}条) <span class="arrow-down">▼</span>
    </div>
    <div v-else-if="!reviews.length" class="empty-review">暂无评价，成为第一个评价的人吧</div>
  </div>
</template>

<style scoped>
.review-section { margin-top: 32px; padding: 28px 32px; background: #fff; border-radius: var(--radius);
  box-shadow: 0 2px 12px rgba(0,0,0,0.04); }
.review-section h2 { font-size: 1.1rem; margin: 0 0 20px; }

.review-form { margin-bottom: 24px; padding-bottom: 20px; border-bottom: 1px solid var(--border); }
.review-form textarea { width: 100%; padding: 10px 12px; border: 1px solid var(--border-dark);
  border-radius: var(--radius-sm); font-size: 0.88rem; outline: none; resize: vertical; box-sizing: border-box; margin: 8px 0; }
.review-form textarea:focus { border-color: var(--primary); }
.rating-row { display: flex; align-items: center; gap: 4px; }
.stars { color: #f39c12; letter-spacing: 2px; }
.stars.small { font-size: 0.82rem; letter-spacing: 1px; }
.rating-hint { font-size: 0.8rem; color: var(--text-secondary); margin-left: 8px; }

.review-list { display: flex; flex-direction: column; gap: 16px; }
.review-item { display: flex; gap: 12px; }
.review-avatar { width: 40px; height: 40px; border-radius: 50%; background: var(--primary);
  color: #fff; display: flex; align-items: center; justify-content: center;
  font-size: 0.9rem; font-weight: 600; flex-shrink: 0; }
.review-header { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.review-header strong { font-size: 0.9rem; }
.review-content { font-size: 0.9rem; color: #333; margin: 6px 0; line-height: 1.6; }
.review-actions { display: flex; align-items: center; gap: 12px; margin-top: 6px; }
.time { font-size: 0.72rem; color: #aaa; }
.btn-like, .btn-reply { border: none; background: none; font-size: 0.8rem; cursor: pointer; color: var(--text-secondary);
  padding: 2px 8px; border-radius: 4px; }
.btn-like:hover, .btn-reply:hover { background: #f0f0f0; }
.btn-like.liked { color: var(--primary); }

.reply-list { margin-top: 10px; margin-left: 0; padding-left: 12px; border-left: 3px solid #f0f0f0; }
.reply-item { font-size: 0.85rem; padding: 6px 0; display: flex; align-items: center; gap: 6px; flex-wrap: wrap; }
.admin-tag { background: var(--primary); color: #fff; padding: 1px 6px; border-radius: 3px; font-size: 0.7rem; }

.reply-form { margin-top: 8px; }
.reply-form textarea { width: 100%; padding: 8px 10px; border: 1px solid var(--border-dark);
  border-radius: var(--radius-sm); font-size: 0.85rem; outline: none; resize: vertical; box-sizing: border-box; }
.reply-form textarea:focus { border-color: var(--primary); }
.reply-form .btn { margin-top: 6px; }

.show-more { text-align: center; padding: 16px 0; color: var(--text-secondary); font-size: 0.88rem;
  cursor: pointer; border-top: 1px solid var(--border); }
.show-more:hover { color: var(--primary); }
.arrow-down { font-size: 0.7rem; }
.empty-review { text-align: center; padding: 32px 0; color: var(--text-secondary); font-size: 0.9rem; }
</style>
