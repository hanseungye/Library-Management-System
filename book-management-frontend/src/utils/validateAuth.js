// 로그인·회원가입 입력 검증 
// 반환{ email?, password?, passwordConfirm?, nickname? }

export const AUTH_LIMITS = {
  email: 100,
  passwordMin: 8,
  passwordMax: 100,
  nickname: 20,
};

// 이메일주소 형태 확인 (공백, @ 중복 불가)
const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

// ── 필드별 검사 함수 (문제가 있으면 메시지, 없으면 '') ──────────────

function checkEmail(email) {
  const v = (email ?? '').trim();
  if (!v) return '이메일을 입력해 주세요.';
  if (v.length > AUTH_LIMITS.email) return `이메일은 ${AUTH_LIMITS.email}자 이하여야 합니다.`;
  if (!EMAIL_RE.test(v)) return '올바른 이메일 형식이 아닙니다.';
  return '';
}

function checkPassword(password) {
  const v = password ?? '';                       // 비밀번호는 trim 하지 않음 (공백도 비밀번호의 일부)
  if (!v) return '비밀번호를 입력해 주세요.';
  if (v.length < AUTH_LIMITS.passwordMin) return `비밀번호는 ${AUTH_LIMITS.passwordMin}자 이상이어야 합니다.`;
  if (v.length > AUTH_LIMITS.passwordMax) return `비밀번호는 ${AUTH_LIMITS.passwordMax}자 이하여야 합니다.`;
  return '';
}

function checkPasswordConfirm(password, passwordConfirm) {
  if (!passwordConfirm) return '비밀번호를 한 번 더 입력해 주세요.';
  if (password !== passwordConfirm) return '비밀번호가 일치하지 않습니다.';
  return '';
}

function checkNickname(nickname) {
  const v = (nickname ?? '').trim();
  if (!v) return '닉네임을 입력해 주세요.';
  if (v.length > AUTH_LIMITS.nickname) return `닉네임은 ${AUTH_LIMITS.nickname}자 이하여야 합니다.`;
  return '';
}

// 메시지가 있는 항목만 모아서 errors 객체로
function collect(checks) {
  const errors = {};
  for (const [key, message] of Object.entries(checks)) {
    if (message) errors[key] = message;
  }
  return errors;
}

// ── 화면에서 쓰는 함수 ──────────────────────────────

// 로그인: 빈칸만 확인 (형식·길이를 알려주면 가입 규칙이 노출되므로 최소한만)
export function validateLogin(values) {
  return collect({
    email: (values.email ?? '').trim() ? '' : '이메일을 입력해 주세요.',
    password: values.password ? '' : '비밀번호를 입력해 주세요.',
  });
}

// 회원가입: 4가지 전부 확인
export function validateSignup(values) {
  return collect({
    email: checkEmail(values.email),
    password: checkPassword(values.password),
    passwordConfirm: checkPasswordConfirm(values.password, values.passwordConfirm),
    nickname: checkNickname(values.nickname),
  });
}