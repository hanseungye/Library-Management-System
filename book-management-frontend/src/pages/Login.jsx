import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router';

import Button from '../components/Button';
import { useAuth } from '../context/authContext';
import { validateLogin } from '../utils/validateAuth';

import './Auth.css';

export default function Login() {
  const location = useLocation();
  const navigate = useNavigate();
  const { login } = useAuth();

  // 회원가입 화면에서 넘어온 경우: 가입한 이메일을 미리 채우고 안내
  const fromSignup = location.state?.signedUp === true;

  const [values, setValues] = useState({
    email: location.state?.email ?? '',
    password: '',
  });
  const [errors, setErrors] = useState({});            // 칸 아래 에러 { email?, password? }
  const [serverError, setServerError] = useState('');   // 폼 위 에러 (로그인 실패, 서버 꺼짐)
  const [isSubmitting, setIsSubmitting] = useState(false);

  // 입력할 때마다 값 저장 + 그 칸의 에러 지우기
  function handleChange(e) {
    const { name, value } = e.target;
    setValues((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, [name]: '' }));
    setServerError('');
  }

  async function handleSubmit(e) {
    e.preventDefault();
    if (isSubmitting) return;

    // 1. 화면 검증 (빈칸)
    const validationErrors = validateLogin(values);
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    // 2. 서버 요청
    setIsSubmitting(true);
    setErrors({});
    setServerError('');

    try {
      await login(values);
      navigate(location.state?.from ?? '/books', { replace: true });
    } catch (err) {
      if (err.status === 401) {
        // 이메일이 없는지, 비밀번호가 틀렸는지 구분하지 않음 (보안)
        setServerError(err.message || '이메일 또는 비밀번호가 올바르지 않습니다.');
      } else if (err.status === 400 && Object.keys(err.fieldErrors ?? {}).length > 0) {
        setErrors(err.fieldErrors);                   // 서버 검증 메시지를 각 칸 아래에
      } else {
        setServerError(err.message || '로그인에 실패했습니다. 다시 시도해 주세요.');
      }
      setIsSubmitting(false);                         // 실패했을 때만 버튼 다시 활성화
    }
  }

  return (
    <section className="auth">
      <div className="auth__card">

        {/* 제목 */}
        <div className="auth__header">
          <h1 className="auth__title">로그인</h1>
          <p className="auth__desc">
            {fromSignup ? '가입이 완료되었습니다. 로그인해 주세요.' : 'BOOKSPACE에 오신 것을 환영합니다.'}
          </p>
        </div>

        {/* 서버 에러 (폼 위) */}
        {serverError && (
          <p className="auth__server-error" role="alert">{serverError}</p>
        )}

        {/* 입력 폼 — noValidate: 브라우저 기본 말풍선 대신 우리 검증 메시지 사용 */}
        <form className="auth__form" onSubmit={handleSubmit} noValidate>

          {/* 이메일 */}
          <div className="field">
            <label htmlFor="login-email" className="field__label">
              이메일 <span className="auth__required">*</span>
            </label>
            <input
              id="login-email"
              name="email"
              type="email"
              className="field__input"
              value={values.email}
              onChange={handleChange}
              placeholder="reader@example.com"
              autoComplete="email"
              aria-invalid={!!errors.email}
              aria-describedby={errors.email ? 'login-email-error' : undefined}
            />
            {errors.email && (
              <span id="login-email-error" className="field__error">{errors.email}</span>
            )}
          </div>

          {/* 비밀번호 */}
          <div className="field">
            <label htmlFor="login-password" className="field__label">
              비밀번호 <span className="auth__required">*</span>
            </label>
            <input
              id="login-password"
              name="password"
              type="password"
              className="field__input"
              value={values.password}
              onChange={handleChange}
              placeholder="비밀번호를 입력하세요"
              autoComplete="current-password"
              aria-invalid={!!errors.password}
              aria-describedby={errors.password ? 'login-password-error' : undefined}
            />
            {errors.password && (
              <span id="login-password-error" className="field__error">{errors.password}</span>
            )}
          </div>

          {/* 로그인 버튼 */}
          <Button type="submit" className="auth__submit" disabled={isSubmitting}>
            {isSubmitting ? '로그인 중…' : '로그인'}
          </Button>
        </form>

        {/* 회원가입으로 이동 */}
        <p className="auth__switch">
          계정이 없으신가요?
          <Link to="/signup">회원가입</Link>
        </p>

      </div>
    </section>
  );
}