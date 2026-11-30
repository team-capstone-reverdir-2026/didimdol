package com.didimdol.domain.report.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record ReportDetailResponse(
        String nickname,
        int counselNo,
        int sessionRound,
        String clientName,
        Long duration,
        SpeakerRatioResponse speakerRatio,
        SpeechActRatioResponse speechActRatio,
        ResistanceResponse resistance,
        List<TimelineResponse> timeline,
        ReportNarrativeResponse aiNarrative,
        LocalDateTime createdAt
) {}
