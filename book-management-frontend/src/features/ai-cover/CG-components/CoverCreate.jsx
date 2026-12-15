/* 표지생성 버튼 */

import Button from '../../../components/Button';

export default function CoverCreate({ onGenerate, onRegenerate, hasCover, loading }) {
  return (
    <div className="CG-actions">
      <Button
        variant="primary"
        onClick={onGenerate}
        disabled={loading}
      >
        {loading ? '생성 중…' : '✦ AI 표지 생성'}
      </Button>

      <Button
        variant="secondary"
        onClick={onRegenerate}
        disabled={!hasCover || loading}
      >
        ↻ 다시 생성
      </Button>
    </div>
  );
}