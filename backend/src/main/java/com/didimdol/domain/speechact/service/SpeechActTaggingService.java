package com.didimdol.domain.speechact.service;

import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.message.repository.MessageRepository;
import com.didimdol.domain.speechact.ai.SpeechActTagger;
import com.didimdol.domain.speechact.ai.TaggedSegment;
import com.didimdol.domain.speechact.entity.SpeechAct;
import com.didimdol.domain.speechact.repository.SpeechActRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

@Slf4j
@Service
@RequiredArgsConstructor
public class SpeechActTaggingService {

    private static final int MAX_ATTEMPTS = 2;

    private final SpeechActTagger tagger;
    private final SpeechActRepository speechActRepository;
    private final MessageRepository messageRepository;
    private final TransactionTemplate transactionTemplate;
    private final ExecutorService replyExecutor;
    private final Set<Long> running = ConcurrentHashMap.newKeySet();

    public void tagAsync(Long sessionId) {
        if (!running.add(sessionId)) {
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

    private void tagWithRetry(Long sessionId) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                if (speechActRepository.existsByMessageSessionId(sessionId)) {
                    return;
                }
                List<Message> messages = messageRepository.findBySessionIdOrderBySeqAsc(sessionId);
                List<TaggedSegment> segments = tagger.tag(messages);
                transactionTemplate.executeWithoutResult(status -> save(segments));
                log.info("발언 태깅 저장 완료 sessionId={} count={}", sessionId, segments.size());
                return;
            } catch (Exception e) {
                log.error("발언 태깅 실패 sessionId={} attempt={}/{}", sessionId, attempt, MAX_ATTEMPTS, e);
            }
        }
    }

    private void save(List<TaggedSegment> segments) {
        speechActRepository.saveAll(segments.stream()
                .map(s -> SpeechAct.builder()
                        .message(messageRepository.getReferenceById(s.messageId()))
                        .type(s.type())
                        .startIndex(s.startIndex())
                        .endIndex(s.endIndex())
                        .build())
                .toList());
    }
}
