import { apiClient } from './client'

export interface BatchStepExecution {
  stepExecutionId: number
  stepName: string
  status: string
  readCount: number
  writeCount: number
  filterCount: number
  writeSkipCount: number
  processSkipCount: number
  startTime: string | null
  endTime: string | null
  exitCode: string
}

export interface BatchJobExecution {
  jobExecutionId: number
  jobName: string
  status: string
  exitCode: string
  createTime: string
  startTime: string | null
  endTime: string | null
  lastUpdated: string | null
  steps: BatchStepExecution[]
}

export interface RawDocumentStatusSummary {
  normalizedStatus: string
  validationStatus: string
  count: number
}

export interface LlmRunStatusSummary {
  status: string
  count: number
}

export interface RecentRawDocument {
  id: number
  title: string
  normalizedStatus: string
  validationStatus: string
  normalizedBenefitId: number | null
  matchedPlaceId: number | null
  errorMessage: string | null
  collectedAt: string
}

export interface BatchOverview {
  executions: BatchJobExecution[]
  rawDocumentStatuses: RawDocumentStatusSummary[]
  llmRunStatuses: LlmRunStatusSummary[]
  recentRawDocuments: RecentRawDocument[]
  rawDocumentCount: number
  llmRunCount: number
  placeCount: number
  benefitCount: number
}

export async function fetchBatchOverview(limit = 20) {
  const response = await apiClient.get<{ data: BatchOverview }>('/admin/batch/overview', {
    params: { limit },
  })
  return response.data.data
}

export async function runGtdcRawCrawl(params: { pages: number; limit: number }) {
  const response = await apiClient.post('/crawls/gtdc-events', null, { params })
  return response.data.data
}

export async function runBenefitNormalize(params: { limit: number }) {
  const response = await apiClient.post('/crawls/normalize-benefits', null, { params })
  return response.data.data
}

export async function runBenefitPipeline(params: { pages: number; crawlLimit: number; normalizeLimit: number }) {
  const response = await apiClient.post('/crawls/benefit-pipeline', null, { params })
  return response.data.data
}
