package com.didimdol.domain.transcript.service;

import com.didimdol.domain.counsel.entity.Counsel;
import com.didimdol.domain.highlight.repository.HighlightRepository;
import com.didimdol.domain.message.repository.MessageRepository;
import com.didimdol.domain.session.entity.CounselSession;
import com.didimdol.domain.session.enums.SessionStatus;
import com.didimdol.domain.session.repository.CounselSessionRepository;
import com.didimdol.domain.transcript.dto.response.TranscriptDetailResponse;
import com.didimdol.domain.transcript.dto.response.TranscriptHighlightResponse;
import com.didimdol.domain.transcript.dto.response.TranscriptMessageResponse;
import com.didimdol.global.exception.BusinessException;
import com.didimdol.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TranscriptService {

    private final CounselSessionRepository sessionRepository;
    private final MessageRepository messageRepository;
    private final HighlightRepository highlightRepository;

    @Transactional(readOnly = true)
    public TranscriptDetailResponse getDetail(Long memberId, Long transcriptId) {
        CounselSession session = sessionRepository.findById(transcriptId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSCRIPT_NOT_FOUND));
        Counsel counsel = session.getCounsel();
        if (!counsel.getMember().getId().equals(memberId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.TRANSCRIPT_NOT_FOUND);
        }

        return new TranscriptDetailResponse(
                counsel.getMember().getNickname(),
                counsel.getCounselNo(),
                session.getSessionRound(),
                counsel.getClient().getName(),
                session.getDuration(),
                getMessages(session.getId()),
                session.getEndAt().truncatedTo(ChronoUnit.SECONDS));
    }

    private List<TranscriptMessageResponse> getMessages(Long sessionId) {
        Map<Long, List<TranscriptHighlightResponse>> highlights = highlightRepository.findAllBySessionId(sessionId)
                .stream()
                .collect(Collectors.groupingBy(
                        highlight -> highlight.getMessage().getId(),
                        Collectors.mapping(TranscriptHighlightResponse::from, Collectors.toList())));

        return messageRepository.findBySessionIdOrderBySeqAsc(sessionId).stream()
                .filter(message -> !message.getContent().isBlank())
                .map(message -> TranscriptMessageResponse.of(
                        message, highlights.getOrDefault(message.getId(), List.of())))
                .toList();
    }
}
