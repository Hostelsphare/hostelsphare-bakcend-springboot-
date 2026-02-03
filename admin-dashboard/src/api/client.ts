const API_BASE = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/$/, '') + '/api';

function getToken(): string | null {
  return localStorage.getItem('hostelsphere_admin_token');
}

export async function apiRequest<T>(path: string, options: RequestInit & { skipAuth?: boolean } = {}): Promise<T> {
  const { skipAuth, ...rest } = options;
  const headers: Record<string, string> = { 'Content-Type': 'application/json', ...(rest.headers as Record<string, string>) };
  const token = getToken();
  if (!skipAuth && token) headers['Authorization'] = `Bearer ${token}`;
  const res = await fetch(`${API_BASE}${path}`, { ...rest, headers });
  if (res.status === 401) throw new Error('UNAUTHORIZED');
  if (!res.ok) throw new Error(await res.text() || `HTTP ${res.status}`);
  const ct = res.headers.get('content-type');
  if (ct?.includes('application/json')) return res.json() as Promise<T>;
  return res.text() as Promise<T>;
}

export const auth = {
  login: (email: string, password: string) =>
    apiRequest<{ accessToken: string }>('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }), skipAuth: true }),
};
