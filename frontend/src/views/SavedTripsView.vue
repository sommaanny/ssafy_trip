<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { deleteTripPlan, fetchTripPlan, fetchTripPlans, type TripPlanDetail, type TripPlanListItem } from '../api/trips'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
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

function safeFilename(value: string) {
  return value.replace(/[\\/:*?"<>|]/g, '_').trim() || 'trip-plan'
}

function downloadFile(filename: string, content: string, type: string) {
  const blob = new Blob([content], { type })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(url)
}

function markdownLineItem(label: string, value: string | number) {
  return `- ${label}: ${value}`
}

function exportMarkdown() {
  if (!selected.value) return
  const trip = selected.value
  const lines = [
    `# ${trip.title}`,
    '',
    '## 여행 정보',
    '',
    markdownLineItem('지역', trip.region),
    markdownLineItem('기간', `${trip.startDate} - ${trip.endDate}`),
    markdownLineItem('인원', `${trip.headcount}명`),
    markdownLineItem('1인당 예산', currency(trip.budgetPerPerson)),
    markdownLineItem('관심 테마', trip.selectedTheme || '전체'),
    '',
    '## 비용 요약',
    '',
    markdownLineItem('총 비용', currency(trip.costSummary.totalCost)),
    markdownLineItem('자동 적용 혜택', `-${currency(trip.costSummary.autoDiscountTotal)}`),
    markdownLineItem('최종 예상 비용', currency(trip.costSummary.finalEstimatedCost)),
    markdownLineItem('1인당 예상 비용', currency(trip.costSummary.estimatedCostPerPerson)),
    '',
    '## 일정',
    '',
    ...trip.days.flatMap((day) => [
      `### Day ${day.dayNumber} (${day.tripDate})`,
      '',
      ...(day.items.length === 0
        ? ['- 등록된 일정이 없습니다.']
        : day.items.map((item) => {
            const memo = item.memo ? ` - ${item.memo}` : ''
            return `- ${item.title} (${item.itemType}): ${currency(item.finalCost)}${memo}`
          })),
      '',
    ]),
    '## 혜택',
    '',
    ...trip.days.flatMap((day) =>
      day.items.flatMap((item) =>
        item.benefits.map((benefit) =>
          `- Day ${day.dayNumber} / ${item.title}: ${benefit.title} (${benefit.calculationType}, ${currency(benefit.appliedDiscountAmount)})`,
        ),
      ),
    ),
  ]

  downloadFile(`${safeFilename(trip.title)}.md`, lines.join('\n'), 'text/markdown;charset=utf-8')
}

function csvCell(value: string | number | null) {
  return `"${String(value ?? '').replaceAll('"', '""')}"`
}

function exportCsv() {
  if (!selected.value) return
  const trip = selected.value
  const rows = [
    ['Day', 'Date', 'Title', 'Type', 'Address', 'Base Cost', 'Discount', 'Final Cost', 'Memo', 'Benefits'],
    ...trip.days.flatMap((day) =>
      day.items.map((item) => [
        day.dayNumber,
        day.tripDate,
        item.title,
        item.itemType,
        item.address,
        item.baseCost,
        item.discountAmount,
        item.finalCost,
        item.memo,
        item.benefits.map((benefit) => `${benefit.title}(${benefit.calculationType})`).join('; '),
      ]),
    ),
  ]
  const csv = rows.map((row) => row.map(csvCell).join(',')).join('\n')

  downloadFile(`${safeFilename(trip.title)}.csv`, `\uFEFF${csv}`, 'text/csv;charset=utf-8')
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

function logout() {
  auth.logout()
  router.push('/')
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
      <nav>
        <button class="secondary-button" type="button" @click="router.push('/planner')">플래너로 돌아가기</button>
        <button class="secondary-button" type="button" @click="logout">로그아웃</button>
      </nav>
    </header>

    <section class="saved-hero" aria-label="저장된 여행 요약">
      <div>
        <span>저장된 계획</span>
        <strong>{{ trips.length }}</strong>
      </div>
      <div v-if="selected">
        <span>선택한 여행</span>
        <strong>{{ selected.region }} · {{ selected.headcount }}명</strong>
      </div>
      <div v-if="selected">
        <span>1인 예상 비용</span>
        <strong>{{ currency(selected.costSummary.estimatedCostPerPerson) }}</strong>
      </div>
      <button class="primary-button" type="button" @click="router.push('/setup')">새 여행 만들기</button>
    </section>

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
          <small>{{ trip.headcount }}명</small>
          <small>1인당 {{ currency(trip.estimatedCostPerPerson) }}</small>
        </button>
      </aside>

      <section v-if="selected" class="panel saved-detail">
        <div class="detail-header">
          <div>
            <p class="eyebrow">{{ selected.region }}</p>
            <h2>{{ selected.title }}</h2>
          </div>
          <div class="export-actions">
            <button class="secondary-button" type="button" @click="exportMarkdown">Markdown</button>
            <button class="secondary-button" type="button" @click="exportCsv">CSV</button>
            <button class="secondary-button" type="button" @click="removeTrip(selected.id)">삭제</button>
          </div>
        </div>

        <div class="receipt-box saved-receipt">
          <div class="receipt-line">
            <span>여행 인원</span>
            <strong>{{ selected.headcount }}명</strong>
          </div>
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
