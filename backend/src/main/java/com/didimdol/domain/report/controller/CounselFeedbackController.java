package com.didimdol.domain.report.controller;

import com.didimdol.domain.report.dto.response.CounselFeedbackResponse;
import com.didimdol.domain.report.service.CounselFeedbackService;
import com.didimdol.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/counsels")
@RequiredArgsConstructor
public class CounselFeedbackController {

    private final CounselFeedbackService feedbackService;

    @GetMapping("/{counselId}/feedback")
    public ResponseEntity<ApiResponse<CounselFeedbackResponse>> getFeedback(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long counselId) {
        return ResponseEntity.ok(ApiResponse.success("상담 전체 피드백 조회 성공",
                feedbackService.getFeedback(memberId, counselId)));
    }
}
