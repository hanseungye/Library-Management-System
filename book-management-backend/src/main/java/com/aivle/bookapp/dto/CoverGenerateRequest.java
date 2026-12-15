package com.aivle.bookapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CoverGenerateRequest(

        @NotBlank(message = "이미지 생성 프롬프트는 필수입니다.")
        @Size(max = 4000, message = "프롬프트는 4000자 이하여야 합니다.")
        String prompt,

        @Pattern(
                regexp = "low|medium|high|auto",
                message = "이미지 품질 설정이 올바르지 않습니다."
        )
        String quality

) {
}