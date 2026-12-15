
import './Modal.css';

// 공통 모달 컴포넌트
export default function Modal({
  open,
  title,
  onClose,
  children,
  showCloseButton = true,
}) {
  if (!open) return null;

  return (
    <div className="modal" onClick={onClose}>
      <div
        className="modal__box"
        role="dialog"
        aria-modal="true"
        aria-label={title}
        onClick={(e) => e.stopPropagation()}
      >
        <div className="modal__head">
          <h2 className="modal__title">{title}</h2>

          {showCloseButton && (
            <button
              type="button"
              className="btn btn--secondary"
              onClick={onClose}
            >
              닫기
            </button>
          )}
        </div>

        {children}
      </div>
    </div>
  );
}

