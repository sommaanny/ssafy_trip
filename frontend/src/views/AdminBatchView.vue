<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  fetchBatchOverview,
  runBenefitNormalize,
  runBenefitPipeline,
  runGtdcRawCrawl,
  type BatchJobExecution,
  type BatchOverview,
} from '../api/adminBatch'

const router = useRouter()

const overview = ref<BatchOverview | null>(null)
const loading = ref(false)
const running = ref(false)
const message = ref('')
const selectedJob = ref<'pipeline' | 'raw' | 'normalize'>('pipeline')
const pages = ref(3)
const crawlLimit = ref(50)
const normalizeLimit = ref(50)

const latestExecution = computed(() => overview.value?.executions[0] ?? null)

function formatDate(value: string | null) {
  if (!value) return '-'
  return new Intl.DateTimeFormat('ko-KR', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(value))
}

function statusClass(status: string) {
  if (status === 'COMPLETED' || status === 'SUCCESS' || status === 'VALID') return 'status-pill ok'
  if (status === 'FAILED' || status === 'STOPPED') return 'status-pill danger'
  if (status === 'SKIPPED' || status === 'NEEDS_REVIEW') return 'status-pill warn'
  return 'status-pill'
}

function executionDuration(execution: BatchJobExecution) {
  if (!execution.startTime || !execution.endTime) return '-'
  const ms = new Date(execution.endTime).getTime() - new Date(execution.startTime).getTime()
  if (!Number.isFinite(ms) || ms < 0) return '-'
  const seconds = Math.round(ms / 1000)
  const minutes = Math.floor(seconds / 60)
  const rest = seconds % 60
  return minutes > 0 ? `${minutes}분 ${rest}초` : `${rest}초`
}

async function loadOverview() {
  loading.value = true
  try {
    overview.value = await fetchBatchOverview()
  } finally {
    loading.value = false
  }
}

async function triggerJob() {
  running.value = true
  message.value = ''
  try {
    if (selectedJob.value === 'raw') {
      await runGtdcRawCrawl({ pages: pages.value, limit: crawlLimit.value })
    } else if (selectedJob.value === 'normalize') {
      await runBenefitNormalize({ limit: normalizeLimit.value })
    } else {
      await runBenefitPipeline({
        pages: pages.value,
        crawlLimit: crawlLimit.value,
        normalizeLimit: normalizeLimit.value,
      })
    }
    message.value = '배치 실행이 완료되었습니다.'
    await loadOverview()
  } catch (error) {
    message.value = '배치 실행에 실패했습니다.'
  } finally {
    running.value = false
  }
}

onMounted(loadOverview)
</script>

<template>
  <main class="admin-page">
    <header class="topbar">
      <div>
        <p class="eyebrow">Batch Admin</p>
        <h1>크롤링 배치</h1>
        <p class="trip-meta">Spring Batch 실행 상태와 raw/LLM 처리 결과를 확인합니다.</p>
      </div>
      <nav>
        <button class="secondary-button" type="button" @click="loadOverview" :disabled="loading">새로고침</button>
        <button class="secondary-button" type="button" @click="router.push('/start')">처음으로</button>
      </nav>
    </header>

    <section class="admin-layout">
      <aside class="panel admin-run-panel">
        <div class="section-title">
          <div>
            <h2>수동 실행</h2>
            <p class="status">GTDC 상세 원문 수집과 Gemini 정제를 실행합니다.</p>
          </div>
        </div>

        <div class="form-grid admin-form-grid">
          <label>
            실행 작업
            <select v-model="selectedJob">
              <option value="pipeline">수집 + 정제</option>
              <option value="raw">원문 수집만</option>
              <option value="normalize">정제만</option>
            </select>
          </label>
          <label>
            목록 페이지
            <input v-model.number="pages" type="number" min="1" max="20" />
          </label>
          <label>
            수집 제한
            <input v-model.number="crawlLimit" type="number" min="1" max="200" />
          </label>
          <label>
            정제 제한
            <input v-model.number="normalizeLimit" type="number" min="1" max="100" />
          </label>
        </div>

        <button class="primary-button" type="button" @click="triggerJob" :disabled="running">
          {{ running ? '실행 중' : '배치 실행' }}
        </button>
        <p v-if="message" class="status">{{ message }}</p>

        <div v-if="latestExecution" class="admin-latest">
          <span>최근 실행</span>
          <strong>{{ latestExecution.jobName }}</strong>
          <small :class="statusClass(latestExecution.status)">{{ latestExecution.status }}</small>
        </div>
      </aside>

      <section class="admin-main">
        <div v-if="overview" class="admin-metrics">
          <div>
            <span>Raw</span>
            <strong>{{ overview.rawDocumentCount }}</strong>
          </div>
          <div>
            <span>LLM Runs</span>
            <strong>{{ overview.llmRunCount }}</strong>
          </div>
          <div>
            <span>Places</span>
            <strong>{{ overview.placeCount }}</strong>
          </div>
          <div>
            <span>Benefits</span>
            <strong>{{ overview.benefitCount }}</strong>
          </div>
        </div>

        <section class="panel admin-section">
          <div class="section-title">
            <h2>실행 이력</h2>
            <span class="status">{{ loading ? '불러오는 중' : `${overview?.executions.length ?? 0}건` }}</span>
          </div>

          <div class="admin-table-wrap">
            <table class="admin-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Job</th>
                  <th>Status</th>
                  <th>Duration</th>
                  <th>Started</th>
                  <th>Steps</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="execution in overview?.executions" :key="execution.jobExecutionId">
                  <td>#{{ execution.jobExecutionId }}</td>
                  <td>{{ execution.jobName }}</td>
                  <td><span :class="statusClass(execution.status)">{{ execution.status }}</span></td>
                  <td>{{ executionDuration(execution) }}</td>
                  <td>{{ formatDate(execution.startTime) }}</td>
                  <td>
                    <div class="admin-step-list">
                      <span v-for="step in execution.steps" :key="step.stepExecutionId">
                        {{ step.stepName }} · W {{ step.writeCount }} · F {{ step.filterCount }}
                      </span>
                    </div>
                  </td>
                </tr>
                <tr v-if="!overview?.executions.length">
                  <td colspan="6">실행 이력이 없습니다.</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <section v-if="overview" class="admin-grid">
          <div class="panel admin-section">
            <div class="section-title">
              <h2>Raw 상태</h2>
            </div>
            <div class="admin-status-list">
              <div v-for="item in overview.rawDocumentStatuses" :key="`${item.normalizedStatus}-${item.validationStatus}`">
                <span :class="statusClass(item.normalizedStatus)">{{ item.normalizedStatus }}</span>
                <strong>{{ item.count }}</strong>
                <small>{{ item.validationStatus }}</small>
              </div>
            </div>
          </div>

          <div class="panel admin-section">
            <div class="section-title">
              <h2>LLM 상태</h2>
            </div>
            <div class="admin-status-list">
              <div v-for="item in overview.llmRunStatuses" :key="item.status">
                <span :class="statusClass(item.status)">{{ item.status }}</span>
                <strong>{{ item.count }}</strong>
                <small>runs</small>
              </div>
            </div>
          </div>
        </section>

        <section class="panel admin-section">
          <div class="section-title">
            <h2>최근 Raw 문서</h2>
          </div>

          <div class="admin-table-wrap">
            <table class="admin-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Title</th>
                  <th>Status</th>
                  <th>Matched</th>
                  <th>Error</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="document in overview?.recentRawDocuments" :key="document.id">
                  <td>#{{ document.id }}</td>
                  <td>{{ document.title }}</td>
                  <td>
                    <span :class="statusClass(document.normalizedStatus)">{{ document.normalizedStatus }}</span>
                  </td>
                  <td>
                    <span v-if="document.normalizedBenefitId">B{{ document.normalizedBenefitId }}</span>
                    <span v-if="document.matchedPlaceId"> · P{{ document.matchedPlaceId }}</span>
                    <span v-if="!document.normalizedBenefitId && !document.matchedPlaceId">-</span>
                  </td>
                  <td>{{ document.errorMessage ?? '-' }}</td>
                </tr>
                <tr v-if="!overview?.recentRawDocuments.length">
                  <td colspan="5">raw 문서가 없습니다.</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </section>
    </section>
  </main>
</template>
