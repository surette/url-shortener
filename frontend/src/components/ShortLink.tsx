import React from 'react'

interface ShortLinkProps {
  slug: string
}

function buildShortUrl(slug: string): string {
  return `${window.location.origin}/r/${slug}`
}

const ShortLink: React.FC<ShortLinkProps> = ({ slug }) => {
  const href = buildShortUrl(slug)
  return (
    <a href={href} target="_blank" rel="noopener noreferrer" className="short-link">
      {href}
    </a>
  )
}

export default ShortLink
export { buildShortUrl }

