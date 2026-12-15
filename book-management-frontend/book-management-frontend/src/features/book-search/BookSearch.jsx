import { useRef, useState } from 'react';
import { searchBooks } from '../../services/bookSearchApi';
import BookCover from '../../components/BookCover';
import './BookSearch.css';

export default function BookSearch({ selected, onSelect, onClear }) {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState([]);
  const [status, setStatus] = useState('idle'); // idle | loading | success | error
  const [error, setError] = useState('');
  const reqIdRef = useRef(0);

  async function handleSearch(e) {
    e.preventDefault();
    if (!query.trim()) {
      setStatus('error');
      setError('검색어를 입력해 주세요.');
      return;
    }

    const myId = ++reqIdRef.current;
    setStatus('loading');
    setError('');
    try {
      const items = await searchBooks(query);
      if (myId !== reqIdRef.current) return; // 늦게 도착한 이전 요청은 버림
      setResults(items);
      setStatus('success');
    } catch (err) {
      if (myId !== reqIdRef.current) return;
      setStatus('error');
      setError(err.message);
    }
  }

  function handleReset() {
    onClear();
    setResults([]);
    setStatus('idle');
  }

  // 선택 후: 한 줄 요약으로 접기
  if (selected) {
    const meta = [selected.publisher, selected.publishedYear].filter(Boolean).join(' · ');
    return (
      <div className="book-search book-search--selected">
        <p className="book-search__selected-text">
          ✓ 선택됨: <strong>{selected.title}</strong>
          {meta && ` · ${meta}`}
        </p>
        <button type="button" className="btn btn--secondary" onClick={handleReset}>
          다시 검색
        </button>
      </div>
    );
  }

  return (
    <div className="book-search">
      <form className="book-search__form" onSubmit={handleSearch} role="search">
        <label htmlFor="book-search-input" className="book-search__label">
          도서 검색으로 빠르게 채우기 <span className="book-search__optional">(선택)</span>
        </label>
        <div className="book-search__row">
          <input
            id="book-search-input"
            className="book-search__input"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="도서 제목으로 검색"
            autoComplete="off"
          />
          <button type="submit" className="btn btn--primary" disabled={status === 'loading'}>
            {status === 'loading' ? '검색 중…' : '검색'}
          </button>
        </div>
      </form>

      {status === 'error' && (
        <p className="book-search__error" role="alert">{error}</p>
      )}

      {status === 'success' && results.length === 0 && (
        <p className="book-search__hint">검색 결과가 없습니다. 아래에 직접 입력해 주세요.</p>
      )}

      {status === 'success' && results.length > 0 && (
        <>
          <ul className="book-search__list">
            {results.map((c, i) => (
              <li key={c.sourceUrl || `${c.isbn}-${i}`} className="book-search__item">
                <div className="book-search__thumb">
                  <BookCover src={c.thumbnail} title={c.title} size="sm" />
                </div>
                <div className="book-search__info">
                  <p className="book-search__title">{c.title}</p>
                  <p className="book-search__meta">
                    {[c.author, c.publisher, c.publishedYear].filter(Boolean).join(' · ')}
                  </p>
                </div>
                <button type="button" className="btn btn--secondary" onClick={() => onSelect(c)}>
                  선택
                </button>
              </li>
            ))}
          </ul>
          <p className="book-search__hint">찾는 책이 없나요? 아래에 직접 입력하세요.</p>
        </>
      )}
    </div>
  );
}