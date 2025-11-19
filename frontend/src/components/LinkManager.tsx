import { useState, useEffect, FormEvent, ChangeEvent } from 'react'
import { api } from '../api'
import type { LinkResponse } from '../types'
import { useToast } from '../toast/ToastProvider'
import ShortLink, { buildShortUrl } from './ShortLink'

interface FormData {
  slug: string
  targetUrl: string
}

function LinkManager() {
  const [links, setLinks] = useState<LinkResponse[]>([])
  const [loading, setLoading] = useState<boolean>(true)
  const [error, setError] = useState<string | null>(null)
  const [formData, setFormData] = useState<FormData>({ slug: '', targetUrl: '' })
  const [formError, setFormError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState<boolean>(false)
  const { addToast } = useToast()

  useEffect(() => {
    loadLinks()
  }, [])

  const loadLinks = async (): Promise<void> => {
    try {
      setLoading(true)
      setError(null)
      const data = await api.getAllLinks()
      setLinks(data)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load links')
    } finally {
      setLoading(false)
    }
  }

  const handleSubmit = async (e: FormEvent<HTMLFormElement>): Promise<void> => {
    e.preventDefault()
    setFormError(null)
    setSubmitting(true)

    try {
      const newLink = await api.createLink(
        formData.slug || null,
        formData.targetUrl
      )
      setLinks([newLink, ...links])
      setFormData({ slug: '', targetUrl: '' })
      addToast('Link created successfully', 'success')
    } catch (err) {
      const msg = err instanceof Error ? err.message : 'Failed to create link'
      setFormError(msg)
      addToast(msg, 'error')
    } finally {
      setSubmitting(false)
    }
  }

  const handleDelete = async (id: number): Promise<void> => {
    if (!window.confirm('Are you sure you want to delete this link?')) {
      return
    }

    try {
      await api.deleteLink(id)
      setLinks(links.filter((link) => link.id !== id))
      addToast('Link deleted', 'success')
    } catch (err) {
      addToast('Failed to delete link', 'error')
    }
  }

  const copyToClipboard = (text: string): void => {
    navigator.clipboard.writeText(text)
    addToast('Copied to clipboard', 'success')
  }

  const getShortUrl = (slug: string): string => {
    return buildShortUrl(slug)
  }

  if (loading) {
    return <div className="loading">Loading links...</div>
  }

  return (
    <div>
      <div className="card">
        <h2>Create New Link</h2>
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="targetUrl">Target URL *</label>
            <input
              type="url"
              id="targetUrl"
              value={formData.targetUrl}
              onChange={(e: ChangeEvent<HTMLInputElement>) =>
                setFormData({ ...formData, targetUrl: e.target.value })
              }
              placeholder="https://example.com"
              required
            />
          </div>
          <div className="form-group">
            <label htmlFor="slug">Custom Slug (optional)</label>
            <input
              type="text"
              id="slug"
              value={formData.slug}
              onChange={(e: ChangeEvent<HTMLInputElement>) =>
                setFormData({ ...formData, slug: e.target.value })
              }
              placeholder="Leave empty to auto-generate"
              pattern="[a-zA-Z0-9_-]*"
            />
            <small>
              Only letters, numbers, underscores, and hyphens allowed
            </small>
          </div>
          {formError && <div className="error">{formError}</div>}
          <button
            type="submit"
            className="button"
            disabled={submitting}
          >
            {submitting ? 'Creating...' : 'Create Link'}
          </button>
        </form>
      </div>

      {error && <div className="error">{error}</div>}

      <div className="card">
        <h2>Your Links</h2>
        {links.length === 0 ? (
          <div className="empty-state">
            <p>No links yet. Create your first short link above!</p>
          </div>
        ) : (
          <ul className="links-list">
            {links.map((link) => (
              <li key={link.id} className="link-item">
                <div className="link-info">
                  <div className="link-slug">
                    <ShortLink slug={link.slug} />
                  </div>
                  <div className="link-url">{link.targetUrl}</div>
                  <div className="link-meta">
                    Created: {new Date(link.createdAt).toLocaleDateString()} •{' '}
                    Clicks: {link.clickCount}
                  </div>
                </div>
                <div className="link-actions">
                  <button
                    className="button button-secondary"
                    onClick={() => copyToClipboard(getShortUrl(link.slug))}
                    aria-label={`Copy short URL for ${link.slug}`}
                  >
                    Copy
                  </button>
                  <button
                    className="button button-danger"
                    onClick={() => handleDelete(link.id)}
                  >
                    Delete
                  </button>
                </div>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  )
}

export default LinkManager
