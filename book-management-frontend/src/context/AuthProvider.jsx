import { useEffect, useRef, useState } from 'react';
import { useLocation, useNavigate } from 'react-router';
import * as authApi from '../services/authApi';          // C가 만드는 파일
import { setUnauthorizedHandler } from '../services/http';
import { AuthContext } from './authContext';

const ID_KEY = 'userId'; // 복원용 힌트일 뿐, 인증은 서버 세션이 함

export function AuthProvider({ children }) {
  const navigate = useNavigate();
  const location = useLocation();
  const [savedId] = useState(() => localStorage.getItem(ID_KEY));
  const [user, setUser] = useState(null);         // null = 비로그인
  const [checking, setChecking] = useState(Boolean(savedId)); // 앱 시작 시 복원 확인 중
  const checkingRef = useRef(Boolean(savedId));   // 401 핸들러에서 읽는 용도

  function clearUser() {
    localStorage.removeItem(ID_KEY);
    setUser(null);
  }

  function finishChecking() {
    checkingRef.current = false;
    setChecking(false);
  }

  useEffect(() => {
    if (!savedId) return;

    authApi.getMember(savedId)
      .then(setUser)
      .catch(clearUser) // 401(세션 만료)·403(다른 회원의 id)이면 비로그인으로
      .finally(finishChecking);
  }, [savedId]);

  // 쓰기 요청에서 401이 오면 상태를 비우고 로그인 화면으로
  useEffect(() => {
    setUnauthorizedHandler(() => {
      if (checkingRef.current) return; // 복원 확인 중의 401은 무시
      clearUser();
      navigate('/login', { state: { from: location.pathname } });
    });
  }, [navigate, location.pathname]);

  async function login(values) {
    const member = await authApi.login(values);
    localStorage.setItem(ID_KEY, String(member.id));
    setUser(member);
    return member;
  }

  async function logout() {
    try {
      await authApi.logout();
    } finally {
      clearUser();
      navigate('/books');
    }
  }

  return (
    <AuthContext.Provider value={{ user, checking, login, logout, setUser }}>
      {children}
    </AuthContext.Provider>
  );
}