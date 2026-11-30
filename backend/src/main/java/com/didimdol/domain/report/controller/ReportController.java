package com.didimdol.domain.report.controller;

import com.didimdol.domain.report.dto.response.ReportDetailResponse;
import com.didimdol.domain.report.service.ReportService;
import com.didimdol.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/{reportId}")
    public ResponseEntity<ApiResponse<ReportDetailResponse>> getDetail(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long reportId) {
        return ResponseEntity.ok(ApiResponse.success("정량 평가 리포트 상세 조회 성공",
                reportService.getDetail(memberId, reportId)));
    }
}
