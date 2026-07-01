import { apiClient } from './client'

export interface TripCostSummary {
  totalCost: number
  autoDiscountTotal: number
  finalEstimatedCost: number
  estimatedCostPerPerson: number
  budgetGapPerPerson: number
}

export interface TripPlanPayload {
  title: string
  region: string
  startDate: string
  endDate: string
  headcount: number
  budgetPerPerson: number
  budgetMin: number
  budgetMax: number
  selectedBenefitType: string
  selectedTheme: string
  days: TripDayPayload[]
  costSummary: TripCostSummary
}

export interface TripDayPayload {
  dayNumber: number
  tripDate: string
  items: PlanItemPayload[]
}

export interface PlanItemPayload {
  placeId: number | null
  itemType: string
  title: string
  address: string
  visitTime: string | null
  baseCost: number
  discountAmount: number
  finalCost: number
  memo: string
  sortOrder: number
  benefits: PlanItemBenefitPayload[]
}

export interface PlanItemBenefitPayload {
  benefitId: number
  calculationType: string
  appliedDiscountAmount: number
  note: string
}

export interface TripPlanListItem {
  id: number
  title: string
  region: string
  startDate: string
  endDate: string
  headcount: number
  finalEstimatedCost: number
  estimatedCostPerPerson: number
  updatedAt: string
}

export interface TripPlanDetail {
  id: number
  title: string
  region: string
  startDate: string
  endDate: string
  headcount: number
  budgetPerPerson: number
  budgetMin: number
  budgetMax: number
  selectedBenefitType: string
  selectedTheme: string
  costSummary: TripCostSummary
  days: TripDayDetail[]
  createdAt: string
  updatedAt: string
}

export interface TripDayDetail {
  dayNumber: number
  tripDate: string
  items: PlanItemDetail[]
}

export interface PlanItemDetail {
  id: number
  placeId: number | null
  itemType: string
  title: string
  address: string
  visitTime: string | null
  baseCost: number
  discountAmount: number
  finalCost: number
  memo: string
  sortOrder: number
  benefits: PlanItemBenefitDetail[]
}

export interface PlanItemBenefitDetail {
  benefitId: number
  title: string
  calculationType: string
  appliedDiscountAmount: number
  note: string
}

export async function createTripPlan(payload: TripPlanPayload) {
  const response = await apiClient.post<{ data: { tripPlanId: number } }>('/trip-plans', payload)
  return response.data.data
}

export async function fetchTripPlans() {
  const response = await apiClient.get<{ data: TripPlanListItem[] }>('/trip-plans')
  return response.data.data
}

export async function fetchTripPlan(tripPlanId: number) {
  const response = await apiClient.get<{ data: TripPlanDetail }>(`/trip-plans/${tripPlanId}`)
  return response.data.data
}

export async function deleteTripPlan(tripPlanId: number) {
  await apiClient.delete(`/trip-plans/${tripPlanId}`)
}
