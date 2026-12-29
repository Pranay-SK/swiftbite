import axios from 'axios';

// Normalize API base URL:
// - Docker production (VITE_API_BASE_URL=""): same-origin requests through Nginx (/api/...)
// - Local dev (VITE_API_BASE_URL unset): http://localhost:8080
// - If someone passes "/api" or "http://localhost:8080/api", strip trailing "/api"
//   because every request path in the app already starts with "/api/".
function normalizeApiBase(rawValue) {
  const value = rawValue === undefined ? 'http://localhost:8080' : String(rawValue);
  return value.trim().replace(/\/+$/, '').replace(/\/api$/i, '');
}

export const API_BASE = normalizeApiBase(import.meta.env.VITE_API_BASE_URL);

const api = axios.create({
  baseURL: API_BASE,
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
});

export function extractErrorMessage(error) {
  if (!error.response) {
    if (error.code === 'ECONNABORTED') {
      return 'Request timed out. Check that the API Gateway and target service are running.';
    }
    return `Cannot reach the API Gateway at ${API_BASE || window.location.origin}. Make sure the gateway is running and Nginx is configured correctly.`;
  }

  const { status, data } = error.response;

  if (typeof data === 'string' && data.trim()) {
    return data;
  }

  if (data?.messages && typeof data.messages === 'object') {
    const details = Object.entries(data.messages)
      .map(([field, msg]) => `${field}: ${msg}`)
      .join(' · ');
    if (details) return details;
  }

  if (Array.isArray(data?.errors) && data.errors.length > 0) {
    const details = data.errors
      .map((err) => err.defaultMessage || err.message || String(err))
      .join(' · ');
    if (details) return details;
  }

  if (data?.message) return data.message;
  if (data?.error) {
    if (status === 403) {
      return `${data.error} (403): You do not have permission for this action, or your session has expired.`;
    }
    return `${data.error} (${status})`;
  }

  if (status === 401) return 'Your session has expired. Please sign in again.';
  if (status === 403) return 'Access denied (403). You do not have permission for this action.';
  if (status === 404) return 'The requested resource was not found (404).';

  return error.message || `Request failed (${status})`;
}

let onUnauthorized = null;

export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler;
}

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('swiftbite_token');

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const requestUrl = error.config?.url || '';
    const isAuthEndpoint = requestUrl.includes('/api/auth/');

    if (status === 401 && !isAuthEndpoint && onUnauthorized) {
      onUnauthorized();
    }

    const message = extractErrorMessage(error);
    const wrapped = new Error(message);
    wrapped.status = status;
    wrapped.data = error.response?.data;

    return Promise.reject(wrapped);
  }
);

export const unwrap = (data) => {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.content)) return data.content;
  if (Array.isArray(data?.data)) return data.data;
  if (Array.isArray(data?.items)) return data.items;
  return data;
};

export function decodeJwt(token) {
  if (!token) return null;

  try {
    const parts = token.split('.');
    if (parts.length !== 3) return null;

    const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
    const padded = base64 + '='.repeat((4 - (base64.length % 4)) % 4);

    return JSON.parse(atob(padded));
  } catch {
    return null;
  }
}

export function isJwtExpired(token) {
  const payload = decodeJwt(token);
  if (!payload || !payload.exp) return false;

  return Date.now() >= payload.exp * 1000;
}

export function formatCurrency(value) {
  const num = Number(value ?? 0);
  return `₹${Number.isFinite(num) ? num.toFixed(2) : '0.00'}`;
}

export function formatDateTime(value) {
  if (!value) return '—';

  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return String(value);

  return d.toLocaleString('en-IN', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export default api;
