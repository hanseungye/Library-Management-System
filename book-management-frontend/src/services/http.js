const API_BASE = import.meta.env.VITE_API_BASE;
export class ApiError extends Error {
  constructor(status, message, fieldErrors = null) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

// 401이 와도 로그인 화면으로 보내면 안 되는 경로
const NO_REDIRECT_401 = ['/members/login'];
let onUnauthorized = null;
export const setUnauthorizedHandler = (fn) => { onUnauthorized = fn; };

export async function request(path, { method = 'GET', body } = {}) {
  const options = { method, credentials: 'include' }; // 쿠키 송수신
  if (body !== undefined) {
    options.headers = { 'Content-Type': 'application/json' };
    options.body = JSON.stringify(body);
  }

  let res;
  try {
    res = await fetch(`${API_BASE}${path}`, options);
  } catch {
    throw new ApiError(0, '서버와 연결할 수 없습니다. 백엔드 서버가 실행 중인지 확인해주세요.');
  }

  if (!res.ok) {
    const data = await res.json().catch(() => null); // 서버의 ErrorResponse
    if (res.status === 401 && !NO_REDIRECT_401.includes(path)) onUnauthorized?.();
    throw new ApiError(res.status, data?.message ?? `요청에 실패했습니다. (${res.status})`, data?.fieldErrors);
  }

  if (res.status === 204) return null;
  return res.json();
}