import ReactMarkdown from 'react-markdown'
import Timeline from './Timeline'

function formatDuration(seconds) {
  if (seconds == null) return null
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  if (h > 0) return `${h}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
  return `${m}:${String(s).padStart(2, '0')}`
}

export default function ResultCard({ result }) {
  const dur = formatDuration(result.durationSeconds)

  return (
    <div className="max-w-3xl mx-auto mt-8 space-y-6">
      {/* 标题 */}
      <h2 className="text-2xl font-bold text-slate-100">{result.videoTitle}</h2>

      {/* 元信息 */}
      <div className="flex gap-6 text-sm text-slate-400">
        {dur && <span>⏱ 时长：{dur}</span>}
        <span>📌 {result.keyPoints?.length || 0} 个要点</span>
        <span>🌐 语言：{result.language?.toUpperCase() || '自动'}</span>
      </div>

      {/* 标签 */}
      {result.tags?.length > 0 && (
        <div className="flex flex-wrap gap-2">
          {result.tags.map((tag, i) => (
            <span key={i} className="px-3 py-1 bg-indigo-500/15 text-indigo-300 text-xs rounded-full border border-indigo-500/20">
              {tag}
            </span>
          ))}
        </div>
      )}

      {/* 摘要正文 */}
      <section>
        <h3 className="text-lg font-semibold text-slate-200 mb-3">📝 摘要</h3>
        <div className="p-5 bg-slate-900 border border-slate-800 rounded-xl prose prose-invert prose-sm max-w-none
                        prose-p:text-slate-300 prose-strong:text-slate-200 prose-li:text-slate-300">
          <ReactMarkdown>{result.summary}</ReactMarkdown>
        </div>
      </section>

      {/* 关键要点 */}
      {result.keyPoints?.length > 0 && (
        <section>
          <h3 className="text-lg font-semibold text-slate-200 mb-3">🔑 关键要点</h3>
          <ul className="space-y-2">
            {result.keyPoints.map((point, i) => (
              <li key={i} className="flex gap-2 text-slate-300 text-sm">
                <span className="text-indigo-400 mt-1">•</span>
                {point}
              </li>
            ))}
          </ul>
        </section>
      )}

      {/* 时间轴 */}
      <Timeline items={result.timeline} />

      {/* 下载 */}
      <div className="pt-4 border-t border-slate-800">
        <button
          onClick={() => downloadMarkdown(result)}
          className="px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 text-sm rounded-lg
                     border border-slate-700 transition-colors cursor-pointer"
        >
          📥 下载 Markdown
        </button>
      </div>
    </div>
  )
}

function downloadMarkdown(result) {
  let md = `# ${result.videoTitle}\n\n`
  md += `**来源：** ${result.videoUrl}\n\n`
  if (result.tags?.length) md += `**标签：** ${result.tags.map(t => `\`${t}\``).join(', ')}\n\n`
  md += `---\n\n## 摘要\n\n${result.summary}\n\n`
  if (result.keyPoints?.length) {
    md += `## 关键要点\n\n${result.keyPoints.map(p => `- ${p}`).join('\n')}\n\n`
  }
  if (result.timeline?.length) {
    md += `## 时间轴\n\n${result.timeline.map(t => `- **${t.timestamp}** — ${t.title}：${t.description}`).join('\n')}\n`
  }
  const blob = new Blob([md], { type: 'text/markdown' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `摘要-${result.id}.md`; a.click()
  URL.revokeObjectURL(url)
}
