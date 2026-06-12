import { apiClient } from './client'

export interface Benefit {
  id: number
  title: string
  benefitType: string
  region: string
  targetCategory: string
  discountType: string
  discountValue: number
  startDate: string
  endDate: string
  conditionText: string
  applyMethod: string
  officialUrl: string
  calculationType: 'AUTO' | 'REFERENCE' | 'EXTERNAL_REQUIRED'
  sourceName: string
  sourceUrl: string
}

export interface Place {
  id: number
  name: string
  category: string
  region: string
  address: string
  latitude: number
  longitude: number
  description: string
  theme: string
  baseCost: number
  sourceUrl: string
}

export interface PlaceDetail {
  place: Place
  benefits: Benefit[]
}

export async function fetchPlaces(params: Record<string, string | number | undefined>) {
  const response = await apiClient.get<{ data: Place[] }>('/places', { params })
  return response.data.data
}

export async function fetchPlace(placeId: number) {
  const response = await apiClient.get<{ data: PlaceDetail }>(`/places/${placeId}`)
  return response.data.data
}
