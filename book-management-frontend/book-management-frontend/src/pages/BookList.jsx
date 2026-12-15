
import { useEffect, useState } from 'react';
import { getBooks, deleteBook } from '../services/bookApi';
import BookCard from '../components/BookCard';
import Modal from '../components/Modal';
import { FaMagnifyingGlass } from 'react-icons/fa6';
import './BookList.css';

// 한 페이지에 표시할 도서 개수
const BOOKS_PER_PAGE = 6;

// 화면에 표시할 페이지 번호 개수
const VISIBLE_PAGES = 6;

export default function BookList() {
  const [books, setBooks] = useState([]);

  // 검색 상태
  const [keyword, setKeyword] = useState('');
  const [searchKeyword, setSearchKeyword] = useState('');

  // 페이지네이션 상태 (0부터 시작)
  const [currentPage, setCurrentPage] = useState(0);

  // 목록 및 삭제 상태
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [deletingId, setDeletingId] = useState(null);

  // 삭제 모달 상태
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleteError, setDeleteError] = useState('');

  const isDeleteModalOpen = deleteTarget !== null;

  // 1. 도서 목록 조회
  useEffect(() => {
    let active = true;

    async function fetchBooks() {
      try {
        setLoading(true);
        setError('');

        const data = await getBooks();

        if (!Array.isArray(data)) {
          throw new Error('도서 목록 데이터가 배열이 아닙니다.');
        }

        if (active) {
          setBooks(data);
        }
      } catch (err) {
        if (active) {
          setBooks([]);
          setError(
            err.message || '도서 목록 조회에 실패했습니다.'
          );
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    }

    fetchBooks();

    return () => {
      active = false;
    };
  }, []);

  // 2. 검색 버튼 또는 Enter 입력
  const handleSearch = (e) => {
    e.preventDefault();

    setSearchKeyword(keyword.trim());
    setCurrentPage(0);
  };

  // 3. 제목 및 저자 검색
  const filteredBooks = books.filter((book) =>
    `${book.title ?? ''} ${book.author ?? ''}`
      .toLowerCase()
      .includes(searchKeyword.toLowerCase())
  );

  // 4. 전체 페이지 수 계산
  const pageCount = Math.ceil(
    filteredBooks.length / BOOKS_PER_PAGE
  );

  // 5. 삭제 이후 페이지 범위 보정
  const safePage = Math.min(
    currentPage,
    Math.max(0, pageCount - 1)
  );

  // 6. 현재 페이지에 표시할 도서
  const startIndex = safePage * BOOKS_PER_PAGE;

  const currentBooks = filteredBooks.slice(
    startIndex,
    startIndex + BOOKS_PER_PAGE
  );

  // ========================================
  // 7. 페이지 번호 표시 범위 계산
  // ========================================

  // 마지막에 표시할 수 있는 시작 페이지
  const maxStartPage = Math.max(
    0,
    pageCount - VISIBLE_PAGES
  );

  // 1~5페이지는 1~6 표시
  // 6페이지부터는 현재 페이지를 시작 번호로 표시
  // 마지막 페이지 부근에서는 전체 페이지 수를 초과하지 않음
  const visibleStart =
    safePage >= VISIBLE_PAGES - 1
      ? Math.min(safePage, maxStartPage)
      : 0;

  // 화면에 표시할 페이지 번호 배열 생성
  const visiblePages = Array.from(
    {
      length: Math.min(VISIBLE_PAGES, pageCount)
    },
    (_, index) => visibleStart + index
  );

  // 페이지 변경
  const handlePageChange = (page) => {
    setCurrentPage(page);
  };

  // 8. 삭제 모달 열기
  const handleDelete = (book) => {
    if (deletingId !== null) return;

    setDeleteTarget(book);
    setDeleteError('');
  };

  // 9. 삭제 모달 닫기
  const handleCloseDeleteModal = () => {
    if (deletingId !== null) return;

    setDeleteTarget(null);
    setDeleteError('');
  };

  // 10. 도서 삭제 API 호출
  const handleConfirmDelete = async () => {
    if (!deleteTarget || deletingId !== null) return;

    const book = deleteTarget;

    try {
      setDeletingId(book.id);
      setDeleteError('');
      setError('');

      await deleteBook(book.id);

      setBooks((prev) =>
        prev.filter(
          (item) => String(item.id) !== String(book.id)
        )
      );

      setDeleteTarget(null);
    } catch (err) {
      setDeleteError(
        err.message || '도서 삭제에 실패했습니다.'
      );
    } finally {
      setDeletingId(null);
    }
  };

  return (
    <section className="book-list">
      {/* 메인페이지 제목 */}
      <div className="book-list__heading">
        <div>
          <h1>나만의 작은 서재</h1>
          <p className="muted">
            등록된 도서를 확인하고 관리할 수 있습니다.
          </p>
        </div>
      </div>

      {/* 도서 개수 및 검색 영역 */}
      <div className="book-list__toolbar">
        <h2>전체 도서 ({books.length})</h2>

        <form
          className="book-list__search-form"
          role="search"
          onSubmit={handleSearch}
        >
          <div className="book-list__search-wrap">
            <input
              type="search"
              className="field__input book-list__search"
              placeholder="책 제목 또는 저자 검색"
              aria-label="도서 검색"
              value={keyword}
              onChange={(e) =>
                setKeyword(e.target.value)
              }
            />

            <FaMagnifyingGlass
              className="book-list__search-icon"
              aria-hidden="true"
            />
          </div>

          <button
            type="submit"
            className="book-list__search-button"
          >
            검색
          </button>
        </form>
      </div>

      {/* 도서 목록 조회 오류 */}
      {error && (
        <p className="notice notice--error" role="alert">
          {error}
        </p>
      )}

      {/* 도서 목록 */}
      {loading ? (
        <div className="loading" role="status">
          <span className="spinner" aria-hidden="true" />
          도서 목록을 불러오는 중입니다.
        </div>
      ) : filteredBooks.length === 0 ? (
        <p className="notice notice--info">
          {searchKeyword
            ? '검색 결과가 없습니다.'
            : '등록된 도서가 없습니다.'}
        </p>
      ) : (
        <>
          {/* 현재 페이지의 도서 */}
          <div className="book-list__grid">
            {currentBooks.map((book) => (
              <article
                className="book-list__item"
                key={book.id}
              >
                <BookCard
                  book={book}
                  onDelete={handleDelete}
                  deleting={deletingId !== null}
                />
              </article>
            ))}
          </div>

          {/* 페이지네이션 */}
          {/* 도서가 1권 이상이면 페이지 번호 표시 */}
          {pageCount >= 1 && (
            <nav aria-label="도서 목록 페이지">
              <ul className="book-list__pagination">

                {/* 이전 페이지 버튼 */}
                <li
                  className={
                    safePage === 0
                      ? 'book-list__pagination-disabled'
                      : ''
                  }
                >
                  <button
                    type="button"
                    disabled={safePage === 0}
                    onClick={() =>
                      handlePageChange(safePage - 1)
                    }
                  >
                    이전
                  </button>
                </li>

                {/* 최대 6개의 페이지 번호 표시 */}
                {visiblePages.map((page) => (
                  <li
                    key={page}
                    className={
                      `book-list__pagination-page ${
                        safePage === page
                          ? 'book-list__pagination-active'
                          : ''
                      }`
                    }
                  >
                    <button
                      type="button"
                      aria-label={`${page + 1}페이지`}
                      aria-current={
                        safePage === page
                          ? 'page'
                          : undefined
                      }
                      onClick={() =>
                        handlePageChange(page)
                      }
                    >
                      {page + 1}
                    </button>
                  </li>
                ))}

                {/* 다음 페이지 버튼 */}
                <li
                  className={
                    safePage === pageCount - 1
                      ? 'book-list__pagination-disabled'
                      : ''
                  }
                >
                  <button
                    type="button"
                    disabled={safePage === pageCount - 1}
                    onClick={() =>
                      handlePageChange(safePage + 1)
                    }
                  >
                    다음
                  </button>
                </li>

              </ul>
            </nav>
          )}
        </>
      )}

      {/* 도서 삭제 모달 */}
      <Modal
        open={isDeleteModalOpen}
        title="도서 삭제"
        onClose={handleCloseDeleteModal}
        showCloseButton={false}
      >
        <div className="book-detail-delete-modal">
          <p>정말 이 도서를 삭제하시겠습니까?</p>

          <p className="book-detail-delete-warning">
            삭제한 도서는 복구할 수 없습니다.
          </p>

          {deleteError && (
            <p
              className="notice notice--error"
              role="alert"
            >
              {deleteError}
            </p>
          )}

          <div className="book-detail-delete-actions">
            <button
              type="button"
              className="btn btn--secondary"
              onClick={handleCloseDeleteModal}
              disabled={deletingId !== null}
            >
              취소
            </button>

            <button
              type="button"
              className="btn btn--danger"
              onClick={handleConfirmDelete}
              disabled={deletingId !== null}
            >
              {deletingId !== null
                ? '삭제 중...'
                : '삭제하기'}
            </button>
          </div>
        </div>
      </Modal>
    </section>
  );
}
