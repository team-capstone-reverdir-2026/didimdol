package com.didimdol.domain.report.dto.response;

public record SpeakerRatioResponse(
        int counselorRatio,
        int clientRatio,
        String recommendedRatio
) {}
