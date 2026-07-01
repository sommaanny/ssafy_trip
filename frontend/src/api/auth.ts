import { apiClient } from './client'

export interface AuthUser {
  id: number
  email: string
  nickname: string
  role: 'USER' | 'ADMIN'
}

export interface AuthResponse {
  accessToken: string
  user: AuthUser
}

export async function login(email: string, password: string) {
  const response = await apiClient.post<{ data: AuthResponse }>('/auth/login', { email, password })
  return response.data.data
}

export async function signup(email: string, password: string, nickname: string) {
  const response = await apiClient.post<{ data: AuthResponse }>('/auth/signup', { email, password, nickname })
  return response.data.data
}

export async function me() {
  const response = await apiClient.get<{ data: AuthUser }>('/auth/me')
  return response.data.data
}
