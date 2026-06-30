const BASE = '';

async function request(url, options = {}) {
  const res = await fetch(`${BASE}${url}`, {
    headers: { 'Content-Type': 'application/json', ...options.headers },
    ...options,
  });
  const data = await res.json();
  if (!res.ok) {
    throw new Error(data.detail || `HTTP ${res.status}`);
  }
  return data;
}

export const api = {
  createSummary: (body) =>
    request('/api/summary', { method: 'POST', body: JSON.stringify(body) }),

  getHistory: () => request('/api/history'),

  getSummary: (id) => request(`/api/summary/${id}`),

  health: () => request('/health'),
};
