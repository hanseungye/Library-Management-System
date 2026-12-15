// 도서 검색 (카카오 책 검색) — 프록시(/api/book-search) 경유, 키는 서버가 주입 (R9)
// 응답은 카카오 원본 → 이 파일에서 우리 필드로 매핑 (D7)
import { ApiError } from './bookApi';
import { LIMITS } from '../utils/validate';

const SEARCH_PATH = '/api/book-search';
const MAX_RESULTS = 5;

export async function searchBooks(query) {
  const q = query.trim();
  if (!q) return []; // 카카오는 빈 검색어에도 200 + 빈 결과를 주므로 요청 자체를 하지 않음

  const params = new URLSearchParams({ query: q, target: 'title', size: String(MAX_RESULTS) });

  let res;
  try {
    res = await fetch(`${SEARCH_PATH}?${params}`);
  } catch {
    throw new ApiError(0, '검색에 실패했습니다. 다시 시도해 주세요.');
  }

  if (res.status === 401) {
    throw new ApiError(401, '검색 설정에 문제가 있습니다. (키 확인 후 dev 서버 재시작)');
  }
  if (!res.ok) {
    throw new ApiError(res.status, `검색에 실패했습니다. (${res.status})`);
  }

  // 프록시가 없는 환경(배포)에선 index.html이 200으로 올 수 있음
  const type = res.headers.get('content-type') ?? '';
  if (!type.includes('application/json')) {
    throw new ApiError(501, '도서 검색은 현재 로컬 환경에서만 지원됩니다. 직접 입력해 주세요.');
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
