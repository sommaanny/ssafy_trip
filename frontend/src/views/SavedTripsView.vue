<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { deleteTripPlan, fetchTripPlan, fetchTripPlans, type TripPlanDetail, type TripPlanListItem } from '../api/trips'

const router = useRouter()
const trips = ref<TripPlanListItem[]>([])
const selected = ref<TripPlanDetail | null>(null)
const loading = ref(false)
const message = ref('')

const autoBenefits = computed(() => selected.value?.days.flatMap((day) =>
  day.items.flatMap((item) => item.benefits.filter((benefit) => benefit.calculationType === 'AUTO')),
) ?? [])
const referenceBenefits = computed(() => selected.value?.days.flatMap((day) =>
  day.items.flatMap((item) => item.benefits.filter((benefit) => benefit.calculationType === 'REFERENCE')),
) ?? [])
const externalBenefits = computed(() => selected.value?.days.flatMap((day) =>
  day.items.flatMap((item) => item.benefits.filter((benefit) => benefit.calculationType === 'EXTERNAL_REQUIRED')),
) ?? [])

function currency(value: number) {
  return `${value.toLocaleString()}원`
}

async function loadTrips() {
  loading.value = true
  message.value = ''
  try {
    trips.value = await fetchTripPlans()
    if (trips.value.length > 0) {
      await selectTrip(trips.value[0].id)
    } else {
      selected.value = null
    }
  } catch (error) {
    message.value = '저장된 여행을 불러오지 못했습니다. 로그인 상태를 확인하세요.'
  } finally {
    loading.value = false
  }
}

async function selectTrip(tripPlanId: number) {
  selected.value = await fetchTripPlan(tripPlanId)
}

async function removeTrip(tripPlanId: number) {
  await deleteTripPlan(tripPlanId)
  await loadTrips()
}

onMounted(loadTrips)
</script>

<template>
  <main class="saved-page">
    <header class="topbar">
      <div>
        <p class="eyebrow">저장된 여행</p>
        <h1>내 여행 목록</h1>
      </div>
      <button class="secondary-button" type="button" @click="router.push('/planner')">플래너로 돌아가기</button>
    </header>

    <section class="saved-layout">
      <aside class="panel saved-sidebar">
        <div class="section-title">
          <h2>여행 목록</h2>
          <button class="secondary-button" type="button" @click="loadTrips">새로고침</button>
        </div>
        <p v-if="loading" class="muted">불러오는 중입니다.</p>
        <p v-if="message" class="status">{{ message }}</p>
        <div v-if="trips.length === 0 && !loading" class="empty-state">저장된 여행 계획이 없습니다.</div>
        <button
          v-for="trip in trips"
          :key="trip.id"
          class="saved-trip-button"
          :class="{ active: selected?.id === trip.id }"
          type="button"
          @click="selectTrip(trip.id)"
        >
          <strong>{{ trip.title }}</strong>
          <span>{{ trip.startDate }} - {{ trip.endDate }}</span>
          <small>1인당 {{ currency(trip.estimatedCostPerPerson) }}</small>
        </button>
      </aside>

      <section v-if="selected" class="panel saved-detail">
        <div class="detail-header">
          <div>
            <p class="eyebrow">{{ selected.region }}</p>
            <h2>{{ selected.title }}</h2>
          </div>
          <button class="secondary-button" type="button" @click="removeTrip(selected.id)">삭제</button>
        </div>

        <div class="receipt-box saved-receipt">
          <div class="receipt-line">
            <span>총 비용</span>
            <strong>{{ currency(selected.costSummary.totalCost) }}</strong>
          </div>
          <div class="receipt-line discount">
            <span>자동 적용 혜택</span>
            <strong>-{{ currency(selected.costSummary.autoDiscountTotal) }}</strong>
          </div>
          <div class="receipt-line total">
            <span>최종 예상 비용</span>
            <strong>{{ currency(selected.costSummary.finalEstimatedCost) }}</strong>
          </div>
          <div class="receipt-line">
            <span>1인당 예상 비용</span>
            <strong>{{ currency(selected.costSummary.estimatedCostPerPerson) }}</strong>
          </div>
        </div>

        <div class="saved-days">
          <section v-for="day in selected.days" :key="day.dayNumber" class="saved-day">
            <h3>Day {{ day.dayNumber }}</h3>
            <article v-for="item in day.items" :key="item.id" class="saved-item">
              <span>{{ item.title }}</span>
              <strong>{{ currency(item.finalCost) }}</strong>
            </article>
          </section>
        </div>

        <section class="benefit-groups saved-benefits">
          <div>
            <h3>자동 적용 혜택</h3>
            <p v-for="benefit in autoBenefits" :key="`auto-${benefit.benefitId}`">
              {{ benefit.title }} -{{ currency(benefit.appliedDiscountAmount) }}
            </p>
            <p v-if="autoBenefits.length === 0">없음</p>
          </div>
          <div>
            <h3>참고 혜택</h3>
            <p v-for="benefit in referenceBenefits" :key="`ref-${benefit.benefitId}`">{{ benefit.title }}</p>
            <p v-if="referenceBenefits.length === 0">없음</p>
          </div>
          <div>
            <h3>외부 신청 필요</h3>
            <p v-for="benefit in externalBenefits" :key="`external-${benefit.benefitId}`">{{ benefit.title }}</p>
            <p v-if="externalBenefits.length === 0">없음</p>
          </div>
        </section>
      </section>
    </section>
  </main>
</template>
