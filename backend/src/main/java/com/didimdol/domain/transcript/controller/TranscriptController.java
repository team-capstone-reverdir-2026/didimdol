package com.didimdol.domain.transcript.controller;

import com.didimdol.domain.transcript.dto.response.TranscriptDetailResponse;
import com.didimdol.domain.transcript.service.TranscriptService;
import com.didimdol.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transcripts")
@RequiredArgsConstructor
public class TranscriptController {

    private final TranscriptService transcriptService;

    @GetMapping("/{transcriptId}")
    public ResponseEntity<ApiResponse<TranscriptDetailResponse>> getDetail(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long transcriptId) {
        return ResponseEntity.ok(ApiResponse.success("축어록 상세 조회 성공",
                transcriptService.getDetail(memberId, transcriptId)));
    }
}
