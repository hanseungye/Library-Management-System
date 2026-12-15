// 회원 인증 API (회원가입·로그인·로그아웃·내 정보) — 서버 통신은 이 파일에서만
// 세션 로그인: 서버가 JSESSIONID 쿠키를 주고, 브라우저가 이후 요청에 자동으로
import { ApiError } from './bookApi'; // 도서 API와 같은 에러 클래스 사용 (화면에서 err.status로 구분)

const API_BASE = import.meta.env.VITE_API_BASE;

// A가 완료되면 주소 수정할 곳
const PATHS = {
  signup: '/members',
  login: '/members/login',
  logout: '/members/logout',
  member: (id) => `/members/${encodeURIComponent(id)}`,
};

// 인증 전용 요청 함수
// (D가 bookApi.js의 request()에 credentials를 넣고 export하면 그걸로 교체 예정)
async function authRequest(path, { method = 'GET', body } = {}) {
  const options = { method, credentials: 'include' };
  if (body !== undefined) {
    options.headers = { 'Content-Type': 'application/json' };
    options.body = JSON.stringify(body);
  }

  let res;
  try {
    res = await fetch(`${API_BASE}${path}`, options);
  } catch {
    throw new ApiError(0, '서버에 연결할 수 없습니다. 백엔드 서버(8080)가 실행 중인지 확인하세요.');
  }

  if (!res.ok) {
    const data = await res.json().catch(() => null); // 서버 ErrorResponse (없으면 null)

    // 필드별 메시지: 팀 ErrorResponse는 errors, 설계서 예시는 fieldErrors → 둘 다 대응
    const fieldErrors = data?.errors ?? data?.fieldErrors ?? {};

    const error = new ApiError(res.status, data?.message || `요청에 실패했습니다. (${res.status})`);
    error.fieldErrors = fieldErrors; // 화면에서 각 입력칸 아래에 표시할 때 사용
    throw error;
  }

  if (res.status === 204) return null; // 로그아웃 등 없는 응답
  return res.json();
}

// ── 화면에서 쓰는 함수 ──────────────────────────────

// 회원가입 → 201, 가입한 회원 정보 (비밀번호 제외)
// passwordConfirm은 서버로 보내지 않음
export function signup({ email, password, nickname }) {
  return authRequest(PATHS.signup, {
    method: 'POST',
    body: { email: email.trim().toLowerCase(), password, nickname: nickname.trim() },
  });
}

// 로그인 → 200, 회원 정보 + 서버가 세션 쿠키 발급
export function login({ email, password }) {
  return authRequest(PATHS.login, {
    method: 'POST',
    body: { email: email.trim().toLowerCase(), password },
  });
}

// 로그아웃 → 204 (세션이 없어도 204)
export function logout() {
  return authRequest(PATHS.logout, { method: 'POST' });
}

// 회원 id로 조회 → 200 회원 정보 / 로그인 안 했거나 다른 회원이면 401/403
// 앱 시작 시 로그인 상태 확인용
export function getMember(id) {
  return authRequest(PATHS.member(id));
}