<script setup lang="ts">
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { fetchPlace, fetchPlaces, type Benefit, type Place } from '../api/places'
import { createTripPlan } from '../api/trips'
import { useAuthStore } from '../stores/auth'
import { useConditionStore } from '../stores/condition'
import { usePlannerStore, type PlannerItem } from '../stores/planner'

declare global {
  interface Window {
    kakao?: any
  }
}

const router = useRouter()
const auth = useAuthStore()
const condition = useConditionStore()
const planner = usePlannerStore()

const places = ref<Place[]>([])
const selected = ref<{ place: Place; benefits: Benefit[] } | null>(null)
const loading = ref(false)
const selectedDay = ref(1)
const saving = ref(false)
const saveMessage = ref('')
const mapContainer = ref<HTMLElement | null>(null)
const kakaoMapReady = ref(false)
const kakaoMapError = ref('')

let kakaoMap: any = null
let kakaoMarkers: any[] = []
let kakaoOverlays: any[] = []
let markerImageFrame = 0

const kakaoMarkerImage = `data:image/svg+xml;charset=UTF-8,${encodeURIComponent(`
<svg xmlns="http://www.w3.org/2000/svg" width="34" height="46" viewBox="0 0 34 46">
  <path fill="#d83a2e" stroke="#9f2119" stroke-width="2" d="M17 45s15-16.3 15-28A15 15 0 1 0 2 17c0 11.7 15 28 15 28Z"/>
  <circle cx="17" cy="17" r="6" fill="#fff"/>
</svg>
`)}`

function createKakaoMarkerImage() {
  if (!kakaoMap || !window.kakao?.maps) return null
  const level = kakaoMap.getLevel()
  const scale = Math.min(Math.max(1.55 - level * 0.09, 0.72), 1.28)
  const width = Math.round(34 * scale)
  const height = Math.round(46 * scale)

  return new window.kakao.maps.MarkerImage(
    kakaoMarkerImage,
    new window.kakao.maps.Size(width, height),
    { offset: new window.kakao.maps.Point(Math.round(width / 2), height) },
  )
}

function updateKakaoMarkerImages() {
  if (markerImageFrame) return
  markerImageFrame = window.requestAnimationFrame(() => {
    markerImageFrame = 0
    const markerImage = createKakaoMarkerImage()
    if (!markerImage) return
    kakaoMarkers.forEach((marker) => marker.setImage(markerImage))
  })
}

const manualType = ref('TRANSPORT')
const manualTitle = ref('서울-강릉 KTX')
const manualCost = ref(220000)
const manualMemo = ref('4인 왕복 기준')

const dayNumbers = computed(() => {
  const start = new Date(`${condition.startDate}T00:00:00`)
  const end = new Date(`${condition.endDate}T00:00:00`)
  const dayCount = Math.max(Math.round((end.getTime() - start.getTime()) / 86400000) + 1, 1)
  return Array.from({ length: dayCount }, (_, index) => index + 1)
})

const receipt = computed(() => planner.costSummary(condition.headcount, condition.budgetPerPerson))
const autoBenefits = computed(() => planner.benefitsByType('AUTO'))
const referenceBenefits = computed(() => planner.benefitsByType('REFERENCE'))
const externalBenefits = computed(() => planner.benefitsByType('EXTERNAL_REQUIRED'))

function currency(value: number) {
  return `${value.toLocaleString()}원`
}

function discountPreview(benefit: Benefit, baseCost: number) {
  if (benefit.discountType === 'RATE') {
    return `${benefit.discountValue}% (${currency(Math.floor((baseCost * benefit.discountValue) / 100))})`
  }
  if (benefit.discountType === 'FREE') {
    return `무료 (${currency(baseCost)})`
  }
  return currency(benefit.discountValue)
}

function mapStyle(place: Place) {
  const latRange = 0.04
  const lngRange = 0.04
  const centerLat = 37.765
  const centerLng = 128.885
  const x = Math.min(Math.max(((place.longitude - (centerLng - lngRange / 2)) / lngRange) * 100, 8), 92)
  const y = Math.min(Math.max((1 - (place.latitude - (centerLat - latRange / 2)) / latRange) * 100, 10), 88)
  return { left: `${x}%`, top: `${y}%` }
}

async function loadPlaces() {
  loading.value = true
  saveMessage.value = ''
  try {
    places.value = await fetchPlaces({
      region: condition.region,
      theme: condition.theme || undefined,
      budgetMax: condition.budgetMax,
    })
    await nextTick()
    renderKakaoMarkers()
  } finally {
    loading.value = false
  }
}

async function selectPlace(placeId: number) {
  selected.value = await fetchPlace(placeId)
}

function addSelectedPlace() {
  if (!selected.value) return
  planner.addPlace(selectedDay.value, selected.value.place, selected.value.benefits)
}

function addManualItem() {
  if (!manualTitle.value.trim() || manualCost.value < 0) return
  planner.addManual(selectedDay.value, manualType.value, manualTitle.value.trim(), manualCost.value, manualMemo.value)
  manualTitle.value = ''
  manualCost.value = 0
  manualMemo.value = ''
}

async function copyAddress(address: string) {
  await navigator.clipboard?.writeText(address)
}

function updateCost(item: PlannerItem, event: Event) {
  const value = Number((event.target as HTMLInputElement).value)
  planner.updateItemCost(item.localId, Number.isFinite(value) ? value : 0)
}

async function saveTrip() {
  if (planner.items.length === 0) {
    saveMessage.value = '일정 항목을 1개 이상 추가한 뒤 저장하세요.'
    return
  }
  saving.value = true
  saveMessage.value = ''
  try {
    await createTripPlan({
      title: `${condition.region} ${dayNumbers.value.length - 1}박 ${dayNumbers.value.length}일 여행`,
      region: condition.region,
      startDate: condition.startDate,
      endDate: condition.endDate,
      headcount: condition.headcount,
      budgetPerPerson: condition.budgetPerPerson,
      budgetMin: 0,
      budgetMax: condition.budgetMax,
      selectedBenefitType: condition.benefitType,
      selectedTheme: condition.theme,
      days: planner.toTripDays(condition.startDate, condition.endDate),
      costSummary: receipt.value,
    })
    saveMessage.value = '여행 계획을 저장했습니다.'
    router.push('/trips')
  } catch (error) {
    saveMessage.value = '저장에 실패했습니다. 로그인 상태를 확인하세요.'
  } finally {
    saving.value = false
  }
}

function logout() {
  auth.logout()
  router.push('/')
}

function loadKakaoSdk() {
  const appKey = import.meta.env.VITE_KAKAO_MAP_KEY
  if (!appKey) {
    kakaoMapError.value = 'Kakao Map 키가 없어 간이 지도를 표시합니다.'
    return Promise.reject(new Error('Missing Kakao Map key'))
  }
  if (window.kakao?.maps) {
    return Promise.resolve()
  }

  return new Promise<void>((resolve, reject) => {
    const existing = document.querySelector<HTMLScriptElement>('script[data-kakao-map-sdk="true"]')
    if (existing) {
      existing.addEventListener('load', () => resolve(), { once: true })
      existing.addEventListener('error', () => reject(new Error('Kakao Map SDK load failed')), { once: true })
      return
    }

    const script = document.createElement('script')
    script.dataset.kakaoMapSdk = 'true'
    script.src = `https://dapi.kakao.com/v2/maps/sdk.js?appkey=${appKey}&autoload=false`
    script.async = true
    script.onload = () => resolve()
    script.onerror = () => reject(new Error('Kakao Map SDK load failed'))
    document.head.appendChild(script)
  })
}

async function initKakaoMap() {
  try {
    await loadKakaoSdk()
    await nextTick()
    if (!mapContainer.value || !window.kakao?.maps) return

    window.kakao.maps.load(() => {
      const center = new window.kakao.maps.LatLng(37.765, 128.885)
      kakaoMap = new window.kakao.maps.Map(mapContainer.value, {
        center,
        level: 7,
        draggable: true,
        scrollwheel: true,
      })
      kakaoMap.setDraggable(true)
      kakaoMap.setZoomable(true)
      window.kakao.maps.event.addListener(kakaoMap, 'zoom_changed', updateKakaoMarkerImages)
      kakaoMapReady.value = true
      kakaoMapError.value = ''
      nextTick(() => {
        kakaoMap.relayout()
        renderKakaoMarkers()
      })
    })
  } catch (error) {
    kakaoMapReady.value = false
    kakaoMapError.value = 'Kakao Map을 불러오지 못해 간이 지도를 표시합니다.'
  }
}

function renderKakaoMarkers() {
  if (!kakaoMap || !window.kakao?.maps || places.value.length === 0) return

  kakaoMarkers.forEach((marker) => marker.setMap(null))
  kakaoOverlays.forEach((overlay) => overlay.setMap(null))
  kakaoMarkers = []
  kakaoOverlays = []

  const bounds = new window.kakao.maps.LatLngBounds()
  const markerImage = createKakaoMarkerImage()
  places.value.forEach((place) => {
    const position = new window.kakao.maps.LatLng(place.latitude, place.longitude)
    const marker = new window.kakao.maps.Marker({
      map: kakaoMap,
      position,
      title: place.name,
      ...(markerImage ? { image: markerImage } : {}),
    })
    const infoWindow = new window.kakao.maps.InfoWindow({
      content: `<div style="padding:6px 8px;font-size:12px;font-weight:700;">${place.name}</div>`,
    })
    const label = document.createElement('button')
    label.type = 'button'
    label.className = 'kakao-place-label'
    label.textContent = place.name
    label.addEventListener('click', () => {
      kakaoMap.panTo(position)
      selectPlace(place.id)
      infoWindow.open(kakaoMap, marker)
    })
    const overlay = new window.kakao.maps.CustomOverlay({
      map: kakaoMap,
      position,
      content: label,
      yAnchor: 2.2,
      zIndex: 3,
    })
    window.kakao.maps.event.addListener(marker, 'click', () => {
      kakaoMap.panTo(position)
      selectPlace(place.id)
      infoWindow.open(kakaoMap, marker)
    })
    kakaoMarkers.push(marker)
    kakaoOverlays.push(overlay)
    bounds.extend(position)
  })
  kakaoMap.setBounds(bounds)
  window.setTimeout(() => {
    kakaoMap.relayout()
    updateKakaoMarkerImages()
  }, 0)
}

watch(places, renderKakaoMarkers)

onMounted(async () => {
  await loadPlaces()
  await initKakaoMap()
})
</script>

<template>
  <main class="planner-page planner-map-page">
    <section class="planner-map-background" aria-label="카카오맵 장소 선택">
      <div ref="mapContainer" class="kakao-map" :class="{ loading: !kakaoMapReady && !kakaoMapError }"></div>
      <div v-if="!kakaoMapReady && kakaoMapError" class="map-canvas" aria-label="강릉 지도형 장소 선택">
        <button
          v-for="place in places"
          :key="place.id"
          class="map-pin"
          :class="place.category.toLowerCase()"
          :style="mapStyle(place)"
          type="button"
          @click="selectPlace(place.id)"
        >
          <span>{{ place.name }}</span>
        </button>
      </div>
    </section>

    <header class="topbar">
      <div class="planner-title-block">
        <div>
          <p class="eyebrow">지도 플래너</p>
          <div class="planner-title-row">
            <h1>{{ condition.region }} {{ dayNumbers.length - 1 }}박 {{ dayNumbers.length }}일</h1>
            <div class="planner-header-summary" aria-label="여행 조건 요약">
              <span>일정 {{ condition.startDate }} - {{ condition.endDate }}</span>
              <span>인원 {{ condition.headcount }}명</span>
              <span>예산 {{ currency(condition.budgetPerPerson) }}</span>
            </div>
          </div>
        </div>
      </div>
      <nav>
        <button class="secondary-button" type="button" @click="router.push('/setup')">조건 수정</button>
        <button class="secondary-button" type="button" @click="router.push('/trips')">내 여행 목록</button>
        <button class="secondary-button" type="button" @click="logout">로그아웃</button>
        <button class="primary-button" type="button" :disabled="saving" @click="saveTrip">
          {{ saving ? '저장 중' : '여행 저장' }}
        </button>
      </nav>
    </header>

    <section class="planner-layout planner-overlay-layout">
      <section class="map-column">
        <section class="panel floating-window map-place-window">
          <div class="map-header">
            <div>
              <h2>지도에 표시될 장소</h2>
              <p v-if="loading" class="muted">장소 데이터를 불러오는 중입니다.</p>
              <p v-if="kakaoMapError" class="muted">{{ kakaoMapError }}</p>
            </div>
            <button class="secondary-button" type="button" @click="loadPlaces">새로고침</button>
          </div>
          <div class="pin-grid">
            <button v-for="place in places" :key="place.id" class="pin-card" type="button" @click="selectPlace(place.id)">
              <span>{{ place.category }}</span>
              <strong>{{ place.name }}</strong>
              <small>{{ place.address }}</small>
            </button>
          </div>
        </section>

        <article v-if="selected" class="panel floating-window detail-card">
          <div class="detail-header">
            <div>
              <p class="eyebrow">{{ selected.place.category }}</p>
              <h2>{{ selected.place.name }}</h2>
            </div>
            <button class="primary-button" type="button" @click="addSelectedPlace">Day {{ selectedDay }}에 추가</button>
          </div>
          <p>{{ selected.place.description }}</p>
          <dl>
            <div>
              <dt>기본 비용</dt>
              <dd>{{ currency(selected.place.baseCost) }}</dd>
            </div>
            <div>
              <dt>주소</dt>
              <dd class="address-value">
                <span class="address-text" :title="selected.place.address">
                  {{ selected.place.address }}
                  <button
                    class="copy-address-button"
                    type="button"
                    title="주소 복사"
                    aria-label="주소 복사"
                    @click="copyAddress(selected.place.address)"
                  >
                    <svg viewBox="0 0 24 24" aria-hidden="true">
                      <rect x="9" y="9" width="10" height="10" rx="2" />
                      <path d="M5 15V7a2 2 0 0 1 2-2h8" />
                    </svg>
                  </button>
                </span>
              </dd>
            </div>
            <div>
              <dt>공식 링크</dt>
              <dd><a :href="selected.place.sourceUrl" target="_blank" rel="noreferrer">확인</a></dd>
            </div>
          </dl>
          <section class="benefit-groups">
            <div>
              <h3>자동 적용 혜택</h3>
              <p v-if="selected.benefits.filter((benefit) => benefit.calculationType === 'AUTO').length === 0">없음</p>
              <p v-for="benefit in selected.benefits.filter((benefit) => benefit.calculationType === 'AUTO')" :key="benefit.id">
                {{ benefit.title }} -{{ discountPreview(benefit, selected.place.baseCost) }}
              </p>
            </div>
            <div>
              <h3>참고 혜택</h3>
              <p v-if="selected.benefits.filter((benefit) => benefit.calculationType === 'REFERENCE').length === 0">없음</p>
              <p v-for="benefit in selected.benefits.filter((benefit) => benefit.calculationType === 'REFERENCE')" :key="benefit.id">
                {{ benefit.title }}
              </p>
            </div>
            <div>
              <h3>외부 신청 필요</h3>
              <p v-if="selected.benefits.filter((benefit) => benefit.calculationType === 'EXTERNAL_REQUIRED').length === 0">없음</p>
              <p v-for="benefit in selected.benefits.filter((benefit) => benefit.calculationType === 'EXTERNAL_REQUIRED')" :key="benefit.id">
                {{ benefit.title }}
              </p>
            </div>
          </section>
        </article>

        <section class="panel floating-window benefit-summary">
          <h2>혜택 구분</h2>
          <div>
            <h3>자동 적용 혜택</h3>
            <p v-for="benefit in autoBenefits" :key="`${benefit.benefitId}-${benefit.title}`">
              {{ benefit.title }} -{{ currency(benefit.appliedDiscountAmount) }}
            </p>
            <p v-if="autoBenefits.length === 0">추가된 자동 혜택이 없습니다.</p>
          </div>
          <div>
            <h3>참고 혜택</h3>
            <p v-for="benefit in referenceBenefits" :key="`${benefit.benefitId}-${benefit.title}`">{{ benefit.title }}</p>
            <p v-if="referenceBenefits.length === 0">추가된 참고 혜택이 없습니다.</p>
          </div>
          <div>
            <h3>외부 신청 필요</h3>
            <p v-for="benefit in externalBenefits" :key="`${benefit.benefitId}-${benefit.title}`">{{ benefit.title }}</p>
            <p v-if="externalBenefits.length === 0">추가된 외부 신청 혜택이 없습니다.</p>
          </div>
        </section>
      </section>

      <aside class="panel floating-window planner-panel">
        <div class="section-title">
          <h2>Day별 일정</h2>
          <label class="active-day-picker">
            <select v-model.number="selectedDay" aria-label="추가할 날짜 선택">
              <option v-for="day in dayNumbers" :key="day" :value="day">Day {{ day }}</option>
            </select>
          </label>
        </div>

        <div
          v-for="day in dayNumbers"
          :key="day"
          class="day-section"
          :class="{ active: selectedDay === day }"
          role="button"
          tabindex="0"
          @click="selectedDay = day"
          @keydown.enter.prevent="selectedDay = day"
          @keydown.space.prevent="selectedDay = day"
        >
          <div class="day-section-header">
            <h3>Day {{ day }}</h3>
          </div>
          <div v-if="planner.dayItems(day).length === 0" class="empty-state">장소나 직접 비용을 추가하세요.</div>
          <article v-for="item in planner.dayItems(day)" :key="item.localId" class="plan-row">
            <div class="plan-row-header">
              <div class="plan-row-main">
                <strong :title="item.title">{{ item.title }}</strong>
                <span>{{ item.itemType }}</span>
              </div>
              <button class="icon-button" type="button" title="삭제" aria-label="삭제" @click="planner.removeItem(item.localId)">
                ×
              </button>
            </div>
            <div class="plan-row-controls">
              <label class="compact-field">
                비용
                <input :value="item.baseCost" type="number" min="0" @input="updateCost(item, $event)" />
              </label>
              <div class="plan-row-costs">
                <span>할인</span>
                <strong>{{ currency(item.discountAmount) }}</strong>
              </div>
              <div class="plan-row-costs total">
                <span>최종</span>
                <strong>{{ currency(item.finalCost) }}</strong>
              </div>
            </div>
          </article>
        </div>

        <form class="manual-form" @submit.prevent="addManualItem">
          <div class="manual-form-heading">
            <h3>직접 비용 추가</h3>
          </div>
          <div class="manual-grid">
            <label>
              유형
              <select v-model="manualType">
                <option value="MANUAL_ACCOMMODATION">숙박</option>
                <option value="TRANSPORT">교통</option>
                <option value="FOOD">식비</option>
                <option value="ETC">기타</option>
              </select>
            </label>
            <label>
              항목명
              <input v-model="manualTitle" required />
            </label>
            <label>
              비용
              <input v-model.number="manualCost" type="number" min="0" required />
            </label>
          </div>
          <label>
            메모
            <input v-model="manualMemo" />
          </label>
          <button class="secondary-button" type="submit">직접 항목 추가</button>
        </form>

        <section class="receipt-box">
          <h2>여행 예산 요약</h2>
          <div class="receipt-line">
            <span>여행 인원</span>
            <strong>{{ condition.headcount }}명</strong>
          </div>
          <div class="receipt-line">
            <span>총 비용</span>
            <strong>{{ currency(receipt.totalCost) }}</strong>
          </div>
          <div class="receipt-line discount">
            <span>자동 적용 혜택</span>
            <strong>-{{ currency(receipt.autoDiscountTotal) }}</strong>
          </div>
          <div class="receipt-line total">
            <span>최종 예상 비용</span>
            <strong>{{ currency(receipt.finalEstimatedCost) }}</strong>
          </div>
          <div class="receipt-line">
            <span>1인당 예상 비용</span>
            <strong>{{ currency(receipt.estimatedCostPerPerson) }}</strong>
          </div>
          <div class="receipt-line">
            <span>1인당 예산 대비</span>
            <strong :class="{ over: receipt.budgetGapPerPerson < 0 }">
              {{ receipt.budgetGapPerPerson >= 0 ? `${currency(receipt.budgetGapPerPerson)} 여유` : `${currency(Math.abs(receipt.budgetGapPerPerson))} 초과` }}
            </strong>
          </div>
        </section>
        <p class="status">{{ saveMessage }}</p>
      </aside>
    </section>
  </main>
</template>
