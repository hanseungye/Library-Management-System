import { useNavigate } from "react-router";
import { useState } from "react";

import BookForm from "../components/BookForm";
import BookCover from "../components/BookCover";
import Modal from "../components/Modal";
import BookSearch from "../features/book-search/BookSearch";
import { createBook } from "../services/bookApi";
import { toBookFields } from "../services/bookSearchApi";

import "./BookCreate.css";

const EMPTY_VALUES = { title: "", author: "", content: "" };

// 검색으로 선택한 책의 메타 정보
// 제목·저자·내용은 사용자가 고친 값(values)을 그대로 쓰고, 여기서는 출처 정보만 붙인다
function buildMeta(selected, values) {
  if (!selected) return {};
  const fields = toBookFields(selected);
  return {
    coverImageUrl: fields.coverImageUrl,
    coverSource: fields.coverSource,
    isbn: fields.isbn,
    sourceUrl: fields.sourceUrl,
    // 소개글을 그대로 두면 external, 사용자가 고쳤으면 user
    contentSource:
      selected.content && values.content === selected.content ? "external" : "user",
  };
}

export default function BookCreate() {
  const navigate = useNavigate();

  // 등록 실패 시 오류 메시지
  const [error, setError] = useState("");

  // 취소 모달 열림 여부
  const [isCancelModalOpen, setIsCancelModalOpen] = useState(false);

  // 검색으로 선택한 도서 (null = 직접 입력)
  const [selected, setSelected] = useState(null);

  const formInitial = selected
    ? { ...EMPTY_VALUES, title: selected.title, author: selected.author, content: selected.content }
    : EMPTY_VALUES;

  // 도서 등록
  async function handleSubmit(values) {
    setError("");

    try {
      const newBook = await createBook({ ...values, ...buildMeta(selected, values) });
      navigate(`/books/${newBook.id}`);
    } catch (err) {
      setError(err.message || "도서 등록에 실패했습니다.");
      throw err;
    }
  }

  // 취소 버튼 클릭 → 모달 열기
  function handleCancel() {
    setIsCancelModalOpen(true);
  }

  // 모달 닫기 → 계속 작성
  function handleCloseModal() {
    setIsCancelModalOpen(false);
  }

  // 등록 취소 확정 → 목록으로 이동
  function handleConfirmCancel() {
    setIsCancelModalOpen(false);
    navigate("/books");
  }

  return (
    <section className="book-create">

      {/* 페이지 제목 */}
      <div className="book-create__header">
        <h1>새로운 도서 등록</h1>
        <p>도서를 검색하거나 직접 입력해 새 책을 추가하세요.</p>
      </div>

      {/* 도서 검색 (선택) — BookForm(<form>) 바깥에 둬야 함 */}
      <BookSearch
        selected={selected}
        onSelect={setSelected}
        onClear={() => setSelected(null)}
      />

      {/* 도서 등록 카드 */}
      <div className="book-create__card">
        <div className="book-create__layout">

          {/* 왼쪽: 표지 미리보기 (검색으로 고른 책에 표지가 있으면 표시) */}
          <div className="book-create__cover">
            <BookCover
              src={selected?.thumbnail ?? ""}
              title={selected?.title ?? "기본 표지"}
              size="lg"
            />

            <p className="book-create__cover-info">
              {selected?.thumbnail
                ? "카카오 제공 표지입니다. 등록 후 AI 표지로 교체할 수 있습니다."
                : "도서 등록 후 AI 표지를 생성할 수 있습니다."}
            </p>
          </div>

          {/* 오른쪽: 도서 정보 입력폼 */}
          <div className="book-create__form">
            {/* key가 바뀌면 BookForm이 새로 마운트되어 initialValues를 다시 읽음 */}
            <BookForm
              key={selected?.sourceUrl ?? "blank"}
              initialValues={formInitial}
              onSubmit={handleSubmit}
              onCancel={handleCancel}
              submitLabel="도서 등록"
            />

            {error && (
              <p className="book-create__error" role="alert">
                {error}
              </p>
            )}
          </div>

        </div>
      </div>

      {/* 도서 등록 취소 모달 */}
      <Modal
        open={isCancelModalOpen}
        title="도서 등록 취소"
        onClose={handleCloseModal}
        showCloseButton={false}
      >
        <div className="book-create-cancel-modal">
          <p>정말 도서 등록을 취소하시겠습니까?</p>

          <p className="book-create-cancel-warning">
            작성 중인 내용은 저장되지 않습니다.
          </p>

          <div className="book-create-cancel-actions">
            <button
              type="button"
              className="btn btn--secondary"
              onClick={handleCloseModal}
            >
              계속 작성
            </button>

            <button
              type="button"
              className="btn btn--danger"
              onClick={handleConfirmCancel}
            >
              등록 취소
            </button>
          </div>
        </div>
      </Modal>

    </section>
  );
}
