export default function Timeline({ items }) {
  if (!items?.length) return null

  return (
    <section>
      <h3 className="text-lg font-semibold text-slate-200 mb-3">⏱️ 时间轴</h3>
      <div className="space-y-2">
        {items.map((item, i) => (
          <div key={i} className="flex gap-3 py-2 border-l-2 border-indigo-500/50 pl-4 hover:border-indigo-400 transition-colors">
            <span className="text-indigo-400 font-mono text-sm shrink-0 w-14">{item.timestamp}</span>
            <div>
              <p className="text-slate-200 text-sm font-medium">{item.title}</p>
              <p className="text-slate-500 text-xs mt-0.5">{item.description}</p>
            </div>
          </div>
        ))}
      </div>
    </section>
  )
}
