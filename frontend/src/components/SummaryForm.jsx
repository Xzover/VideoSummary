import { useState } from 'react'

export default function SummaryForm({ onSubmit, loading }) {
  const [url, setUrl] = useState('')
  const [detail, setDetail] = useState('standard')

  const handleSubmit = (e) => {
    e.preventDefault()
    if (!url.trim()) return
    onSubmit({ url: url.trim(), detailLevel: detail })
  }

  return (
    <form onSubmit={handleSubmit} className="max-w-3xl mx-auto">
      <div className="flex gap-3">
        <input
          type="url"
          value={url}
          onChange={(e) => setUrl(e.target.value)}
          placeholder="https://www.youtube.com/watch?v=… 或 https://www.bilibili.com/video/…"
          className="flex-1 px-4 py-3 bg-slate-900 border border-slate-700 rounded-xl text-slate-200
                     placeholder:text-slate-600 focus:outline-none focus:border-indigo-500 transition-colors"
          required
        />
        <select
          value={detail}
          onChange={(e) => setDetail(e.target.value)}
          className="px-3 py-3 bg-slate-900 border border-slate-700 rounded-xl text-slate-300 text-sm
                     focus:outline-none focus:border-indigo-500 cursor-pointer"
        >
          <option value="standard">标准摘要</option>
          <option value="brief">简洁摘要</option>
          <option value="detailed">详细摘要</option>
        </select>
        <button
          type="submit"
          disabled={loading}
          className="px-6 py-3 bg-indigo-500 hover:bg-indigo-400 disabled:bg-indigo-600 disabled:cursor-wait
                     text-white font-semibold rounded-xl transition-colors cursor-pointer"
        >
          {loading ? '处理中…' : '⚡ 生成摘要'}
        </button>
      </div>
    </form>
  )
}
