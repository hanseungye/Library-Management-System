import { useAuth } from '../context/authContext';

export function useCanEdit(book) {
  const { user } = useAuth();
  // 서버 도서 응답에 memberId가 있어야 하고, 타입(숫자/문자열)을 맞춰야 함
  return Boolean(user && book?.memberId != null && Number(book.memberId) === Number(user.id));
}