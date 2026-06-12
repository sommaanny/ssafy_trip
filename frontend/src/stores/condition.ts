import { defineStore } from 'pinia'

export const useConditionStore = defineStore('condition', {
  state: () => ({
    region: '강릉',
    startDate: '2026-06-10',
    endDate: '2026-06-11',
    benefitType: '',
    theme: '',
    headcount: 4,
    budgetPerPerson: 100000,
    budgetMax: 150000,
  }),
})
