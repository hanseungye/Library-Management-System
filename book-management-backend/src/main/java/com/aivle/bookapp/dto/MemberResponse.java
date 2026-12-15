package com.aivle.bookapp.dto;

import com.aivle.bookapp.entity.Member;

import java.time.LocalDateTime;

public record MemberResponse(

        Long id,
        String email,
        String nickname,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {

    public static MemberResponse from(Member member) {

        return new MemberResponse(
                member.getId(),
                member.getEmail(),
                member.getNickname(),
                member.getCreatedAt(),
                member.getUpdatedAt()
        );
    }
}