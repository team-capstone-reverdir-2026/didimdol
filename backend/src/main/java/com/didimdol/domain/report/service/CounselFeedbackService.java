package com.didimdol.domain.report.service;

import com.didimdol.domain.counsel.entity.Counsel;
import com.didimdol.domain.counsel.enums.CounselStatus;
import com.didimdol.domain.counsel.repository.CounselRepository;
import com.didimdol.domain.report.dto.response.CounselFeedbackResponse;
import com.didimdol.domain.report.dto.response.FeedbackSessionResponse;
import com.didimdol.domain.report.dto.response.ReflectionQuestionRatioTrendResponse;
import com.didimdol.domain.report.dto.response.SpeakerRatioResponse;
import com.didimdol.domain.report.dto.response.SpeakerRatioTrendResponse;
import com.didimdol.domain.report.dto.response.SpeechActRatioResponse;
import com.didimdol.domain.report.dto.response.SpeechTypeTrendResponse;
import com.didimdol.domain.session.dto.response.SessionClientResponse;
import com.didimdol.domain.session.entity.CounselSession;
import com.didimdol.domain.session.repository.CounselSessionRepository;
import com.didimdol.domain.speechact.repository.SessionAnalysisRepository;
import com.didimdol.domain.speechact.service.SpeechActTaggingService;
import com.didimdol.global.exception.BusinessException;
import com.didimdol.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CounselFeedbackService {

    private final CounselRepository counselRepository;
    private final CounselSessionRepository sessionRepository;
    private final SessionAnalysisRepository analysisRepository;
    private final SpeechActTaggingService taggingService;
    private final ReportSourceReader sourceReader;
    private final ReportCalculator calculator;

    @Transactional(readOnly = true)
    public CounselFeedbackResponse getFeedback(Long memberId, Long counselId) {
        Counsel counsel = counselRepository.findById(counselId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COUNSEL_NOT_FOUND));
        if (!counsel.getMember().getId().equals(memberId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (counsel.getStatus() != CounselStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.COUNSEL_NOT_COMPLETED);
        }

        List<CounselSession> sessions = sessionRepository.findByCounselId(counselId).stream()
                .sorted(Comparator.comparingInt(CounselSession::getSessionRound))
                .toList();
        List<Long> unanalyzedIds = sessions.stream()
                .map(CounselSession::getId)
                .filter(sessionId -> !analysisRepository.existsBySessionId(sessionId))
                .toList();
        if (!unanalyzedIds.isEmpty()) {
            unanalyzedIds.forEach(taggingService::tagAsync);
            throw new BusinessException(ErrorCode.COUNSEL_ANALYZING);
        }

        long totalDuration = 0;
        List<FeedbackSessionResponse> sessionResponses = new ArrayList<>();
        List<SpeechTypeTrendResponse> speechTypeTrend = new ArrayList<>();
        List<ReflectionQuestionRatioTrendResponse> reflectionQuestionRatioTrend = new ArrayList<>();
        List<SpeakerRatioTrendResponse> speakerRatioTrend = new ArrayList<>();
        for (CounselSession session : sessions) {
            int round = session.getSessionRound();
            SpeechActRatioResponse speechActRatio =
                    calculator.speechActRatio(sourceReader.speechActTypes(session.getId()));
            SpeakerRatioResponse speakerRatio =
                    calculator.speakerRatio(sourceReader.messages(session.getId()));

            totalDuration += session.getDuration();
            sessionResponses.add(new FeedbackSessionResponse(session.getId(), round, session.getDuration()));
            speechTypeTrend.add(SpeechTypeTrendResponse.of(round, speechActRatio));
            reflectionQuestionRatioTrend.add(new ReflectionQuestionRatioTrendResponse(
                    round, speechActRatio.reflectionQuestionRatio()));
            speakerRatioTrend.add(new SpeakerRatioTrendResponse(
                    round, speakerRatio.counselorRatio(), speakerRatio.clientRatio()));
        }

        return new CounselFeedbackResponse(
                counsel.getMember().getNickname(),
                counsel.getCounselNo(),
                SessionClientResponse.from(counsel.getClient()),
                totalDuration,
                sessionResponses,
                speechTypeTrend,
                reflectionQuestionRatioTrend,
                speakerRatioTrend);
    }
}
