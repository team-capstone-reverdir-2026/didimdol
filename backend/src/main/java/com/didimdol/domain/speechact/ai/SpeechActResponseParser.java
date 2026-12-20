package com.didimdol.domain.speechact.ai;

import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.speechact.enums.SpeechActType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

@Component
public class SpeechActResponseParser {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public TaggingResult parse(String raw, List<Message> counselorTargets, List<Message> clientTargets) {
        Response response = read(raw);
        List<TaggedSegment> speechActs = new ArrayList<>();
        for (Message target : counselorTargets) {
            speechActs.addAll(toSegments(target, findSegments(response, target.getId())));
        }
        List<ResistanceSpan> resistances = new ArrayList<>();
        for (Message target : clientTargets) {
            resistances.addAll(toSpans(target, findResistanceTexts(response, target.getId())));
        }
        return new TaggingResult(speechActs, resistances);
    }

    private Response read(String raw) {
        if (raw == null) {
            throw new IllegalStateException("태깅 응답이 비어 있습니다.");
        }
        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new IllegalStateException("태깅 응답에서 JSON 을 찾지 못했습니다.");
        }
        Response response = jsonMapper.readValue(raw.substring(start, end + 1), Response.class);
        if (response.messages() == null || response.resistances() == null) {
            throw new IllegalStateException("태깅 응답에 messages 또는 resistances 가 없습니다.");
        }
        return response;
    }

    private List<Segment> findSegments(Response response, Long messageId) {
        List<Segment> segments = response.messages().stream()
                .filter(m -> messageId.equals(m.messageId()) && m.segments() != null)
                .flatMap(m -> m.segments().stream())
                .toList();
        if (segments.isEmpty()) {
            throw new IllegalStateException("태깅 결과가 없는 발언입니다. messageId=" + messageId);
        }
        return segments;
    }

    private List<String> findResistanceTexts(Response response, Long messageId) {
        return response.resistances().stream()
                .filter(r -> messageId.equals(r.messageId()) && r.texts() != null)
                .flatMap(r -> r.texts().stream())
                .toList();
    }

    private List<TaggedSegment> toSegments(Message target, List<Segment> segments) {
        List<TaggedSegment> result = new ArrayList<>();
        int cursor = 0;
        for (Segment segment : segments) {
            String text = normalize(segment.text());
            int start = locate(target, text, cursor);
            cursor = start + text.length();
            result.add(new TaggedSegment(target.getId(), toType(segment.type()), start, cursor));
        }
        return result;
    }

    private List<ResistanceSpan> toSpans(Message target, List<String> texts) {
        List<ResistanceSpan> result = new ArrayList<>();
        int cursor = 0;
        for (String value : texts) {
            String text = normalize(value);
            int start = locate(target, text, cursor);
            cursor = start + text.length();
            result.add(new ResistanceSpan(target.getId(), start, cursor));
        }
        return result;
    }

    private String normalize(String text) {
        return text == null ? "" : text.strip();
    }

    private int locate(Message target, String text, int cursor) {
        int start = text.isEmpty() ? -1 : target.getContent().indexOf(text, cursor);
        if (start < 0) {
            throw new IllegalStateException("원문에서 조각을 찾지 못했습니다. messageId=" + target.getId());
        }
        return start;
    }

    private SpeechActType toType(String value) {
        if (value == null) {
            throw new IllegalStateException("발언 유형이 없습니다.");
        }
        return SpeechActType.valueOf(value.strip().toUpperCase());
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Response(List<TaggedMessage> messages, List<Resistance> resistances) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record TaggedMessage(Long messageId, List<Segment> segments) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Segment(String text, String type) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Resistance(Long messageId, List<String> texts) {}
}
