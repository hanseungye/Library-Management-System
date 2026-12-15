

import { useState } from "react";
import { validateBook, LIMITS } from "../utils/validate";
import RatingStars from "./RatingStars";
import "./BookForm.css";

// 도서 등록·수정 페이지 공통 입력폼
export default function BookForm({
  initialValues = { title: "", author: "", content: "" },
  onSubmit,
  onCancel,
  submitLabel = "저장",
}) {
  const [values, setValues] = useState({
    title: initialValues.title ?? "",
    author: initialValues.author ?? "",
    content: initialValues.content ?? "",
    readingStatus: initialValues.readingStatus ?? "unread",
    rating: initialValues.rating ?? null,
    oneLineReview: initialValues.oneLineReview ?? "",
  });

  const [errors, setErrors] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);

  // 일반 입력값 변경
  function handleChange(e) {
    const { name, value } = e.target;

    setValues((prev) => ({
      ...prev,
      [name]: value,
    }));

    setErrors((prev) => ({
      ...prev,
      [name]: "",
    }));
  }

  // 별점 변경
  function handleRatingChange(rating) {
    setValues((prev) => ({
      ...prev,
      rating,
    }));

    setErrors((prev) => ({
      ...prev,
      rating: "",
    }));
  }

  // 등록 또는 수정
  async function handleSubmit(e) {
    e.preventDefault();

    if (isSubmitting) return;

    const cleanedValues = {
      title: values.title.trim(),
      author: values.author.trim(),
      content: values.content.trim(),
      readingStatus: values.readingStatus,
      rating: values.rating,
      oneLineReview: values.oneLineReview.trim(),
    };

    const validationErrors = validateBook(cleanedValues);

    // 독서 상태 검증
    if (
      !["unread", "reading", "completed"].includes(
        cleanedValues.readingStatus
      )
    ) {
      validationErrors.readingStatus =
        "독서 상태를 선택해 주세요.";
    }

    // 별점 검증 (1~5점 또는 미평가)
    if (
      cleanedValues.rating !== null &&
      (!Number.isInteger(cleanedValues.rating) ||
        cleanedValues.rating < 1 ||
        cleanedValues.rating > 5)
    ) {
      validationErrors.rating =
        "평점은 1~5점으로 선택해 주세요.";
    }

    // 한 줄 평 검증
    if (cleanedValues.oneLineReview.length > 100) {
      validationErrors.oneLineReview =
        "한 줄 평은 100자 이내로 입력해 주세요.";
    }

    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    setIsSubmitting(true);
    setErrors({});

    try {
      await onSubmit(cleanedValues);
    } catch {
      setErrors((prev) => ({
        ...prev,
        submit: "저장에 실패했습니다. 다시 시도해 주세요.",
      }));
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <form
      className="book-form"
      onSubmit={handleSubmit}
      noValidate
    >
      {/* =========================
          기본 도서 정보
      ========================= */}

      {/* 도서 제목 */}
      <div className="book-form__field">
        <label htmlFor="book-title">
          도서 제목 <span>*</span>
        </label>

        <input
          id="book-title"
          name="title"
          type="text"
          value={values.title}
          onChange={handleChange}
          placeholder="책 제목을 입력하세요"
          maxLength={LIMITS.title + 1}
          aria-invalid={!!errors.title}
          aria-describedby={
            errors.title ? "title-error" : undefined
          }
        />

        <div className="book-form__info">
          <span
            className="book-form__error"
            id="title-error"
            role="alert"
          >
            {errors.title}
          </span>
          <span>
            {values.title.length}/{LIMITS.title}
          </span>
        </div>
      </div>

      {/* 저자 */}
      <div className="book-form__field">
        <label htmlFor="book-author">
          저자 <span>*</span>
        </label>

        <input
          id="book-author"
          name="author"
          type="text"
          value={values.author}
          onChange={handleChange}
          placeholder="저자 이름을 입력하세요"
          maxLength={LIMITS.author + 1}
          aria-invalid={!!errors.author}
          aria-describedby={
            errors.author ? "author-error" : undefined
          }
        />

        <div className="book-form__info">
          <span
            className="book-form__error"
            id="author-error"
            role="alert"
          >
            {errors.author}
          </span>
          <span>
            {values.author.length}/{LIMITS.author}
          </span>
        </div>
      </div>

      {/* 도서 내용 */}
      <div className="book-form__field">
        <label htmlFor="book-content">
          도서 내용 <span>*</span>
        </label>

        <textarea
          id="book-content"
          name="content"
          value={values.content}
          onChange={handleChange}
          placeholder="도서 내용 또는 줄거리를 입력하세요"
          rows={6}
          maxLength={LIMITS.content + 1}
          aria-invalid={!!errors.content}
          aria-describedby={
            errors.content ? "content-error" : undefined
          }
        />

        <div className="book-form__info">
          <span
            className="book-form__error"
            id="content-error"
            role="alert"
          >
            {errors.content}
          </span>
          <span>
            {values.content.length}/{LIMITS.content}
          </span>
        </div>
      </div>

      {/* =========================
          나의 독서 기록 카드
      ========================= */}
      <div className="book-form__reading-section">
        <h3 className="book-form__reading-title">
          📖 나의 독서 기록
        </h3>

        {/* 독서 상태 */}
        <div className="book-form__field">
          <label htmlFor="book-reading-status">
            독서 상태
          </label>

          <select
            id="book-reading-status"
            name="readingStatus"
            value={values.readingStatus}
            onChange={handleChange}
            aria-invalid={!!errors.readingStatus}
          >
            <option value="unread">읽기 전</option>
            <option value="reading">읽는 중</option>
            <option value="completed">완독</option>
          </select>

          {errors.readingStatus && (
            <p className="book-form__error" role="alert">
              {errors.readingStatus}
            </p>
          )}
        </div>

        {/* 별점 */}
        <div className="book-form__field">
          <label>나의 평점 (5점 만점)</label>

          <RatingStars
            value={values.rating}
            onChange={handleRatingChange}
          />

          <p className="book-form__rating-text">
            {values.rating === null
              ? "아직 평가하지 않았어요."
              : `${values.rating} / 5점`}
          </p>

          {errors.rating && (
            <p className="book-form__error" role="alert">
              {errors.rating}
            </p>
          )}
        </div>

        {/* 한 줄 평 */}
        <div className="book-form__field">
          <label htmlFor="book-one-line-review">
            한 줄 평
          </label>

          <textarea
            id="book-one-line-review"
            name="oneLineReview"
            value={values.oneLineReview}
            onChange={handleChange}
            placeholder="이 책을 한 문장으로 표현한다면?"
            rows={2}
            maxLength={100}
            aria-invalid={!!errors.oneLineReview}
          />

          <div className="book-form__info">
            <span
              className="book-form__error"
              role="alert"
            >
              {errors.oneLineReview}
            </span>
            <span>
              {values.oneLineReview.length}/100
            </span>
          </div>
        </div>
      </div>

      {/* API 오류 안내 */}
      {errors.submit && (
        <p
          className="book-form__submit-error"
          role="alert"
        >
          {errors.submit}
        </p>
      )}

      {/* 하단 버튼 */}
      <div className="book-form__actions">
        <button
          type="button"
          className="btn btn--secondary"
          onClick={onCancel}
          disabled={isSubmitting}
        >
          취소
        </button>

        <button
          type="submit"
          className="btn btn--primary"
          disabled={isSubmitting}
        >
          {isSubmitting ? "저장 중..." : submitLabel}
        </button>
      </div>
    </form>
  );
}
