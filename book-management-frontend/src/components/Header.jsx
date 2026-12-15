
import { Link, NavLink } from "react-router";
import { useAuth } from "../context/authContext";
import "./Header.css";

export default function Header() {
  const { user, checking, logout } = useAuth();

  return (
    <header className="header">
      <div className="header__inner">

        {/* 왼쪽: BOOKSPACE 로고 */}
        <Link to="/books" className="header__logo">
          <span className="header__logo-icon" aria-hidden="true">
            <svg
              width="19"
              height="19"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              strokeLinecap="round"
              strokeLinejoin="round"
            >
              <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" />
              <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2Z" />
              <path d="M9 7h7M9 11h7" />
            </svg>
          </span>
          <span>BOOKSPACE</span>
        </Link>

        {/* 오른쪽: 메뉴 */}
        <nav className="header__nav" aria-label="주요 메뉴">
          <NavLink
            to="/books"
            end
            className={({ isActive }) =>
              `header__link ${isActive ? "header__link--active" : ""}`
            }
          >
            내 서재
          </NavLink>

          {!checking && user && (
            <NavLink
              to="/books/new"
              className="btn btn--primary header__register"
            >
              + 새 도서 등록
            </NavLink>
          )}

          {!checking && (user ? (
            <>
              <span>{user.nickname ?? user.email}님</span>
              <button type="button" onClick={logout}>로그아웃</button>
            </>
          ) : (
            <>
              <Link to="/login">로그인</Link>
              <Link to="/signup">회원가입</Link>
            </>
          ))}
        </nav>

      </div>
    </header>
  );
}
