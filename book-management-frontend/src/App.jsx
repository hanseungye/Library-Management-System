import { BrowserRouter, Routes, Route, Navigate, Link } from 'react-router';
import Header from './components/Header';
import BookList from './pages/BookList';
import BookCreate from './pages/BookCreate';
import BookDetail from './pages/BookDetail';
import BookEdit from './pages/BookEdit';
import Login from './pages/Login';
import Signup from './pages/Signup';
import RequireAuth from './components/requireAuth';
import { AuthProvider } from './context/AuthProvider';

// 라우팅만 담당. AI 표지 생성은 BookDetail 안에서 모달로 연다.
export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Header />
        <main className="page">
          <Routes>
            <Route path="/" element={<Navigate to="/books" replace />} />
            <Route path="/login" element={<Login />} />
            <Route path="/signup" element={<Signup />} />
            <Route path="/books" element={<BookList />} />
            <Route path="/books/new" element={<RequireAuth><BookCreate /></RequireAuth>} />
            <Route path="/books/:id" element={<BookDetail />} />
            <Route path="/books/:id/edit" element={<RequireAuth><BookEdit /></RequireAuth>} />
            <Route
              path="*"
              element={<p>페이지를 찾을 수 없습니다. <Link to="/books">목록으로</Link></p>}
            />
          </Routes>
        </main>
      </AuthProvider>
    </BrowserRouter>
  );
}
