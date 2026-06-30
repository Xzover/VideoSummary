export default function HistorySidebar({ history, onSelect, onRefresh }) {
  return (
    <aside className="w-72 shrink-0 bg-slate-900 border-r border-slate-800 flex flex-col h-screen">
      <div className="p-4 border-b border-slate-800 flex items-center justify-between">
        <h2 className="text-sm font-semibold text-slate-300">📋 历史记录</h2>
        <button
          onClick={onRefresh}
          className="text-xs px-2 py-1 bg-slate-800 hover:bg-slate-700 text-slate-400 rounded-lg transition-colors cursor-pointer"
        >
          ↻ 刷新
        </button>
      </div>
      <div className="flex-1 overflow-y-auto">
        {history.length === 0 ? (
          <p className="text-slate-600 text-xs text-center py-8">暂无历史记录</p>
        ) : (
          history.slice(0, 30).map((item) => (
            <button
              key={item.id}
              onClick={() => onSelect(item.id)}
              className="w-full text-left p-3 border-b border-slate-800/50 hover:bg-slate-800/50 transition-colors cursor-pointer"
            >
              <p className="text-sm text-slate-300 truncate">🎬 {item.videoTitle || '未命名'}</p>
              <p className="text-xs text-slate-600 mt-1">
                {item.createdAt ? new Date(item.createdAt).toLocaleDateString('zh-CN') : ''}
              </p>
            </button>
          ))
        )}
      </div>
      <div className="p-3 border-t border-slate-800">
        <p className="text-xs text-slate-600 text-center">
          Spring Boot + Spring AI + React
        </p>
      </div>
    </aside>
  )
}
