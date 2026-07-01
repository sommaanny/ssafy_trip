<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const email = ref('demo@example.com')
const password = ref('password123')
const nickname = ref('강릉러버')
const mode = ref<'login' | 'signup'>('signup')
const message = ref('')

async function submit() {
  message.value = ''
  try {
    if (mode.value === 'signup') {
      await auth.signup(email.value, password.value, nickname.value)
    } else {
      await auth.login(email.value, password.value)
    }
    router.push('/start')
  } catch (error) {
    message.value = '인증 요청에 실패했습니다. 이메일 중복 또는 비밀번호를 확인하세요.'
  }
}
</script>

<template>
  <main class="auth-page">
    <section class="auth-intro">
      <p class="eyebrow">혜택루트</p>
      <h1>친구 여행, 혜택까지 보고 정하세요</h1>
      <p>지도에서 관광지와 축제, 혜택 숙박지를 고르면 Day별 일정과 예상 비용이 정리됩니다.</p>
    </section>

    <form class="panel auth-form" @submit.prevent="submit">
      <div class="segmented">
        <button type="button" :class="{ active: mode === 'signup' }" @click="mode = 'signup'">회원가입</button>
        <button type="button" :class="{ active: mode === 'login' }" @click="mode = 'login'">로그인</button>
      </div>
      <label v-if="mode === 'signup'">
        닉네임
        <input v-model="nickname" required />
      </label>
      <label>
        아이디/이메일
        <input v-model="email" type="text" required />
      </label>
      <label>
        비밀번호
        <input v-model="password" type="password" required minlength="8" />
      </label>
      <button class="primary-button" type="submit">{{ mode === 'signup' ? '회원가입' : '로그인' }}</button>
      <p class="status">{{ message || '회원가입 후 저장한 여행 계획을 다시 불러올 수 있습니다.' }}</p>
    </form>
  </main>
</template>
