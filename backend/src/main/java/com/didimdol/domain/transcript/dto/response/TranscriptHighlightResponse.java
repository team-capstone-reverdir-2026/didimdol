package com.didimdol.domain.transcript.dto.response;

import com.didimdol.domain.highlight.entity.Highlight;
import com.didimdol.domain.highlight.enums.HighlightColor;

public record TranscriptHighlightResponse(
        Long highlightId,
        HighlightColor color,
        int startIndex,
        int endIndex
) {
    public static TranscriptHighlightResponse from(Highlight highlight) {
        return new TranscriptHighlightResponse(
                highlight.getId(),
                highlight.getColor(),
                highlight.getStartIndex(),
                highlight.getEndIndex());
    }
}
