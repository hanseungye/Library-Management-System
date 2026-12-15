const COVER_API_URL = 'http://localhost:8080/api/covers';

function getErrorMessage(status, apiMessage) {
  switch (status) {
    case 400:
      return apiMessage || '요청 데이터가 올바르지 않습니다.';
    case 401:
      return '로그인이 필요합니다.';
    case 403:
      return '요청 권한이 없습니다.';
    case 404:
      return 'AI 표지 생성 API를 찾을 수 없습니다.';
    case 429:
      return '요청 한도를 초과했습니다.';
    default:
      return apiMessage || `이미지 생성 실패 (${status})`;
  }
}

export async function generateCoverImage({ prompt, quality }) {
  let res;

  try {
    res = await fetch(COVER_API_URL, {
      method: 'POST',
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        prompt,
        quality,
      }),
    });
  } catch {
    throw new Error('백엔드 서버 연결을 확인해 주세요.');
  }

  const data = await res.json().catch(() => null);

  if (!res.ok) {
    throw new Error(
      getErrorMessage(res.status, data?.message)
    );
  }

  if (!data?.imageUrl) {
    throw new Error('이미지 데이터가 없습니다.');
  }

  return data.imageUrl;
}