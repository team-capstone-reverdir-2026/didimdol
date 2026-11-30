package com.didimdol.domain.speechact.ai;

import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.message.enums.Speaker;
import com.didimdol.domain.speechact.enums.SpeechActType;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(name = "app.ai.provider", havingValue = "fake", matchIfMissing = true)
public class FakeSpeechActTagger implements SpeechActTagger {

    @Override
    public TaggingResult tag(List<Message> messages) {
        List<TaggedSegment> speechActs = messages.stream()
                .filter(m -> m.getSpeaker() == Speaker.COUNSELOR && !m.getContent().isBlank())
                .map(m -> new TaggedSegment(m.getId(), SpeechActType.OTHER, 0, m.getContent().length()))
                .toList();
        return new TaggingResult(speechActs, List.of());
    }
}
