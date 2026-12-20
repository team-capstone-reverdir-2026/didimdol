package com.didimdol.domain.speechact.service;

import com.didimdol.domain.highlight.entity.Highlight;
import com.didimdol.domain.highlight.enums.HighlightColor;
import com.didimdol.domain.highlight.repository.HighlightRepository;
import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.message.repository.MessageRepository;
import com.didimdol.domain.session.repository.CounselSessionRepository;
import com.didimdol.domain.speechact.ai.SpeechActTagger;
import com.didimdol.domain.speechact.ai.TaggingResult;
import com.didimdol.domain.speechact.entity.SessionAnalysis;
import com.didimdol.domain.speechact.entity.SpeechAct;
import com.didimdol.domain.speechact.repository.SessionAnalysisRepository;
import com.didimdol.domain.speechact.repository.SpeechActRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

@Slf4j
@Service
@RequiredArgsConstructor
public class SpeechActTaggingService {

    private static final int MAX_ATTEMPTS = 2;
    private static final Duration RETRY_INTERVAL = Duration.ofMinutes(5);

    private final SpeechActTagger tagger;
    private final SpeechActRepository speechActRepository;
    private final SessionAnalysisRepository analysisRepository;
    private final HighlightRepository highlightRepository;
    private final MessageRepository messageRepository;
    private final CounselSessionRepository sessionRepository;
    private final TransactionTemplate transactionTemplate;
    private final ExecutorService replyExecutor;
    private final Set<Long> running = ConcurrentHashMap.newKeySet();
    private final Map<Long, Instant> failedAt = new ConcurrentHashMap<>();

    public void tagAsync(Long sessionId) {
        if (isCoolingDown(sessionId) || !running.add(sessionId)) {
            return;
        }
        replyExecutor.submit(() -> {
            try {
                tagWithRetry(sessionId);
            } finally {
                running.remove(sessionId);
            }
        });
    }

    private boolean isCoolingDown(Long sessionId) {
        Instant last = failedAt.get(sessionId);
        return last != null && Instant.now().isBefore(last.plus(RETRY_INTERVAL));
    }

    private void tagWithRetry(Long sessionId) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                if (analysisRepository.existsBySessionId(sessionId)) {
                    return;
                }
                List<Message> messages = messageRepository.findBySessionIdOrderBySeqAsc(sessionId);
                TaggingResult result = tagger.tag(messages);
                transactionTemplate.executeWithoutResult(status -> save(sessionId, result));
                failedAt.remove(sessionId);
                log.info("발언 태깅 저장 완료 sessionId={} count={} resistance={}",
                        sessionId, result.speechActs().size(), result.resistances().size());
                return;
            } catch (Exception e) {
                log.error("발언 태깅 실패 sessionId={} attempt={}/{}", sessionId, attempt, MAX_ATTEMPTS, e);
            }
        }
        failedAt.put(sessionId, Instant.now());
    }

    private void save(Long sessionId, TaggingResult result) {
        speechActRepository.deleteAllBySessionId(sessionId);
        highlightRepository.deleteAllBySessionIdAndColor(sessionId, HighlightColor.RED);
        speechActRepository.saveAll(result.speechActs().stream()
                .map(s -> SpeechAct.builder()
                        .message(messageRepository.getReferenceById(s.messageId()))
                        .type(s.type())
                        .startIndex(s.startIndex())
                        .endIndex(s.endIndex())
                        .build())
                .toList());
        highlightRepository.saveAll(result.resistances().stream()
                .map(r -> Highlight.builder()
                        .message(messageRepository.getReferenceById(r.messageId()))
                        .color(HighlightColor.RED)
                        .startIndex(r.startIndex())
                        .endIndex(r.endIndex())
                        .build())
                .toList());
        analysisRepository.save(SessionAnalysis.builder()
                .session(sessionRepository.getReferenceById(sessionId))
                .build());
    }
}
