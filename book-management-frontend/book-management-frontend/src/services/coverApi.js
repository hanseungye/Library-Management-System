const OPENAI_IMAGE_API_URL = 'https://api.openai.com/v1/images/generations';

// 모델은 고정
const MODEL = 'gpt-image-2';
const SIZE = '1024x1536';
const OUTPUT_FORMAT = 'png';

// 상태 코드별 안내 문구
function getErrorMessage(status, apiMessage) {
  if (status === 401) return 'API KEY가 올바르지 않아요. 키를 다시 확인해 주세요.';
  if (status === 403) return '이 키로는 모델을 쓸 수 없어요. OpenAI 조직 인증이 필요할 수 있어요.';
  if (status === 429) return '요청이 많거나 사용 한도를 넘었어요. 잠시 후 다시 시도해 주세요.';
  if (status === 400) return `요청 내용에 문제가 있어요. (${apiMessage || '잘못된 요청'})`;
  if (status >= 500) return 'OpenAI 서버에 문제가 있어요. 잠시 후 다시 시도해 주세요.';
  return apiMessage || `표지 생성에 실패했어요. (오류 코드 ${status})`;
}

export async function generateCoverImage({ apiKey, prompt, quality }) {
  let res;

  // 1. OpenAI에 이미지 생성 요청
  try {
    res = await fetch(OPENAI_IMAGE_API_URL, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${apiKey}`,
      },
      body: JSON.stringify({
        model: MODEL,
        prompt,
        n: 1,
        size: SIZE,
        quality,
        output_format: OUTPUT_FORMAT,
      }),
    });
  } catch {
    // 인터넷이 끊겼거나 요청 자체가 안 나간 경우
    throw new Error('네트워크 오류가 발생했어요. 인터넷 연결을 확인해 주세요.');
  }

  // 2. 응답 JSON 읽기 (형식이 이상해도 멈추지 않게)
  const data = await res.json().catch(() => null);

  // 3. 실패 응답 처리
  if (!res.ok) {
    throw new Error(getErrorMessage(res.status, data?.error?.message));
  }

  // 4. b64_json 꺼내기
  const b64Json = data?.data?.[0]?.b64_json;
  if (!b64Json) {
    throw new Error('이미지 데이터를 받지 못했어요. 다시 시도해 주세요.');
  }

  // 5. Data URL로 변환해서 돌려주기
  return `data:image/${OUTPUT_FORMAT};base64,${b64Json}`;
}