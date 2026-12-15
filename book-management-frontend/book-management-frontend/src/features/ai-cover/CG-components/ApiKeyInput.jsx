/* API KEY 입력창 */

import { useState } from 'react';

export default function ApiKeyInput({ value, onChange }) {
  const [visible, setVisible] = useState(false);   

  return (
    <div className="CG-field">
      <label htmlFor="CG-apikey-input" className="CG-label">
        API KEY 입력 <span className="CG-required">*</span>
      </label>

      <div className="CG-input-wrap">
        <input
          id="CG-apikey-input"
          className="CG-input CG-apikey"
          type={visible ? 'text' : 'password'}
          value={value}
          onChange={(e) => onChange(e.target.value)}
          placeholder="sk-로 시작하는 키를 입력하세요"
          autoComplete="off"
          spellCheck={false}
        />
        <button
          type="button"
          className="CG-toggle"
          onClick={() => setVisible((prev) => !prev)}
          aria-label={visible ? 'API KEY 숨기기' : 'API KEY 보기'}      /* api 키값 보이기 안보이기 설정 */
        >
          {visible ? '숨기기' : '보기'}
        </button>
      </div>
    </div>
  );
}