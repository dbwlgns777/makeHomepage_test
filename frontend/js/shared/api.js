const API_BASE = 'http://localhost:8080/api';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, options);
  const text = await response.text();
  const data = text ? JSON.parse(text) : null;
  if (!response.ok) {
    throw new Error(data?.message || '요청 처리 중 오류가 발생했습니다.');
  }
  return data;
}

export function getSiteConfig() {
  return request('/public/site-config');
}

export function adminLogin(username, password) {
  return request('/admin/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password }),
  });
}

export function getAdminConfig(token) {
  return request('/admin/site-config', {
    headers: { 'X-Admin-Token': token },
  });
}

export function createCategory(token, payload) {
  return request('/admin/categories', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'X-Admin-Token': token },
    body: JSON.stringify(payload),
  });
}

export function updateCategory(token, id, payload) {
  return request(`/admin/categories/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', 'X-Admin-Token': token },
    body: JSON.stringify(payload),
  });
}

export function removeCategory(token, id) {
  return request(`/admin/categories/${id}`, {
    method: 'DELETE',
    headers: { 'X-Admin-Token': token },
  });
}

export function updatePage(token, pageKey, payload) {
  return request(`/admin/pages/${pageKey}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', 'X-Admin-Token': token },
    body: JSON.stringify(payload),
  });
}
