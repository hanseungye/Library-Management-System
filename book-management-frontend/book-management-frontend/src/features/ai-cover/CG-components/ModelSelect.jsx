/* 표지생성 모델 */

// 사용할 모델 (gpt-image-2, 1024x1536 고정)
const AI_MODEL = {
  id: 'gpt-image-2',
  label: 'GPT Image 2',
  size: '1024x1536',
};

// 이미지 품질 선택
const QUALITY_OPTIONS = [
  { id: 'low',    label: '낮음' },
  { id: 'medium', label: '보통' },
  { id: 'high',   label: '높음'},
];

export default function ModelSelect({ quality, onQualityChange }) {
  return (
    <div className="CG-row">
      {/* AI 모델: 고정 */}
      <div className="CG-field">
        <label htmlFor="CG-model-select" className="CG-label">
          AI 모델
        </label>
        <select
          id="CG-model-select"
          className="CG-input CG-select"
          value={AI_MODEL.id}
          disabled
        >
          <option value={AI_MODEL.id}>{AI_MODEL.label}</option>
        </select>
      </div>

      {/* 이미지 품질: 선택 */}
      <div className="CG-field">
        <label htmlFor="CG-quality-select" className="CG-label">
          이미지 품질 <span className="CG-required">*</span>
        </label>
        <select
          id="CG-quality-select"
          className="CG-input CG-select"
          value={quality}
          onChange={(e) => onQualityChange(e.target.value)}
        >
          {QUALITY_OPTIONS.map((option) => (
            <option key={option.id} value={option.id}>
              {option.label}
            </option>
          ))}
        </select>
      </div>
    </div>
  );
}