package com.didimdol.domain.report.dto.response;

import com.didimdol.domain.report.enums.ResistanceResponseType;

public record CounselorResponseRatio(
        ResistanceResponseType responseType,
        int ratio
) {}
