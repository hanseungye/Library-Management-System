
import { Link } from "react-router";
import BookCover from "./BookCover";
import RatingStars from "./RatingStars";
import { formatDate } from "../utils/date";
import { useCanEdit } from "../hooks/useCanEdit";
import "./BookCard.css";

// 독서 상태별 표시 정보
const READING_STATUS = {
  unread: {
    label: "읽기 전",
    className: "unread",
  },
  reading: {
    label: "읽는 중",
    className: "reading",
  },
  completed: {
    label: "완독",
    className: "completed",
  },
};

export default function BookCard({
  book,
  onDelete,
  deleting = false,
}) {
  const canEdit = useCanEdit(book);

  // 기존 도서 데이터에 상태 필드가 없는 경우 처리
  const readingStatus =
    READING_STATUS[book.readingStatus] ??
    READING_STATUS.unread;

  // 평점이 없는 도서는 미평가로 표시
  const rating = book.rating ?? null;

  return (
    <div className="book-card">
      {/* 도서 상세 페이지 이동 */}
      <Link
        to={`/books/${book.id}`}
        className="book-card__detail"
      >
        <BookCover
          src={book.coverImageUrl}
          title={book.title}
          size="sm"
        />

        <strong className="book-card__title">
          {book.title}
        </strong>

        <span className="book-card__meta">
          {book.author} · {formatDate(book.createdAt)}
        </span>

        {/* 신규: 독서 상태 배지 */}
        <span
          className={
            `book-card__status book-card__status--${readingStatus.className}`
          }
        >
          {readingStatus.label}
        </span>

        {/* 신규: 별점 표시 */}
        <div className="book-card__rating">
          <RatingStars
            value={rating}
            readOnly={true}
          />

          <span className="book-card__rating-text">
            {rating === null
              ? "미평가"
              : `${rating} / 5점`}
          </span>
        </div>
      </Link>

      {/* 기존 수정·삭제 버튼 */}
      <div className="book-card__actions">
        {canEdit && (
          <Link
            to={`/books/${book.id}/edit`}
            className={`btn btn--secondary btn--small ${
              deleting ? "btn--disabled" : ""
            }`}
            aria-disabled={deleting}
            tabIndex={deleting ? -1 : undefined}
            onClick={(e) => {
              if (deleting) e.preventDefault();
            }}
          >
            수정
          </Link>
        )}

        {canEdit && onDelete && (
          <button
            type="button"
            className="btn btn--outline-danger btn--small"
            onClick={() => onDelete(book)}
            disabled={deleting}
          >
            {deleting ? "삭제 중..." : "삭제"}
          </button>
        )}
      </div>
    </div>
  );
}
