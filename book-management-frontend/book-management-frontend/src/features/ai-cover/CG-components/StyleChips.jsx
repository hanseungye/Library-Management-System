/* AI 생성 스타일 5개 버튼 */

// 스타일별 프롬프트 작성
const STYLE_OPTIONS = [
  {id: 'watercolor',     label: '수채화',   prompt: '부드러운 수채화 스타일, 투명하게 번지는 물감, 가장자리가 은은하게 퍼지는 색감, 종이 질감이 살짝 보이는 느낌, 따뜻한 파스텔 톤, 몽환적이고 차분한 분위기.'},
  {id: 'illustration',   label: '일러스트', prompt: '현대적인 디지털 일러스트 스타일, 깔끔한 형태, 매끄러운 그라데이션, 선명하지만 조화로운 색감, 친근하고 생동감 있는 분위기, 요즘 그림책 표지 같은 느낌.'},
  {id: 'fantasy',        label: '판타지',   prompt: '웅장한 판타지 아트 스타일, 신비롭게 빛나는 마법의 빛, 깊고 풍부한 색감, 신비롭고 매혹적인 분위기, 경이로움과 모험심이 느껴지는 섬세한 배경.'},
  {id: 'minimal',        label: '미니멀',   prompt: '미니멀 디자인 스타일, 가운데에 단순한 상징 하나, 넓은 여백, 두세 가지 색만 사용한 평면적인 색감, 깔끔하고 세련된 구도.'},
  {id: 'oil',            label: '유화',     prompt: '고전 유화 스타일, 두껍고 선명한 붓 자국, 질감이 살아있는 물감, 강렬한 빛과 그림자의 대비, 깊고 따뜻한 색감, 미술관에 걸린 명화 같은 느낌.'},
];
export default function StyleChips({ value, onChange }) {
  return (
    <div className="CG-field">
      <p className="CG-label" id="CG-style-label">
        표지 스타일 <span className="CG-required">*</span>
      </p>

      <div className="CG-chips" role="radiogroup" aria-labelledby="CG-style-label">
        {STYLE_OPTIONS.map((style) => {
          const isActive = value === style.id;
          return (
            <button
              key={style.id}
              type="button"
              role="radio"
              aria-checked={isActive}
              className={`CG-chip ${isActive ? 'is-active' : ''}`}
              onClick={() => onChange(style)}   // 고른 스타일 통째로 { id, label, prompt } 전달
            >
              {style.label}
            </button>
          );
        })}
      </div>
    </div>
  );
}