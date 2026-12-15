// 도서 검색 (카카오 책 검색) — 백엔드 /api/book-search 경유 (B-07), 키는 서버 환경변수에만 있음
// 응답은 카카오 원본 그대로 전달됨 → 이 파일에서 우리 필드로 매핑 (D7)
import { ApiError } from './bookApi';
import { LIMITS } from '../utils/validate';

const SEARCH_PATH = `${import.meta.env.VITE_API_BASE}/book-search`;
const MAX_RESULTS = 5;

export async function searchBooks(query) {
  const q = query.trim();
  if (!q) return []; // 빈 검색어는 요청 자체를 하지 않음 (서버도 공백이면 400)

  const params = new URLSearchParams({ query: q, target: 'title', size: String(MAX_RESULTS) });

  let res;
  try {
    res = await fetch(`${SEARCH_PATH}?${params}`);
  } catch {
    throw new ApiError(0, '서버에 연결할 수 없습니다. 백엔드 서버(8080)가 실행 중인지 확인하세요.');
  }

  if (!res.ok) {
    // 서버 ErrorResponse의 message 우선 (400 공백 검색어, 502 카카오 호출 실패 등)
    let message = `검색에 실패했습니다. (${res.status})`;
    try {
      const errorBody = await res.json();
      if (errorBody?.message) message = errorBody.message;
    } catch {
      // 본문이 없거나 JSON이 아니면 기본 문구 사용
    }
    throw new ApiError(res.status, message);
  }

  const data = await res.json();
  return (data.documents ?? []).map(toCandidate); // 결과 판단은 documents 기준 (is_end 사용 안 함)
}

// 후보 → Book 저장용 필드 (BookCreate에서 사용)
export function toBookFields(candidate) {
  return {
    title: candidate.title,
    author: candidate.author,
    content: candidate.content,
    coverImageUrl: candidate.thumbnail,
    coverSource: candidate.thumbnail ? 'external' : 'none',
    contentSource: candidate.content ? 'external' : 'user',
    isbn: candidate.isbn,
    sourceUrl: candidate.sourceUrl,
  };
}

// ── 내부 매핑 ──────────────────────────────

function toCandidate(doc) {
  // ...doc 펼치기 금지: 카카오 status(판매 상태)가 섞여 들어오지 않도록 필요한 필드만 고름
  return {
    isbn: pickIsbn(doc.isbn),
    title: doc.title ?? '',
    author: formatAuthors(doc.authors),
    publisher: doc.publisher ?? '',
    publishedYear: doc.datetime ? doc.datetime.slice(0, 4) : '',
    thumbnail: doc.thumbnail ?? '',
    content: toExcerpt(doc.contents, LIMITS.content),
    sourceUrl: doc.url ?? '',
  };
}

// "8936434128 9788936434120" → 13자리 우선
function pickIsbn(isbn = '') {
  const parts = isbn.split(' ').filter(Boolean);
  return parts.find((p) => p.length === 13) ?? parts[0] ?? '';
}

// ['A'] → 'A', ['A','B','C'] → 'A 외 2명' (LIMITS.author 초과 방지)
function formatAuthors(authors = []) {
  if (authors.length === 0) return '';
  if (authors.length === 1) return authors[0];
  return `${authors[0]} 외 ${authors.length - 1}명`;
}

// 카카오 소개글은 잘린 상태로 옴 → 길이 제한 + 문장이 끊겼으면 … 표시
function toExcerpt(text = '', max) {
  const t = text.trim();
  if (!t) return '';
  const cut = t.length > max - 1 ? t.slice(0, max - 1) : t;
  return /[.!?…]$/.test(cut) ? cut : `${cut}…`;
}
