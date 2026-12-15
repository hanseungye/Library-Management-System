// 도서 CRUD — 서버 통신은 이 파일에서만 (페이지에서 fetch 직접 호출 금지)
// Spring Boot 전환 시: .env 주소 변경 + 서버가 날짜를 넣으면 now() 관련 줄 삭제
import { request, ApiError } from './http';
export { ApiError };

function bookRequest(path, options) {
  return request(path, options).catch((error) => {
    if (
      error instanceof ApiError &&
      error.status === 404 &&
      error.message === '요청에 실패했습니다. (404)'
    ) {
      throw new ApiError(404, '존재하지 않는 도서입니다.', error.fieldErrors);
    }

    throw error;
  });
}

const now = () => new Date().toISOString();

export function getBooks() {
  return bookRequest('/books');
}

export function getBook(id) {
  return bookRequest(`/books/${id}`);
}

export function createBook({
  title,
  author,
  content,
  readingStatus = "unread",   // unread | reading | completed
  rating = null,
  oneLineReview = "",
  coverImageUrl = "",
  coverSource = "none",       // none | external | ai
  contentSource = "user",     // user | external
  isbn = "",
  sourceUrl = "",
}) {
  const t = now();

  return bookRequest("/books", {
    method: "POST",
    body: {
      title,
      author,
      content,
      readingStatus,
      rating,
      oneLineReview,
      startedAt: readingStatus === "reading" || readingStatus === "completed"
        ? t
        : null,
      finishedAt: readingStatus === "completed" ? t : null,
      coverImageUrl,
      coverSource,
      contentSource,
      isbn,
      sourceUrl,
      createdAt: t,
      updatedAt: t,
    },
  });
}

export function updateBook(id, changes) {
  return bookRequest(`/books/${id}`, {
    method: 'PATCH',
    body: { ...changes, updatedAt: now() },
  });
}

export function deleteBook(id) {
  return bookRequest(`/books/${id}`, { method: 'DELETE' });
}

// 기존 saveCover
/* export function saveCover(id, coverImageUrl) {
  return updateBook(id, { coverImageUrl });
} */

export function saveCover(id, coverImageUrl) {
  return updateBook(id, { coverImageUrl, coverSource: 'ai' });
}


export async function updateReadingStatus(id, readingStatus) {
  const book = await getBook(id);
  const t = now();

  const changes = {
    readingStatus,
  };

  if (readingStatus === "unread") {
    changes.startedAt = null;
    changes.finishedAt = null;
  }

  if (readingStatus === "reading") {
    changes.startedAt = book.startedAt ?? t;
    changes.finishedAt = null;
  }

  if (readingStatus === "completed") {
    changes.startedAt = book.startedAt ?? t;
    changes.finishedAt = t;
  }

  return updateBook(id, changes);
}
