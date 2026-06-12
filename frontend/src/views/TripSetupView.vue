<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useConditionStore } from '../stores/condition'

const router = useRouter()
const condition = useConditionStore()
</script>

<template>
  <main class="setup-page">
    <section class="page-heading">
      <p class="eyebrow">여행 조건</p>
      <h1>강릉 1박 2일 조건을 설정합니다</h1>
    </section>

    <section class="panel form-grid">
      <label>
        지역
        <select v-model="condition.region">
          <option value="강릉">강릉</option>
          <option value="강원">강원</option>
          <option value="부산">부산</option>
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
        관심 테마
        <select v-model="condition.theme">
          <option value="">전체</option>
          <option value="관광">관광</option>
          <option value="축제">축제</option>
          <option value="숙박">숙박</option>
        </select>
      </label>
      <label>
        인원수
        <input v-model.number="condition.headcount" type="number" min="1" />
      </label>
      <label>
        1인당 예산
        <input v-model.number="condition.budgetPerPerson" type="number" min="0" />
      </label>
      <label>
        지도 표시 최대 비용
        <input v-model.number="condition.budgetMax" type="number" min="0" />
      </label>
      <button class="primary-button" type="button" @click="router.push('/planner')">지도에서 장소 찾기</button>
    </section>
  </main>
</template>
