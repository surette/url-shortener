import { useState, useEffect, ChangeEvent } from 'react'
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer, BarChart, Bar } from 'recharts'
import { api } from '../api'
import type { LinkResponse, ChartDataPoint } from '../types'

function Analytics() {
  const [totalClicks, setTotalClicks] = useState<number>(0)
  const [dailyClicks, setDailyClicks] = useState<ChartDataPoint[]>([])
  const [loading, setLoading] = useState<boolean>(true)
  const [error, setError] = useState<string | null>(null)
  const [selectedLinkId, setSelectedLinkId] = useState<number | null>(null)
  const [links, setLinks] = useState<LinkResponse[]>([])

  useEffect(() => {
    loadData()
    loadLinks()
  }, [selectedLinkId])

  const loadLinks = async (): Promise<void> => {
    try {
      const data = await api.getAllLinks()
      setLinks(data)
    } catch (err) {
      console.error('Failed to load links:', err)
    }
  }

  const loadData = async (): Promise<void> => {
    try {
      setLoading(true)
      setError(null)
      const [total, daily] = await Promise.all([
        api.getTotalClicks(selectedLinkId),
        api.getDailyClicks(selectedLinkId),
      ])
      setTotalClicks(total)
      // Sort by date ascending for better chart display
      setDailyClicks(
        daily
          .map((item) => {
            const [year, month, day] = item.date.split('-').map(Number)
            const localDate = new Date(year, month - 1, day)
            return {
              date: localDate.toLocaleDateString('en-US', {
                month: 'short',
                day: 'numeric',
              }),
              clicks: item.count,
              fullDate: item.date,
            }
          })
          .sort((a, b) => new Date(a.fullDate).getTime() - new Date(b.fullDate).getTime())
      )
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load analytics')
    } finally {
      setLoading(false)
    }
  }

  const selectedLink = links.find((l) => l.id === selectedLinkId)

  if (loading) {
    return <div className="loading">Loading analytics...</div>
  }

  return (
    <div>
      <div className="card">
        <h2>Analytics Dashboard</h2>
        <div className="form-group">
          <label htmlFor="linkFilter">Filter by Link (optional)</label>
          <select
            id="linkFilter"
            value={selectedLinkId || ''}
            onChange={(e: ChangeEvent<HTMLSelectElement>) =>
              setSelectedLinkId(e.target.value ? Number(e.target.value) : null)
            }
            className="form-select"
          >
            <option value="">All Links</option>
            {links.map((link) => (
              <option key={link.id} value={link.id}>
                {link.slug} - {link.targetUrl}
              </option>
            ))}
          </select>
        </div>
      </div>

      {error && <div className="error">{error}</div>}

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-value">{totalClicks}</div>
          <div className="stat-label">
            Total Clicks
            {selectedLink && ` (${selectedLink.slug})`}
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-value">{dailyClicks.length}</div>
          <div className="stat-label">Days with Clicks</div>
        </div>
        {dailyClicks.length > 0 && (
          <div className="stat-card">
            <div className="stat-value">
              {Math.round(
                totalClicks / dailyClicks.length
              )}
            </div>
            <div className="stat-label">Avg Clicks per Day</div>
          </div>
        )}
      </div>

      {dailyClicks.length === 0 ? (
        <div className="card">
          <div className="empty-state">
            <p>No click data available yet.</p>
            <p>Create some links and start tracking clicks!</p>
          </div>
        </div>
      ) : (
        <div className="chart-container">
          <h3 className="chart-title">Daily Click Trends</h3>
          <p style={{ fontSize: '0.875rem', color: '#666', marginBottom: '1rem' }}>
            ℹ️ Dates are grouped by UTC day
          </p>
          <ResponsiveContainer width="100%" height={400}>
            <LineChart data={dailyClicks}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="date" />
              <YAxis />
              <Tooltip />
              <Legend />
              <Line
                type="monotone"
                dataKey="clicks"
                stroke="#3498db"
                strokeWidth={2}
                name="Clicks"
              />
            </LineChart>
          </ResponsiveContainer>
        </div>
      )}
    </div>
  )
}

export default Analytics
