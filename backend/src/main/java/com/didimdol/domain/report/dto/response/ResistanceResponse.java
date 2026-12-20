package com.didimdol.domain.report.dto.response;

import java.util.List;

public record ResistanceResponse(
        int count,
        List<CounselorResponseRatio> counselorResponseDistribution
) {}
