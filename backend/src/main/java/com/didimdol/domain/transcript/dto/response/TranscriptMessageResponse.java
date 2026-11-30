package com.didimdol.domain.transcript.dto.response;

import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.message.enums.NotableCue;
import com.didimdol.domain.message.enums.Speaker;

import java.util.List;

public record TranscriptMessageResponse(
        Long messageId,
        Speaker speaker,
        long spokenAt,
        NotableCue notableCue,
        String content,
        List<TranscriptHighlightResponse> highlights
) {
    public static TranscriptMessageResponse of(Message message, List<TranscriptHighlightResponse> highlights) {
        return new TranscriptMessageResponse(
                message.getId(),
                message.getSpeaker(),
                message.getSpokenAt(),
                message.getNotableCue(),
                message.getContent(),
                highlights);
    }
}
