<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useConditionStore } from '../stores/condition'

const router = useRouter()
const auth = useAuthStore()
const condition = useConditionStore()

const tripDays = computed(() => {
  const start = new Date(`${condition.startDate}T00:00:00`)
  const end = new Date(`${condition.endDate}T00:00:00`)
  const days = Math.max(Math.round((end.getTime() - start.getTime()) / 86400000) + 1, 1)
  return {
    days,
    nights: Math.max(days - 1, 0),
  }
})

function cancelSetup() {
  if (window.history.state?.back) {
    router.back()
    return
  }
  router.push('/planner')
}

function logout() {
  auth.logout()
  router.push('/')
}

function formatNumber(value: number) {
  return Number.isFinite(value) ? value.toLocaleString() : ''
}

function parseCurrencyInput(value: string) {
  const numeric = value.replace(/[^\d]/g, '')
  return numeric ? Number(numeric) : 0
}

function updateBudgetPerPerson(event: Event) {
  condition.budgetPerPerson = parseCurrencyInput((event.target as HTMLInputElement).value)
}

function updateBudgetMax(event: Event) {
  condition.budgetMax = parseCurrencyInput((event.target as HTMLInputElement).value)
}
</script>

<template>
  <main class="setup-page">
    <div class="setup-shell">
      <header class="setup-header">
        <div>
          <p class="eyebrow">여행 조건</p>
          <h1>{{ condition.region }} {{ tripDays.nights }}박 {{ tripDays.days }}일</h1>
        </div>
        <nav>
          <button class="secondary-button" type="button" @click="cancelSetup">취소</button>
          <button class="secondary-button" type="button" @click="logout">로그아웃</button>
        </nav>
      </header>

      <section class="setup-layout">
        <aside class="setup-summary">
          <div>
            <span>지역</span>
            <strong>{{ condition.region }}</strong>
          </div>
          <div>
            <span>일정</span>
            <strong>{{ condition.startDate }} - {{ condition.endDate }}</strong>
          </div>
          <div>
            <span>인원</span>
            <strong>{{ condition.headcount }}명</strong>
          </div>
          <div>
            <span>1인당 예산</span>
            <strong>{{ condition.budgetPerPerson.toLocaleString() }}원</strong>
          </div>
        </aside>

        <section class="panel setup-form">
          <div class="setup-form-heading">
            <h2>조건 설정</h2>
            <span>{{ condition.theme || '전체 테마' }}</span>
          </div>

          <div class="form-grid">
            <label>
              지역
              <select v-model="condition.region">
                <option value="강릉">강릉</option>
                <option value="강원">강원</option>
                <option value="부산">부산</option>
              </select>
            </label>
            <label>
              관심 테마
              <select v-model="condition.theme">
                <option value="">전체</option>
                <option value="관광">관광</option>
                <option value="축제">축제</option>
                <option value="숙박">숙박</option>
              </select>
            </label>
            <label>
              시작일
              <input v-model="condition.startDate" type="date" />
            </label>
            <label>
              종료일
              <input v-model="condition.endDate" type="date" />
            </label>
            <label>
              인원수
              <input v-model.number="condition.headcount" type="number" min="1" />
            </label>
            <label>
              1인당 예산
              <input
                :value="formatNumber(condition.budgetPerPerson)"
                inputmode="numeric"
                autocomplete="off"
                @input="updateBudgetPerPerson"
              />
            </label>
            <label class="wide-field">
              지도 표시 최대 비용
              <input
                :value="formatNumber(condition.budgetMax)"
                inputmode="numeric"
                autocomplete="off"
                @input="updateBudgetMax"
              />
            </label>
          </div>

          <div class="setup-actions">
            <button class="secondary-button" type="button" @click="cancelSetup">취소</button>
            <button class="primary-button" type="button" @click="router.push('/planner')">지도에서 장소 찾기</button>
          </div>
        </section>
      </section>
    </div>
  </main>
</template>
