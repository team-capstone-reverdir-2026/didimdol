package com.didimdol.domain.transcript.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record TranscriptDetailResponse(
        String nickname,
        int counselNo,
        int sessionRound,
        String clientName,
        Long duration,
        List<TranscriptMessageResponse> messages,
        LocalDateTime createdAt
) {}
