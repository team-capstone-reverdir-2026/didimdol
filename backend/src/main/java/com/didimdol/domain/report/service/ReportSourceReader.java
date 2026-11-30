package com.didimdol.domain.report.service;

import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.message.repository.MessageRepository;
import com.didimdol.domain.speechact.entity.SpeechAct;
import com.didimdol.domain.speechact.enums.SpeechActType;
import com.didimdol.domain.speechact.repository.SpeechActRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ReportSourceReader {

    private final MessageRepository messageRepository;
    private final SpeechActRepository speechActRepository;

    public List<Message> messages(Long sessionId) {
        return messageRepository.findBySessionIdOrderBySeqAsc(sessionId).stream()
                .filter(message -> !message.getContent().isBlank())
                .toList();
    }

    public Map<Long, Set<SpeechActType>> speechActTypes(Long sessionId) {
        return speechActRepository.findAllBySessionId(sessionId).stream()
                .collect(Collectors.groupingBy(
                        act -> act.getMessage().getId(),
                        Collectors.mapping(SpeechAct::getType, Collectors.toSet())));
    }
}
