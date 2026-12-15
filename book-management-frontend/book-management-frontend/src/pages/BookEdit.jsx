import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router";
import BookForm from "../components/BookForm";
import { getBook, updateBook } from "../services/bookApi";
import { formatDate } from "../utils/date";
import "./BookEdit.css";

// 수정 가능한 도서 정보
const EDITABLE_FIELDS = [
  "title",
  "author",
  "content",
  "readingStatus",
  "rating",
  "oneLineReview",
];

// 기존 데이터와 비교해서 변경된 필드만 추출
function getChangedFields(original, values) {
  const changes = {};

  // 기존 도서에는 독서 기록 필드가 없을 수 있으므로 기본값 처리
  const normalizedOriginal = {
    ...original,
    readingStatus: original.readingStatus ?? "unread",
    rating: original.rating ?? null,
    oneLineReview: original.oneLineReview ?? "",
  };

  for (const key of EDITABLE_FIELDS) {
    if (values[key] !== normalizedOriginal[key]) {
      changes[key] = values[key];
    }
  }

  return changes;
}

function BookEdit() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [book, setBook] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  // 수정할 도서 정보 불러오기
  useEffect(() => {
    let ignore = false;

    async function load() {
      try {
        const data = await getBook(id);

        if (!ignore) {
          setBook(data);
          setError("");
        }
      } catch (e) {
        if (!ignore) {
          setError(e.message);
        }
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    }

    load();

    return () => {
      ignore = true;
    };
  }, [id]);

  // 도서 수정 저장
  async function handleSubmit(values) {
    const changes = getChangedFields(book, values);

    // 변경된 내용이 없다면 API 호출 없이 상세 페이지 이동
    if (Object.keys(changes).length === 0) {
      navigate(`/books/${id}`);
      return;
    }

    // 기존 PATCH API 사용
    await updateBook(id, changes);

    // 저장 성공 시 상세 페이지 이동
    navigate(`/books/${id}`, { replace: true });
  }

  // 수정 취소
  function handleCancel() {
    navigate(`/books/${id}`);
  }

  // 로딩 화면
  if (loading) {
    return (
      <p className="status" role="status">
        수정할 도서를 불러오는 중...
      </p>
    );
  }

  // 오류 화면
  if (error) {
    return (
      <div className="status status--error" role="alert">
        <p>{error}</p>

        <Link to="/books" className="btn btn--secondary">
          도서 목록으로
        </Link>
      </div>
    );
  }

  return (
    <section className="book-edit">
      {/* 상세 페이지로 돌아가기 */}
      <Link
        to={`/books/${id}`}
        className="book-edit__back"
      >
        ← 상세로 돌아가기
      </Link>

      {/* 페이지 제목 */}
      <header className="book-edit__header">
        <h1 className="book-edit__title">
          도서 수정
        </h1>

        <dl className="book-edit__meta">
          <div>
            <dt>작성일</dt>
            <dd>{formatDate(book.createdAt)}</dd>
          </div>

          <div>
            <dt>마지막 수정</dt>
            <dd>{formatDate(book.updatedAt)}</dd>
          </div>
        </dl>
      </header>

      {/* 기존 도서 정보를 포함한 수정 폼 */}
      <BookForm
        initialValues={{
          title: book.title,
          author: book.author,
          content: book.content,

          // 독서 기록 정보 추가
          readingStatus: book.readingStatus ?? "unread",
          rating: book.rating ?? null,
          oneLineReview: book.oneLineReview ?? "",
        }}
        onSubmit={handleSubmit}
        onCancel={handleCancel}
        submitLabel="저장"
      />
    </section>
  );
}

// App.jsx에서 기본 import로 사용
export default BookEdit;
