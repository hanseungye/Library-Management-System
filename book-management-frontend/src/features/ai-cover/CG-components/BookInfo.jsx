/* 책 정보, 줄거리 입력창 */

import { LIMITS } from '../../../utils/validate';
const MAX_CONTENT = LIMITS.content;

export default function BookInfo({ values, onChange }) {
  return (
    <div className="CG-bookinfo">
      {/* 책 제목 */}
      <div className="CG-field">
        <label htmlFor="CG-title-input" className="CG-label">
          책 제목 <span className="CG-required">*</span>
        </label>
        <input
          id="CG-title-input"
          className="CG-input"
          value={values.title}
          onChange={(e) => onChange('title', e.target.value)}
          placeholder="책 제목을 입력하세요!"
        />
      </div>

      {/* 작가 */}
      <div className="CG-field">
        <label htmlFor="CG-author-input" className="CG-label">
          작가 <span className="CG-required">*</span>
        </label>
        <input
          id="CG-author-input"
          className="CG-input"
          value={values.author}
          onChange={(e) => onChange('author', e.target.value)}
          placeholder="작가 이름을 입력하세요!"
        />
      </div>

      {/* 책 내용 */}
      <div className="CG-field">
        <label htmlFor="CG-content-input" className="CG-label">
          책 내용 <span className="CG-required">*</span>
        </label>
        <textarea
          id="CG-content-input"
          className="CG-input CG-textarea"
          value={values.content}
          maxLength={MAX_CONTENT}
          onChange={(e) => onChange('content', e.target.value)}
          placeholder="책의 내용이나 줄거리를 입력해 주세요!"
        />
        <p className="CG-counter">
          {values.content.length} / {MAX_CONTENT}
        </p>
      </div>
    </div>
  );
}