package com.didimdol.domain.report.service;

import com.didimdol.domain.counsel.entity.Counsel;
import com.didimdol.domain.highlight.enums.HighlightColor;
import com.didimdol.domain.highlight.repository.HighlightRepository;
import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.message.repository.MessageRepository;
import com.didimdol.domain.report.dto.response.ReportDetailResponse;
import com.didimdol.domain.report.dto.response.ResistanceResponse;
import com.didimdol.domain.report.dto.response.SpeakerRatioResponse;
import com.didimdol.domain.report.dto.response.SpeechActRatioResponse;
import com.didimdol.domain.report.dto.response.TimelineResponse;
import com.didimdol.domain.session.entity.CounselSession;
import com.didimdol.domain.session.enums.SessionStatus;
import com.didimdol.domain.session.repository.CounselSessionRepository;
import com.didimdol.domain.speechact.entity.SessionAnalysis;
import com.didimdol.domain.speechact.entity.SpeechAct;
import com.didimdol.domain.speechact.enums.SpeechActType;
import com.didimdol.domain.speechact.repository.SessionAnalysisRepository;
import com.didimdol.domain.speechact.repository.SpeechActRepository;
import com.didimdol.global.exception.BusinessException;
import com.didimdol.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final CounselSessionRepository sessionRepository;
    private final SessionAnalysisRepository analysisRepository;
    private final MessageRepository messageRepository;
    private final SpeechActRepository speechActRepository;
    private final HighlightRepository highlightRepository;
    private final ReportCalculator calculator;
    private final ReportNarrator narrator;

    @Transactional(readOnly = true)
    public ReportDetailResponse getDetail(Long memberId, Long reportId) {
        CounselSession session = sessionRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REPORT_NOT_FOUND));
        Counsel counsel = session.getCounsel();
        if (!counsel.getMember().getId().equals(memberId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.REPORT_NOT_FOUND);
        }
        SessionAnalysis analysis = analysisRepository.findBySessionId(session.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.REPORT_NOT_FOUND));

        List<Message> messages = messageRepository.findBySessionIdOrderBySeqAsc(session.getId()).stream()
                .filter(message -> !message.getContent().isBlank())
                .toList();
        Map<Long, Set<SpeechActType>> types = speechActRepository.findAllBySessionId(session.getId()).stream()
                .collect(Collectors.groupingBy(
                        act -> act.getMessage().getId(),
                        Collectors.mapping(SpeechAct::getType, Collectors.toSet())));
        Set<Long> resistantMessageIds = highlightRepository.findAllBySessionId(session.getId()).stream()
                .filter(highlight -> highlight.getColor() == HighlightColor.RED)
                .map(highlight -> highlight.getMessage().getId())
                .collect(Collectors.toSet());

        SpeakerRatioResponse speakerRatio = calculator.speakerRatio(messages);
        SpeechActRatioResponse speechActRatio = calculator.speechActRatio(types);
        ResistanceResponse resistance = calculator.resistance(messages, types, resistantMessageIds);
        List<TimelineResponse> timeline = calculator.timeline(messages, types);

        return new ReportDetailResponse(
                counsel.getMember().getNickname(),
                counsel.getCounselNo(),
                session.getSessionRound(),
                counsel.getClient().getName(),
                session.getDuration(),
                speakerRatio,
                speechActRatio,
                resistance,
                timeline,
                narrator.narrate(messages, speakerRatio, speechActRatio, resistance,
                        calculator.responseCounts(messages, types, resistantMessageIds), timeline),
                analysis.getCreatedAt().truncatedTo(ChronoUnit.SECONDS));
    }
}
