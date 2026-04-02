import { api } from './client'

export type VideoResult = {
  id: number
  title: string
  description: string
  year?: number | null
  rating?: string | null
  duration?: number | null
  src?: string | null
  poster?: string | null
  published: boolean
  categories: string[]
  createdAt?: string | null
  updatedAt?: string | null
  isInWatchList?: boolean | null
}

export type PageResponse<T> = {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}

export async function getCategories(): Promise<string[]> {
  const { data } = await api.get<string[]>('/categories')
  return data
}

export async function getPublishedVideos(options: {
  page?: number
  size?: number
  category?: string
}): Promise<PageResponse<VideoResult>> {
  const page = options.page ?? 0
  const size = options.size ?? 12
  const category = options.category

  const params: Record<string, string | number | boolean | undefined> = {
    page,
    size,
    published: true,
    category,
  }

  const { data } = await api.get<PageResponse<VideoResult>>('/videos', { params })
  return data
}

export async function getMyWatchList(options?: { page?: number; size?: number }): Promise<PageResponse<VideoResult>> {
  const page = options?.page ?? 0
  const size = options?.size ?? 12
  const { data } = await api.get<PageResponse<VideoResult>>('/watchlist', { params: { page, size } })
  return data
}

export async function addToWatchList(videoId: number): Promise<void> {
  await api.post(`/watchlist/${videoId}`)
}

export async function removeFromWatchList(videoId: number): Promise<void> {
  await api.delete(`/watchlist/${videoId}`)
}

export async function searchVideos(keyword: string, options?: { page?: number; size?: number }): Promise<PageResponse<VideoResult>> {
  const page = options?.page ?? 0
  const size = options?.size ?? 12
  const { data } = await api.get<PageResponse<VideoResult>>('/videos/search', {
    params: { keyword, page, size },
  })
  return data
}

