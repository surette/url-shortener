import type { LinkResponse, CreateLinkRequest, DailyClickStats, ErrorResponse } from './types'

const API_BASE = '/api/v1'

export const api = {
  async createLink(slug: string | null | undefined, targetUrl: string): Promise<LinkResponse> {
    const response = await fetch(`${API_BASE}/links`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ slug, targetUrl } satisfies CreateLinkRequest),
    })

    if (!response.ok) {
      const error: ErrorResponse = await response.json()
      throw new Error(error.error || 'Failed to create link')
    }

    return response.json()
  },

  async getAllLinks(): Promise<LinkResponse[]> {
    const response = await fetch(`${API_BASE}/links`)
    if (!response.ok) {
      throw new Error('Failed to fetch links')
    }
    return response.json()
  },

  async deleteLink(id: number): Promise<void> {
    const response = await fetch(`${API_BASE}/links/${id}`, {
      method: 'DELETE',
    })
    if (!response.ok) {
      throw new Error('Failed to delete link')
    }
  },

  async getTotalClicks(linkId: number | null = null): Promise<number> {
    const url = linkId
      ? `${API_BASE}/analytics/clicks/total?linkId=${linkId}`
      : `${API_BASE}/analytics/clicks/total`
    const response = await fetch(url)
    if (!response.ok) {
      throw new Error('Failed to fetch total clicks')
    }
    const data = await response.json()
    return data.totalClicks as number
  },

  async getDailyClicks(linkId: number | null = null): Promise<DailyClickStats[]> {
    const url = linkId
      ? `${API_BASE}/analytics/clicks/daily?linkId=${linkId}`
      : `${API_BASE}/analytics/clicks/daily`
    const response = await fetch(url)
    if (!response.ok) {
      throw new Error('Failed to fetch daily clicks')
    }
    return response.json()
  },
}

