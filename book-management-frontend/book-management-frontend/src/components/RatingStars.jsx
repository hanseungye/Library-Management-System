
import "./RatingStars.css";

export default function RatingStars({
  value = null,
  onChange,
  readOnly = false,
}) {
  const stars = [1, 2, 3, 4, 5];

  // 별점 표시용 클래스
  function getStarClass(star) {
    return `rating-stars__star ${
      star <= value ? "active" : ""
    }`;
  }

  return (
    <div
      className={`rating-stars ${
        readOnly ? "rating-stars--readonly" : ""
      }`}
      role={readOnly ? "img" : "group"}
      aria-label={
        readOnly
          ? `평점 ${value ?? "미평가"} / 5점`
          : "도서 평점 선택"
      }
    >
      {stars.map((star) => {
        // 읽기 전용: 버튼 대신 span으로 표시
        if (readOnly) {
          return (
            <span
              key={star}
              className={getStarClass(star)}
              aria-hidden="true"
            >
              ★
            </span>
          );
        }

        // 입력용: 별 클릭으로 평점 변경
        return (
          <button
            key={star}
            type="button"
            className={getStarClass(star)}
            onClick={() => {
              if (onChange) {
                onChange(value === star ? null : star);
              }
            }}
            aria-label={`${star}점 선택`}
            aria-pressed={value === star}
          >
            ★
          </button>
        );
      })}
    </div>
  );
}

