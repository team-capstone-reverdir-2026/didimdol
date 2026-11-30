package com.didimdol.domain.transcript.dto.response;

import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.message.enums.NotableCue;
import com.didimdol.domain.message.enums.Speaker;
import com.didimdol.domain.highlight.enums.HighlightColor;
import com.didimdol.domain.transcript.service.NotableCueResolver;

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
        boolean resistant = highlights.stream()
                .anyMatch(highlight -> highlight.color() == HighlightColor.RED);
        return new TranscriptMessageResponse(
                message.getId(),
                message.getSpeaker(),
                message.getSpokenAt(),
                NotableCueResolver.resolve(message, resistant),
                message.getContent(),
                highlights);
    }
}
