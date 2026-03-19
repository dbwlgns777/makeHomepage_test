const JH_gv_API_BASE = 'http://localhost:8080/api';

async function request(JH_lv_path, JH_lv_options = {}) {
 const JH_lv_response = await fetch(`${JH_gv_API_BASE}${JH_lv_path}`, JH_lv_options);
 const JH_lv_text = await JH_lv_response.text();
 const JH_lv_data = JH_lv_text ? JSON.parse(JH_lv_text) : null;
 if (!JH_lv_response.ok) {
  throw new Error(JH_lv_data?.message || '요청 처리 중 오류가 발생했습니다.');
 }
 return JH_lv_data;
}

export function getSiteConfig() {
 return request('/public/site-config');
}

export function adminLogin(JH_lv_username, JH_lv_password) {
 return request('/admin/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ username: JH_lv_username, password: JH_lv_password }),
 });
}

export function getAdminConfig(JH_lv_token) {
 return request('/admin/site-config', {
  headers: { 'X-Admin-Token': JH_lv_token },
 });
}

export function createCategory(JH_lv_token, JH_lv_payload) {
 return request('/admin/categories', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json', 'X-Admin-Token': JH_lv_token },
  body: JSON.stringify(JH_lv_payload),
 });
}

export function updateCategory(JH_lv_token, JH_lv_id, JH_lv_payload) {
 return request(`/admin/categories/${JH_lv_id}`, {
  method: 'PUT',
  headers: { 'Content-Type': 'application/json', 'X-Admin-Token': JH_lv_token },
  body: JSON.stringify(JH_lv_payload),
 });
}

export function removeCategory(JH_lv_token, JH_lv_id) {
 return request(`/admin/categories/${JH_lv_id}`, {
  method: 'DELETE',
  headers: { 'X-Admin-Token': JH_lv_token },
 });
}

export function updatePage(JH_lv_token, JH_lv_pageKey, JH_lv_payload) {
 return request(`/admin/pages/${JH_lv_pageKey}`, {
  method: 'PUT',
  headers: { 'Content-Type': 'application/json', 'X-Admin-Token': JH_lv_token },
  body: JSON.stringify(JH_lv_payload),
 });
}
