package com.aivle.bookapp.controller;

import com.aivle.bookapp.dto.CoverGenerateRequest;
import com.aivle.bookapp.dto.CoverGenerateResponse;
import com.aivle.bookapp.service.CoverService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/covers")
@RequiredArgsConstructor
public class CoverController {

    private final CoverService coverService;

    @PostMapping
    public ResponseEntity<CoverGenerateResponse> generateCover(
            @Valid @RequestBody CoverGenerateRequest request
    ) {

        CoverGenerateResponse response =
                coverService.generateCover(request);

        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleCoverException(
            ResponseStatusException e
    ) {

        return ResponseEntity
                .status(e.getStatusCode())
                .body(Map.of(
                        "status", e.getStatusCode().value(),
                        "message", e.getReason() == null
                                ? "이미지 생성 중 오류가 발생했습니다."
                                : e.getReason()
                ));
    }
}