import { useState } from 'react';
import { Link, useNavigate } from 'react-router';

import Button from '../components/Button';
import { signup } from '../services/authApi';
import { validateSignup, AUTH_LIMITS } from '../utils/validateAuth';

import './Auth.css';

const EMPTY = { email: '', password: '', passwordConfirm: '', nickname: '' };

export default function Signup() {
  const navigate = useNavigate();

  const [values, setValues] = useState(EMPTY);
  const [errors, setErrors] = useState({});            // 칸 아래 에러
  const [serverError, setServerError] = useState('');   // 폼 위 에러 (서버 꺼짐 등)
  const [isSubmitting, setIsSubmitting] = useState(false);

  // 입력할 때마다 값 저장 + 그 칸의 에러 지우기
  function handleChange(e) {
    const { name, value } = e.target;
    setValues((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({
      ...prev,
      [name]: '',
      // 비밀번호를 고치면 '비밀번호 확인' 불일치 에러도 다시 판단해야 하므로 같이 지움
      ...(name === 'password' ? { passwordConfirm: '' } : {}),
    }));
    setServerError('');
  }

  async function handleSubmit(e) {
    e.preventDefault();
    if (isSubmitting) return;

    // 1. 화면 검증 (형식·길이·비밀번호 일치)
    const validationErrors = validateSignup(values);
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    // 2. 서버 요청 (passwordConfirm은 authApi에서 빼고 보냄)
    setIsSubmitting(true);
    setErrors({});
    setServerError('');

    try {
      const member = await signup(values);

      // 3. 가입 성공 → 로그인 화면으로 (이메일 미리 채우기 + 완료 안내)
      navigate('/login', {
        replace: true,
        state: { signedUp: true, email: member?.email ?? values.email.trim().toLowerCase() },
      });
    } catch (err) {
      if (err.status === 409) {
        // 이메일 중복 → 이메일 칸 아래에 표시
        setErrors({ email: err.message || '이미 사용 중인 이메일입니다.' });
      } else if (err.status === 400 && Object.keys(err.fieldErrors ?? {}).length > 0) {
        // 서버 검증 실패 → 각 칸 아래에 서버 메시지
        setErrors(err.fieldErrors);
      } else {
        setServerError(err.message || '회원가입에 실패했습니다. 다시 시도해 주세요.');
      }
      setIsSubmitting(false);
    }
  }

  // 입력칸 하나를 그리는 작은 함수 (4개 칸이 같은 구조라 반복을 줄임)
  function renderField({ name, label, type = 'text', placeholder, autoComplete, hint }) {
    const id = `signup-${name}`;
    const errorId = `${id}-error`;
    const hintId = `${id}-hint`;

    return (
      <div className="field">
        <label htmlFor={id} className="field__label">
          {label} <span className="auth__required">*</span>
        </label>
        <input
          id={id}
          name={name}
          type={type}
          className="field__input"
          value={values[name]}
          onChange={handleChange}
          placeholder={placeholder}
          autoComplete={autoComplete}
          aria-invalid={!!errors[name]}
          aria-describedby={errors[name] ? errorId : hint ? hintId : undefined}
        />
        {errors[name] ? (
          <span id={errorId} className="field__error">{errors[name]}</span>
        ) : (
          hint && <span id={hintId} className="auth__hint">{hint}</span>
        )}
      </div>
    );
  }

  return (
    <section className="auth">
      <div className="auth__card">

        {/* 제목 */}
        <div className="auth__header">
          <h1 className="auth__title">회원가입</h1>
          <p className="auth__desc">나만의 서재를 만들어 보세요.</p>
        </div>

        {/* 서버 에러 (폼 위) */}
        {serverError && (
          <p className="auth__server-error" role="alert">{serverError}</p>
        )}

        <form className="auth__form" onSubmit={handleSubmit} noValidate>
          {renderField({
            name: 'email',
            label: '이메일',
            type: 'email',
            placeholder: 'reader@example.com',
            autoComplete: 'email',
            hint: '로그인할 때 사용하는 아이디입니다.',
          })}

          {renderField({
            name: 'password',
            label: '비밀번호',
            type: 'password',
            placeholder: '비밀번호를 입력하세요',
            autoComplete: 'new-password',
            hint: `${AUTH_LIMITS.passwordMin}자 이상 입력하세요.`,
          })}

          {renderField({
            name: 'passwordConfirm',
            label: '비밀번호 확인',
            type: 'password',
            placeholder: '비밀번호를 한 번 더 입력하세요',
            autoComplete: 'new-password',
          })}

          {renderField({
            name: 'nickname',
            label: '닉네임',
            placeholder: '책읽는곰',
            autoComplete: 'nickname',
            hint: `화면에 보이는 이름입니다. (${values.nickname.trim().length}/${AUTH_LIMITS.nickname}자)`,
          })}

          <Button type="submit" className="auth__submit" disabled={isSubmitting}>
            {isSubmitting ? '처리 중....' : '회원가입'}
          </Button>
        </form>

        {/* 로그인으로 이동 */}
        <p className="auth__switch">
          이미 계정이 있으신가요?
          <Link to="/login">로그인</Link>
        </p>

      </div>
    </section>
  );
}