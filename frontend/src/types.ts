export interface LinkResponse {
  id: number
  slug: string
  targetUrl: string
  createdAt: string // ISO-8601 string from OffsetDateTime
  clickCount: number
}

export interface CreateLinkRequest {
  slug?: string | null
  targetUrl: string
}

export interface DailyClickStats {
  date: string // ISO-8601 string from OffsetDateTime
  count: number
}

export interface ChartDataPoint {
  date: string
  clicks: number
  fullDate: string
}

export interface ErrorResponse {
  error: string
}

