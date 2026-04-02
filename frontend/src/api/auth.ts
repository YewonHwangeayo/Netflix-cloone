import { api, setStoredToken } from './client'

export type LoginBody = { email: string; password: string }
export type RegisterBody = { email: string; password: string; fullName: string }
export type EmailBody = { email: string }

export type LoginResult = {
  token: string
  fullName: string
  email: string
  role: string
}

export type UserResult = {
  id: number
  email: string
  fullName: string
  role: string
  active: string
  createdAt: string
  updatedAt: string
}

export type EmailValidationResult = {
  valid: boolean
  exists: boolean
}

export async function login(body: LoginBody): Promise<LoginResult> {
  const { data } = await api.post<LoginResult>('/auth/login', body)
  setStoredToken(data.token)
  return data
}

export async function register(body: RegisterBody): Promise<UserResult> {
  const { data } = await api.post<UserResult>('/auth/register', body)
  return data
}

export async function validateEmail(body: EmailBody): Promise<EmailValidationResult> {
  const { data } = await api.post<EmailValidationResult>('/auth/validate-email', body)
  return data
}

export async function getMe(): Promise<UserResult> {
  const { data } = await api.get<UserResult>('/auth/me')
  return data
}

export function logout() {
  setStoredToken(null)
}
