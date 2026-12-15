package com.aivle.bookapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MemberUpdateRequest(

        @NotBlank(message = "닉네임을 입력해 주세요.")
        @Size(
                min = 1,
                max = 20,
                message = "닉네임은 1~20자로 입력해야 합니다."
        )
        String nickname

) {}