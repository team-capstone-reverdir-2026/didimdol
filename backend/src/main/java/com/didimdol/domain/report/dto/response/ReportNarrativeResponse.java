package com.didimdol.domain.report.dto.response;

public record ReportNarrativeResponse(
        String speakerRatioComment,
        String speechActComment,
        String resistanceComment,
        String timelineComment
) {}
