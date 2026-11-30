package com.didimdol.domain.report.dto.response;

import com.didimdol.domain.session.dto.response.SessionClientResponse;

import java.util.List;

public record CounselFeedbackResponse(
        String nickname,
        int counselNo,
        SessionClientResponse client,
        long totalDuration,
        List<FeedbackSessionResponse> sessions,
        List<SpeechTypeTrendResponse> speechTypeTrend,
        List<ReflectionQuestionRatioTrendResponse> reflectionQuestionRatioTrend,
        List<SpeakerRatioTrendResponse> speakerRatioTrend
) {}
