package com.didimdol.domain.report.service;

import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.message.enums.Speaker;
import com.didimdol.domain.report.dto.response.CounselorResponseRatio;
import com.didimdol.domain.report.dto.response.ResistanceResponse;
import com.didimdol.domain.report.dto.response.SpeakerRatioResponse;
import com.didimdol.domain.report.dto.response.SpeechActRatioResponse;
import com.didimdol.domain.report.dto.response.TimelineResponse;
import com.didimdol.domain.report.enums.ResistanceResponseType;
import com.didimdol.domain.report.enums.TimelineMarkerType;
import com.didimdol.domain.speechact.enums.SpeechActType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Component
public class ReportCalculator {

    private static final String RECOMMENDED_SPEAKER_RATIO = "4:6";
    private static final String SILENCE_DIRECTION = "(침묵";
    private static final Pattern PARENTHESIS = Pattern.compile("\\([^()]*\\)");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    public SpeakerRatioResponse speakerRatio(List<Message> messages) {
        long counselor = 0;
        long client = 0;
        for (Message message : messages) {
            if (message.getSpeaker() == Speaker.COUNSELOR) {
                counselor += countCharacters(message.getContent());
            } else {
                client += countCharacters(PARENTHESIS.matcher(message.getContent()).replaceAll(""));
            }
        }
        int[] ratios = Percentages.of(counselor, client);
        return new SpeakerRatioResponse(ratios[0], ratios[1], RECOMMENDED_SPEAKER_RATIO);
    }

    public SpeechActRatioResponse speechActRatio(Map<Long, Set<SpeechActType>> types) {
        Map<SpeechActType, Long> counts = new EnumMap<>(SpeechActType.class);
        types.values().forEach(set -> set.forEach(type -> counts.merge(type, 1L, Long::sum)));

        long closed = counts.getOrDefault(SpeechActType.CLOSED_QUESTION, 0L);
        long open = counts.getOrDefault(SpeechActType.OPEN_QUESTION, 0L);
        long simple = counts.getOrDefault(SpeechActType.SIMPLE_REFLECTION, 0L);
        long complex = counts.getOrDefault(SpeechActType.COMPLEX_REFLECTION, 0L);
        long information = counts.getOrDefault(SpeechActType.INFORMATION, 0L);
        long affirmation = counts.getOrDefault(SpeechActType.AFFIRMATION, 0L);

        int[] ratios = Percentages.of(closed, open, simple, complex, information, affirmation);
        long questions = closed + open;
        Double reflectionQuestionRatio = questions == 0
                ? null
                : Math.round((simple + complex) * 10.0 / questions) / 10.0;

        return new SpeechActRatioResponse(ratios[0], ratios[1], ratios[2], ratios[3], ratios[4], ratios[5],
                reflectionQuestionRatio);
    }

    public ResistanceResponse resistance(List<Message> messages, Map<Long, Set<SpeechActType>> types,
                                         Set<Long> resistantMessageIds) {
        int count = (int) messages.stream()
                .filter(message -> isResistant(message, resistantMessageIds))
                .count();
        Map<ResistanceResponseType, Long> counts = responseCounts(messages, types, resistantMessageIds);
        int[] ratios = Percentages.of(counts.values().stream().mapToLong(Long::longValue).toArray());
        List<CounselorResponseRatio> distribution = Arrays.stream(ResistanceResponseType.values())
                .map(type -> new CounselorResponseRatio(type, ratios[type.ordinal()]))
                .toList();
        return new ResistanceResponse(count, distribution);
    }

    public Map<ResistanceResponseType, Long> responseCounts(List<Message> messages,
                                                            Map<Long, Set<SpeechActType>> types,
                                                            Set<Long> resistantMessageIds) {
        Map<ResistanceResponseType, Long> counts = new EnumMap<>(ResistanceResponseType.class);
        for (ResistanceResponseType type : ResistanceResponseType.values()) {
            counts.put(type, 0L);
        }
        for (int i = 0; i < messages.size(); i++) {
            if (!isResistant(messages.get(i), resistantMessageIds)) {
                continue;
            }
            messages.subList(i + 1, messages.size()).stream()
                    .filter(next -> next.getSpeaker() == Speaker.COUNSELOR)
                    .findFirst()
                    .ifPresent(next -> toResponseTypes(types.getOrDefault(next.getId(), Set.of()))
                            .forEach(type -> counts.merge(type, 1L, Long::sum)));
        }
        return counts;
    }

    public List<TimelineResponse> timeline(List<Message> messages, Map<Long, Set<SpeechActType>> types) {
        List<TimelineResponse> timeline = new ArrayList<>();
        for (Message message : messages) {
            toMarkers(message, types.getOrDefault(message.getId(), Set.of()))
                    .forEach(marker -> timeline.add(new TimelineResponse(message.getSpokenAt(), marker)));
        }
        return timeline;
    }

    private boolean isResistant(Message message, Set<Long> resistantMessageIds) {
        return message.getSpeaker() == Speaker.CLIENT && resistantMessageIds.contains(message.getId());
    }

    private long countCharacters(String content) {
        String compact = WHITESPACE.matcher(content).replaceAll("");
        return compact.codePointCount(0, compact.length());
    }

    private Set<ResistanceResponseType> toResponseTypes(Set<SpeechActType> types) {
        Set<ResistanceResponseType> result = EnumSet.noneOf(ResistanceResponseType.class);
        for (SpeechActType type : types) {
            switch (type) {
                case OPEN_QUESTION, CLOSED_QUESTION -> result.add(ResistanceResponseType.QUESTION);
                case SIMPLE_REFLECTION, COMPLEX_REFLECTION -> result.add(ResistanceResponseType.REFLECTION);
                case INFORMATION -> result.add(ResistanceResponseType.INFORMATION);
                case AFFIRMATION -> result.add(ResistanceResponseType.AFFIRMATION);
                case OTHER -> { }
            }
        }
        if (result.isEmpty()) {
            result.add(ResistanceResponseType.OTHER);
        }
        return result;
    }

    private Set<TimelineMarkerType> toMarkers(Message message, Set<SpeechActType> types) {
        Set<TimelineMarkerType> markers = EnumSet.noneOf(TimelineMarkerType.class);
        if (message.getSpeaker() == Speaker.CLIENT) {
            if (message.getContent().contains(SILENCE_DIRECTION)) {
                markers.add(TimelineMarkerType.SILENCE);
            }
            return markers;
        }
        for (SpeechActType type : types) {
            switch (type) {
                case OPEN_QUESTION, CLOSED_QUESTION -> markers.add(TimelineMarkerType.QUESTION);
                case SIMPLE_REFLECTION, COMPLEX_REFLECTION -> markers.add(TimelineMarkerType.REFLECTION);
                case INFORMATION -> markers.add(TimelineMarkerType.INFORMATION);
                case AFFIRMATION, OTHER -> { }
            }
        }
        return markers;
    }
}
