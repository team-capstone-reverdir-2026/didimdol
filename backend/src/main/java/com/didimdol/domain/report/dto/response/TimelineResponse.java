package com.didimdol.domain.report.dto.response;

import com.didimdol.domain.report.enums.TimelineMarkerType;

public record TimelineResponse(
        long spokenAt,
        TimelineMarkerType markerType
) {}
