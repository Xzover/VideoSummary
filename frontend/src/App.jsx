import { useState, useEffect, useCallback } from 'react'
import Header from './components/Header'
import SummaryForm from './components/SummaryForm'
import ResultCard from './components/ResultCard'
import HistorySidebar from './components/HistorySidebar'
import { api } from './lib/api'

export default function App() {
  const [result, setResult] = useState(null)
  const [history, setHistory] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  const loadHistory = useCallback(async () => {
    try {
      const data = await api.getHistory()
      setHistory(data)
    } catch { /* ignore */ }
  }, [])

  useEffect(() => { loadHistory() }, [loadHistory])

  const handleSubmit = async ({ url, detailLevel }) => {
    setLoading(true)
    setError(null)
    try {
      const data = await api.createSummary({ url, detailLevel })
      setResult(data)
      loadHistory()
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  const handleSelectHistory = async (id) => {
    setLoading(true)
    setError(null)
    try {
      const data = await api.getSummary(id)
      setResult(data)
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex h-screen">
      <HistorySidebar
        history={history}
        onSelect={handleSelectHistory}
        onRefresh={loadHistory}
      />
      <main className="flex-1 overflow-y-auto px-6 py-8">
        <Header />
        <SummaryForm onSubmit={handleSubmit} loading={loading} />
        {error && (
          <div className="max-w-3xl mx-auto mt-4 p-4 bg-red-500/10 border border-red-500/30 rounded-xl text-red-400 text-sm">
            {error}
          </div>
        )}
        {loading && (
          <div className="max-w-3xl mx-auto mt-8 text-center text-slate-500">
            <div className="animate-spin inline-block w-6 h-6 border-2 border-slate-500 border-t-indigo-400 rounded-full mb-2" />
            <p className="text-sm">正在处理视频，请稍候…</p>
          </div>
        )}
        {result && !loading && <ResultCard result={result} />}
        {!result && !loading && !error && (
          <div className="max-w-3xl mx-auto mt-20 text-center text-slate-600">
            <p className="text-5xl mb-4">🎬</p>
            <p className="text-lg">粘贴视频链接开始使用！</p>
            <p className="text-sm mt-2">
              支持 YouTube、Bilibili 以及 yt-dlp 覆盖的所有平台
            </p>
          </div>
        )}
      </main>
    </div>
  )
}
