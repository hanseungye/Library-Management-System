package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.CoverGenerateRequest;
import com.aivle.bookapp.dto.CoverGenerateResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class CoverService {

    private static final String BASE_URL =
            "https://api.openai.com";

    private static final String IMAGE_API_PATH =
            "/v1/images/generations";

    private static final String SIZE = "1024x1536";
    private static final String OUTPUT_FORMAT = "png";

    private final String apiKey;
    private final String model;
    private final RestClient restClient;

    public CoverService(
            @Value("${OPENAI_API_KEY:}") String apiKey,
            @Value("${OPENAI_IMAGE_MODEL:gpt-image-2}") String model
    ) {
        this.apiKey = apiKey.strip();
        this.model = model;

        // 이미지 생성 API의 응답 시간을 고려한 설정
        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofMinutes(3));

        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .requestFactory(factory)
                .build();
    }

    public CoverGenerateResponse generateCover(
            CoverGenerateRequest request
    ) {

        // 1. API Key 설정 확인
        if (apiKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI 이미지 생성 서비스가 설정되지 않았습니다."
            );
        }

        // 2. 이미지 품질 기본값 설정
        String quality = request.quality() == null
                ? "medium"
                : request.quality();

        // 3. OpenAI API 요청 데이터 구성
        Map<String, Object> requestBody = Map.of(
                "model", model,
                "prompt", request.prompt().trim(),
                "n", 1,
                "size", SIZE,
                "quality", quality,
                "output_format", OUTPUT_FORMAT
        );

        Map<String, Object> response;

        // 4. OpenAI 이미지 생성 API 호출
        try {
            response = restClient.post()
                    .uri(IMAGE_API_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .headers(headers -> headers.setBearerAuth(apiKey))
                    .body(requestBody)
                    .retrieve()
                    .body(
                            new ParameterizedTypeReference<
                                    Map<String, Object>>() {}
                    );

        } catch (RestClientResponseException e) {

            throw handleOpenAiError(
                    e.getStatusCode().value()
            );

        } catch (ResourceAccessException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "이미지 생성 서버 연결에 실패했거나 응답 시간이 초과되었습니다."
            );

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "이미지 생성 API 응답을 처리하지 못했습니다."
            );
        }

        // 5. 이미지 데이터 추출
        String base64Image = extractBase64Image(response);

        // 6. 기존 React와 호환되는 Data URL 반환
        return new CoverGenerateResponse(
                "data:image/png;base64," + base64Image
        );
    }

    private String extractBase64Image(
            Map<String, Object> response
    ) {
        if (response != null
                && response.get("data") instanceof List<?> images
                && !images.isEmpty()
                && images.get(0) instanceof Map<?, ?> image
                && image.get("b64_json") instanceof String base64
                && !base64.isBlank()) {

            return base64;
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "이미지 생성 결과에 이미지 데이터가 없습니다."
        );
    }

    private ResponseStatusException handleOpenAiError(
            int status
    ) {
        return switch (status) {

            case 400 -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "이미지 생성 요청이 올바르지 않거나 허용되지 않습니다."
            );

            case 401, 403 -> new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "이미지 생성 서비스의 인증 또는 모델 접근 권한을 확인해 주세요."
            );

            case 429 -> new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "이미지 생성 요청 한도를 초과했습니다."
            );

            default -> new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "외부 이미지 생성 서비스에서 오류가 발생했습니다."
            );
        };
    }
}