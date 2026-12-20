package com.didimdol.domain.highlight.controller;

import com.didimdol.domain.highlight.dto.request.HighlightCreateRequest;
import com.didimdol.domain.highlight.dto.response.HighlightCreateResponse;
import com.didimdol.domain.highlight.service.HighlightService;
import com.didimdol.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HighlightController {

    private final HighlightService highlightService;

    @PostMapping("/transcripts/{transcriptId}/highlights")
    public ResponseEntity<ApiResponse<HighlightCreateResponse>> create(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long transcriptId,
            @Valid @RequestBody HighlightCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("하이라이트 생성 성공",
                        highlightService.create(memberId, transcriptId, request)));
    }

    @DeleteMapping("/highlights/{highlightId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long highlightId) {
        highlightService.delete(memberId, highlightId);
        return ResponseEntity.ok(ApiResponse.success("하이라이트 삭제 성공"));
    }
}
