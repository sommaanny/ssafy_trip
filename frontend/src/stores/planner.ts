import { defineStore } from 'pinia'
import type { Benefit, Place } from '../api/places'
import type { PlanItemBenefitPayload, PlanItemPayload, TripCostSummary, TripDayPayload } from '../api/trips'

export interface PlannerBenefit {
  benefitId: number
  title: string
  calculationType: 'AUTO' | 'REFERENCE' | 'EXTERNAL_REQUIRED'
  discountType: string
  discountValue: number
  appliedDiscountAmount: number
  note: string
}

export interface PlannerItem {
  localId: string
  dayNumber: number
  placeId: number | null
  itemType: string
  title: string
  address: string
  baseCost: number
  discountAmount: number
  finalCost: number
  memo: string
  benefits: PlannerBenefit[]
}

function makeLocalId() {
  return `${Date.now()}-${Math.random().toString(36).slice(2)}`
}

function calculateDiscountAmount(benefit: Pick<Benefit, 'calculationType' | 'discountType' | 'discountValue'>, baseCost: number) {
  if (benefit.calculationType !== 'AUTO') return 0
  if (benefit.discountType === 'RATE') {
    return Math.floor((baseCost * benefit.discountValue) / 100)
  }
  if (benefit.discountType === 'FREE') {
    return baseCost
  }
  return benefit.discountValue
}

function toPlannerBenefit(benefit: Benefit, baseCost: number): PlannerBenefit {
  const appliedDiscountAmount = calculateDiscountAmount(benefit, baseCost)
  return {
    benefitId: benefit.id,
    title: benefit.title,
    calculationType: benefit.calculationType,
    discountType: benefit.discountType,
    discountValue: benefit.discountValue,
    appliedDiscountAmount,
    note: benefit.conditionText || benefit.applyMethod || benefit.title,
  }
}

function recalculateItemDiscount(item: PlannerItem) {
  item.benefits = item.benefits.map((benefit) => ({
    ...benefit,
    appliedDiscountAmount: calculateDiscountAmount(benefit, item.baseCost),
  }))
  item.discountAmount = Math.min(
    item.benefits.reduce((sum, benefit) => sum + benefit.appliedDiscountAmount, 0),
    item.baseCost,
  )
  item.finalCost = Math.max(item.baseCost - item.discountAmount, 0)
}

export const usePlannerStore = defineStore('planner', {
  state: () => ({
    items: [] as PlannerItem[],
  }),
  getters: {
    dayItems: (state) => (dayNumber: number) =>
      state.items.filter((item) => item.dayNumber === dayNumber),
    totalCost: (state) => state.items.reduce((sum, item) => sum + item.baseCost, 0),
    autoDiscountTotal: (state) => state.items.reduce((sum, item) => sum + item.discountAmount, 0),
    finalEstimatedCost(): number {
      return Math.max(this.totalCost - this.autoDiscountTotal, 0)
    },
    allBenefits: (state) => state.items.flatMap((item) => item.benefits),
    benefitsByType(): (type: PlannerBenefit['calculationType']) => PlannerBenefit[] {
      return (type) => this.allBenefits.filter((benefit) => benefit.calculationType === type)
    },
  },
  actions: {
    addPlace(dayNumber: number, place: Place, benefits: Benefit[]) {
      const plannerBenefits = benefits.map((benefit) => toPlannerBenefit(benefit, place.baseCost))
      const discountAmount = Math.min(
        plannerBenefits.reduce((sum, benefit) => sum + benefit.appliedDiscountAmount, 0),
        place.baseCost,
      )
      const item: PlannerItem = {
        localId: makeLocalId(),
        dayNumber,
        placeId: place.id,
        itemType: place.category === 'ACCOMMODATION' ? 'BENEFIT_ACCOMMODATION' : place.category,
        title: place.name,
        address: place.address,
        baseCost: place.baseCost,
        discountAmount,
        finalCost: Math.max(place.baseCost - discountAmount, 0),
        memo: '',
        benefits: plannerBenefits,
      }
      this.items.push(item)
    },
    addManual(dayNumber: number, itemType: string, title: string, baseCost: number, memo: string) {
      this.items.push({
        localId: makeLocalId(),
        dayNumber,
        placeId: null,
        itemType,
        title,
        address: '',
        baseCost,
        discountAmount: 0,
        finalCost: baseCost,
        memo,
        benefits: [],
      })
    },
    removeItem(localId: string) {
      this.items = this.items.filter((item) => item.localId !== localId)
    },
    updateItemCost(localId: string, baseCost: number) {
      const item = this.items.find((candidate) => candidate.localId === localId)
      if (!item) return
      item.baseCost = baseCost
      recalculateItemDiscount(item)
    },
    clear() {
      this.items = []
    },
    costSummary(headcount: number, budgetPerPerson: number): TripCostSummary {
      const finalEstimatedCost = this.finalEstimatedCost
      const estimatedCostPerPerson = headcount > 0 ? Math.ceil(finalEstimatedCost / headcount) : 0
      return {
        totalCost: this.totalCost,
        autoDiscountTotal: this.autoDiscountTotal,
        finalEstimatedCost,
        estimatedCostPerPerson,
        budgetGapPerPerson: budgetPerPerson - estimatedCostPerPerson,
      }
    },
    toTripDays(startDate: string, endDate: string): TripDayPayload[] {
      const start = new Date(`${startDate}T00:00:00`)
      const end = new Date(`${endDate}T00:00:00`)
      const dayCount = Math.max(Math.round((end.getTime() - start.getTime()) / 86400000) + 1, 1)

      return Array.from({ length: dayCount }, (_, index) => {
        const date = new Date(start)
        date.setDate(start.getDate() + index)
        const dayNumber = index + 1
        const items = this.dayItems(dayNumber).map((item, sortOrder) => toPayloadItem(item, sortOrder))
        return {
          dayNumber,
          tripDate: date.toISOString().slice(0, 10),
          items,
        }
      })
    },
  },
})

function toPayloadItem(item: PlannerItem, sortOrder: number): PlanItemPayload {
  return {
    placeId: item.placeId,
    itemType: item.itemType,
    title: item.title,
    address: item.address,
    visitTime: null,
    baseCost: item.baseCost,
    discountAmount: item.discountAmount,
    finalCost: item.finalCost,
    memo: item.memo,
    sortOrder,
    benefits: item.benefits.map(toPayloadBenefit),
  }
}

function toPayloadBenefit(benefit: PlannerBenefit): PlanItemBenefitPayload {
  return {
    benefitId: benefit.benefitId,
    calculationType: benefit.calculationType,
    appliedDiscountAmount: benefit.appliedDiscountAmount,
    note: benefit.note,
  }
}
