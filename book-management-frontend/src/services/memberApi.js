import { request } from './http';

const BASE = '/members';

export function createMember({ email, password, nickname }) {
  return request(BASE, { method: 'POST', body: { email, password, nickname } });
}

export function loginMember({ email, password }) {
  return request(`${BASE}/login`, { method: 'POST', body: { email, password } });
}

export function logoutMember() {
  return request(`${BASE}/logout`, { method: 'POST' });
}

// 조회·수정 대상은 URL의 회원 id로 지정
export function getMember(id) {
  return request(`${BASE}/${encodeURIComponent(id)}`);
}

// 날짜는 서버가 정하므로 updatedAt을 보내지 않음
export function updateMember(id, changes) {
  return request(`${BASE}/${encodeURIComponent(id)}`, { method: 'PATCH', body: changes });
}
