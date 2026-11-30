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

    public List<TaggedSegment> parse(String raw, List<Message> targets) {
        Response response = read(raw);
        List<TaggedSegment> result = new ArrayList<>();
        for (Message target : targets) {
            result.addAll(toSegments(target, findSegments(response, target.getId())));
        }
        return result;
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
        if (response.messages() == null) {
            throw new IllegalStateException("태깅 응답에 messages 가 없습니다.");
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

    private List<TaggedSegment> toSegments(Message target, List<Segment> segments) {
        List<TaggedSegment> result = new ArrayList<>();
        int cursor = 0;
        for (Segment segment : segments) {
            String text = segment.text() == null ? "" : segment.text().strip();
            int start = text.isEmpty() ? -1 : target.getContent().indexOf(text, cursor);
            if (start < 0) {
                throw new IllegalStateException("원문에서 조각을 찾지 못했습니다. messageId=" + target.getId());
            }
            cursor = start + text.length();
            result.add(new TaggedSegment(target.getId(), toType(segment.type()), start, cursor));
        }
        return result;
    }

    private SpeechActType toType(String value) {
        if (value == null) {
            throw new IllegalStateException("발언 유형이 없습니다.");
        }
        return SpeechActType.valueOf(value.strip().toUpperCase());
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Response(List<TaggedMessage> messages) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record TaggedMessage(Long messageId, List<Segment> segments) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Segment(String text, String type) {}
}
