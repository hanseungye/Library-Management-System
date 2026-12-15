import { useState } from 'react';
import { generateCoverImage } from '../../services/coverApi';
import { saveCover } from '../../services/bookApi';
import Button from '../../components/Button';
import BookCover from '../../components/BookCover';
import AIHeader from './CG-components/AIHeader';
import CoverCreate from './CG-components/CoverCreate';
import BookInfo from './CG-components/BookInfo';
import ModelSelect from './CG-components/ModelSelect';
import ApiKeyInput from './CG-components/ApiKeyInput';
import StyleChips from './CG-components/StyleChips';
import './CoverGenerator.css';

const PROMPT_CONTENT_MAX = 500;   // 프롬프트에는 내용 앞 500자만

// 최종 프롬프트 조립: 제목 + 작가 + 장르 + 내용 + 스타일 프롬프트
function buildPrompt({ title, author, genre, content, stylePrompt }) {
  const summary =
    content.length > PROMPT_CONTENT_MAX ? `${content.slice(0, PROMPT_CONTENT_MAX)}...` : content;

  return [
    '다음 책의 표지를 디자인해 주세요.',
    `책 제목: ${title}`,
    genre ? `장르: ${genre}` : '',
    `책 내용: ${summary}`,
    stylePrompt ? `그림 스타일: ${stylePrompt}` : '',
    '세로로 긴 책 표지 구도로 그려 주세요.',
    `표지 위쪽에 책 제목 "${title}"을(를) 크고 읽기 쉽게 넣어 주세요.`,
    '제목 글자는 그림 스타일과 분위기에 어울리는 서체와 색으로, 그림 속에 자연스럽게 녹아들게 디자인해 주세요.',
    `표지 아래쪽에는 작가 이름 "${author}"을(를) 작게 넣어 주세요.`,
    '제목과 작가 이름은 따옴표 안의 글자를 한 글자도 바꾸지 말고 정확하게 써 주세요.',
    '제목과 작가 이름 외의 다른 글자, 문장, 숫자는 넣지 마세요.',
  ]
    .filter(Boolean)
    .join('\n');
}

// 사용법 (상세 페이지에서):
// <Modal open={isOpen} title="AI 표지 생성" onClose={close}>
//   <CoverGenerator book={book} onSaved={(b) => { setBook(b); close(); }} />
// </Modal>
export default function CoverGenerator({ book, onSaved }) {
  const [form, setForm] = useState({
    title: book?.title ?? '',
    author: book?.author ?? '',
    content: book?.content ?? '',
  });
  const [quality, setQuality] = useState('low');
  const [apiKey, setApiKey] = useState('');
  const [style, setStyle] = useState(null);       // { id, label, prompt }

  const [coverUrl, setCoverUrl] = useState(null); // 생성된 표지 (Data URL)
  const [loading, setLoading] = useState(false);  // 생성 중
  const [saving, setSaving] = useState(false);    // 저장 중
  const [error, setError] = useState('');

  const handleFieldChange = (name, value) => {
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const validate = () => {
    if (!form.title.trim()) return '책 제목을 입력해 주세요.';
    if (!form.author.trim()) return '작가를 입력해 주세요.';
    if (!form.content.trim()) return '책 내용을 입력해 주세요.';
    if (!apiKey.trim()) return 'API KEY를 입력해 주세요.';
    if (!style) return '표지 스타일을 선택해 주세요.';
    return '';
  };

  // [AI 표지 생성] · [다시 생성]
  const handleGenerate = async () => {
    const message = validate();
    if (message) {
      setError(message);
      return;
    }

    setError('');
    setLoading(true);
    try {
      const prompt = buildPrompt({ ...form, genre: book?.genre, stylePrompt: style.prompt });
      const imageUrl = await generateCoverImage({ apiKey, prompt, quality });
      setCoverUrl(imageUrl);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  // [등록]: json-server에 표지 저장(PATCH) → 수정된 책 전달
  const handleRegister = async () => {
    if (!coverUrl || !book?.id) return;

    setError('');
    setSaving(true);
    try {
      const updatedBook = await saveCover(book.id, coverUrl);
      onSaved?.(updatedBook);
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="CG">
      <AIHeader />

      <div className="CG-body">
        {/* 왼쪽: 표지 미리보기 + 생성 버튼 */}
        <section className="CG-left">
          <p className="CG-preview-label">◉ 생성된 표지 미리보기</p>

          <div className="CG-preview">
            {loading ? (
              <div className="CG-preview-loading">표지 생성 중...</div>
            ) : (
              <BookCover src={coverUrl} title={form.title} size="lg" />
            )}
          </div>

          <CoverCreate
            onGenerate={handleGenerate}
            onRegenerate={handleGenerate}
            hasCover={!!coverUrl}
            loading={loading || saving}
          />
        </section>

        {/* 오른쪽: 입력칸 + 등록 */}
        <section className="CG-right">
          <BookInfo values={form} onChange={handleFieldChange} />
          <ModelSelect quality={quality} onQualityChange={setQuality} />
          <ApiKeyInput value={apiKey} onChange={setApiKey} />
          <StyleChips value={style?.id} onChange={setStyle} />

          {error && <p className="CG-error" role="alert">{error}</p>}

          <Button
            className="CG-register"
            onClick={handleRegister}
            disabled={!coverUrl || loading || saving}
          >
            {saving ? '저장 중…' : '✓ 등록'}
          </Button>
        </section>
      </div>
    </div>
  );
}