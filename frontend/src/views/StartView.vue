<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()

function logout() {
  auth.logout()
  router.push('/')
}
</script>

<template>
  <main class="auth-page">
    <section class="auth-intro">
      <p class="eyebrow">시작하기</p>
      <h1>어디로 이동할까요?</h1>
      <p>새 여행 조건을 설정하거나 이전에 저장한 여행 계획을 확인할 수 있습니다.</p>
    </section>

    <section class="panel start-actions" aria-label="로그인 후 이동 선택">
      <button class="primary-button" type="button" @click="router.push('/setup')">여행 조건 설정</button>
      <button class="secondary-button" type="button" @click="router.push('/trips')">내 여행 계획 보기</button>
      <button v-if="auth.user?.role === 'ADMIN'" class="secondary-button" type="button" @click="router.push('/admin/batch')">배치 관리</button>
      <button class="secondary-button" type="button" @click="logout">로그아웃</button>
    </section>
  </main>
</template>
