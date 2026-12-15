
import { useEffect, useState } from "react";
import {
  Link,
  useNavigate,
  useParams,
  useSearchParams,
} from "react-router";

import { getBook, deleteBook } from "../services/bookApi";
import BookCover from "../components/BookCover";
import RatingStars from "../components/RatingStars";
import Modal from "../components/Modal";
import CoverGenerator from "../features/ai-cover/CoverGenerator";
import { formatDate } from "../utils/date";
import { FiDownload } from "react-icons/fi";
import { useCanEdit } from "../hooks/useCanEdit";

import "./BookDetail.css";

// 독서 상태별 표시 정보
const READING_STATUS = {
  unread: "읽기 전",
  reading: "읽는 중",
  completed: "완독",
};

export default function BookDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();

  // 도서 정보 및 화면 상태
  const [book, setBook] = useState(null);
  const canEdit = useCanEdit(book);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [errorStatus, setErrorStatus] = useState(null);
  const [retry, setRetry] = useState(0);
  const [deleting, setDeleting] = useState(false);

  // AI 표지 생성 모달
  const [isModalOpen, setIsModalOpen] = useState(
    () => searchParams.get("generateCover") === "1"
  );

  // 삭제 확인 모달
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);

  // 서버에서 도서 정보 가져오기
  useEffect(() => {
    let active = true;

    async function loadBook() {
      setLoading(true);
      setError("");
      setErrorStatus(null);

      try {
        const data = await getBook(id);

        if (active) {
          setBook(data);
          setError("");
          setErrorStatus(null);
        }
      } catch (err) {
        if (active) {
          setError(
            err.message || "도서 정보를 불러오지 못했습니다."
          );
          setErrorStatus(err.status ?? null);
          setBook(null);
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    }

    loadBook();

    return () => {
      active = false;
    };
  }, [id, retry]);

  // AI 표지 생성 모달 닫기
  function handleCloseModal() {
    setIsModalOpen(false);

    if (searchParams.has("generateCover")) {
      const nextParams = new URLSearchParams(searchParams);
      nextParams.delete("generateCover");
      setSearchParams(nextParams, { replace: true });
    }
  }

  // 삭제 확인 모달 닫기
  function handleCloseDeleteModal() {
    if (deleting) return;

    setIsDeleteModalOpen(false);
  }

  // 도서 삭제
  async function handleDelete() {
    if (!canEdit || deleting) return;

    try {
      setDeleting(true);
      setError("");
      setErrorStatus(null);

      await deleteBook(id);

      setIsDeleteModalOpen(false);
      navigate("/books");
    } catch (err) {
      setError(
        err.message || "도서 삭제에 실패했습니다."
      );
      setErrorStatus(err.status ?? null);
    } finally {
      setDeleting(false);
    }
  }

  // 로딩 중
  if (loading) {
    return (
      <section className="book-detail">
        <p role="status">
          도서 정보를 불러오는 중입니다...
        </p>
      </section>
    );
  }

  // 존재하지 않는 도서
  if (errorStatus === 404 && !book) {
    return (
      <section className="book-detail">
        <h1>존재하지 않는 도서입니다.</h1>
        <Link to="/books">
          ← 도서 목록으로
        </Link>
      </section>
    );
  }

  // 서버 오류
  if (!book) {
    return (
      <section className="book-detail">
        <h1>도서 정보를 불러오지 못했습니다.</h1>

        <p role="alert">
          {error || "도서 정보가 없습니다."}
        </p>

        <button
          type="button"
          className="btn btn--secondary"
          onClick={() => setRetry((prev) => prev + 1)}
        >
          다시 시도
        </button>

        <Link to="/books">목록으로</Link>
      </section>
    );
  }

  // 기존 도서는 독서 기록 필드가 없을 수 있으므로 기본값 설정
  const readingStatus = READING_STATUS[book.readingStatus]
    ? book.readingStatus
    : "unread";

  const rating = book.rating ?? null;
  const oneLineReview = book.oneLineReview ?? "";

  return (
    <section className="book-detail">
      {/* 목록으로 이동 */}
      <Link to="/books">
        ← 목록으로
      </Link>

      <h1>도서 상세정보</h1>

      <p>
        도서 내용과 나의 독서 기록을 확인할 수 있습니다.
      </p>

      {/* ===================================
          기존 도서 정보 카드
      =================================== */}
      <div className="book-detail-card">

        {/* 표지 이미지 */}
        <div className="book-detail-cover">
          <BookCover
            src={book.coverImageUrl}
            title={book.title}
            size="lg"
          />

          {/* AI 표지 이미지 다운로드 */}
          {book.coverImageUrl?.startsWith("data:image/png;") && (
            <a
              href={book.coverImageUrl}
              download={`${book.title}_표지.png`}
              className="cover-download"
              title="표지 다운로드"
              aria-label="표지 다운로드"
            >
              <FiDownload size={16} />
            </a>
          )}
        </div>

        {/* 도서 기본 정보 */}
        <div className="book-detail-info">
          <h2>{book.title}</h2>

          <p>저자: {book.author}</p>

          <h3>도서 소개</h3>
          <p>{book.content}</p>

          <p>
            등록일: {formatDate(book.createdAt)}
          </p>

          <p>
            수정일: {formatDate(book.updatedAt)}
          </p>
        </div>
      </div>

      {/* ===================================
          나의 독서 기록 - 조회 전용
      =================================== */}
      <div className="book-detail-reading">

        {/* 카드 제목 */}
        <div className="book-detail-reading__header">
          <div>
            <h2>나의 독서 기록</h2>
            <p>
              이 책에 대한 나의 독서 현황과 감상
            </p>
          </div>
        </div>

        {/* 독서 상태 */}
        <div className="book-detail-reading__field">
          <h3>독서 상태</h3>

          <span
            className={
              `book-detail-reading__badge ` +
              `book-detail-reading__badge--${readingStatus}`
            }
          >
            {READING_STATUS[readingStatus]}
          </span>
        </div>

        {/* 별점 */}
        <div className="book-detail-reading__field">
          <div className="book-detail-reading__label-row">
            <h3>나의 평점</h3>

            <span className="book-detail-reading__score">
              {rating === null
                ? "미평가"
                : `${rating} / 5점`}
            </span>
          </div>

          {/* 별점 조회 전용 */}
          <RatingStars
            value={rating}
            readOnly
          />
        </div>

        {/* 한 줄 평 */}
        <div className="book-detail-reading__field">
          <h3>한 줄 평</h3>

          <p className="book-detail-reading__review">
            {oneLineReview ||
              "아직 작성한 한 줄 평이 없습니다."}
          </p>
        </div>

        {/* 독서 날짜 */}
        {(book.startedAt || book.finishedAt) && (
          <div className="book-detail-reading__dates">
            {book.startedAt && (
              <p>
                독서 시작일: {formatDate(book.startedAt)}
              </p>
            )}

            {book.finishedAt && (
              <p>
                완독일: {formatDate(book.finishedAt)}
              </p>
            )}
          </div>
        )}

      </div>

      {/* 기존 오류 안내 */}
      {error && !isDeleteModalOpen && (
        <p
          role="alert"
          className="book-detail__error"
        >
          {error}
        </p>
      )}

      {/* ===================================
          기존 도서 관리 버튼
      =================================== */}
      {canEdit && (
        <div className="book-detail-buttons">

          {/* AI 표지 생성 */}
          <button
            type="button"
            className="btn btn--primary"
            onClick={() => setIsModalOpen(true)}
            disabled={deleting}
          >
            AI 표지 생성
          </button>

          {/* 도서 수정 */}
          <button
            type="button"
            className="btn btn--secondary"
            onClick={() =>
              navigate(`/books/${id}/edit`)
            }
            disabled={deleting}
          >
            도서 수정
          </button>

          {/* 도서 삭제 */}
          <button
            type="button"
            className="btn btn--danger"
            onClick={() => {
              setError("");
              setIsDeleteModalOpen(true);
            }}
            disabled={deleting}
          >
            도서 삭제
          </button>
        </div>
      )}

      {/* ===================================
          AI 표지 생성 모달
      =================================== */}
      {canEdit && (
        <Modal
          open={isModalOpen}
          title="AI 표지 생성"
          onClose={handleCloseModal}
        >
          <CoverGenerator
            book={book}
            onSaved={(updatedBook) => {
              setBook(updatedBook);
              handleCloseModal();
            }}
          />
        </Modal>
      )}

      {/* ===================================
          도서 삭제 확인 모달
      =================================== */}
      {canEdit && (
        <Modal
          open={isDeleteModalOpen}
          title="도서 삭제"
          onClose={handleCloseDeleteModal}
          showCloseButton={false}
        >
          <div className="book-detail-delete-modal">

            <p>
              정말 이 도서를 삭제하시겠습니까?
            </p>

            <p className="book-detail-delete-warning">
              삭제한 도서는 복구할 수 없습니다.
            </p>

            {error && (
              <p
                role="alert"
                className="book-detail__error"
              >
                {error}
              </p>
            )}

            <div className="book-detail-delete-actions">

              <button
                type="button"
                className="btn btn--secondary"
                onClick={handleCloseDeleteModal}
                disabled={deleting}
              >
                취소
              </button>

              <button
                type="button"
                className="btn btn--danger"
                onClick={handleDelete}
                disabled={deleting}
              >
                {deleting ? "삭제 중..." : "삭제하기"}
              </button>

            </div>
          </div>
        </Modal>
      )}
    </section>
  );
}
