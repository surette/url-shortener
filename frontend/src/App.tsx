import { useState } from 'react'
import LinkManager from './components/LinkManager'
import Analytics from './components/Analytics'
import './App.css'

type Tab = 'links' | 'analytics'

function App() {
  const [activeTab, setActiveTab] = useState<Tab>('links')

  return (
    <div className="container">
      <div className="header">
        <h1>🔗 URL Shortener</h1>
        <p>Create short links and track click analytics</p>
      </div>

      <div className="tabs">
        <button
          className={`tab ${activeTab === 'links' ? 'active' : ''}`}
          onClick={() => setActiveTab('links')}
        >
          Links
        </button>
        <button
          className={`tab ${activeTab === 'analytics' ? 'active' : ''}`}
          onClick={() => setActiveTab('analytics')}
        >
          Analytics
        </button>
      </div>

      {activeTab === 'links' && <LinkManager />}
      {activeTab === 'analytics' && <Analytics />}
    </div>
  )
}

export default App

