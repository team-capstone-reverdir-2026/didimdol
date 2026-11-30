package com.didimdol.domain.report.service;

import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.report.dto.response.CounselorResponseRatio;
import com.didimdol.domain.report.dto.response.ReportNarrativeResponse;
import com.didimdol.domain.report.dto.response.ResistanceResponse;
import com.didimdol.domain.report.dto.response.SpeakerRatioResponse;
import com.didimdol.domain.report.dto.response.SpeechActRatioResponse;
import com.didimdol.domain.report.dto.response.TimelineResponse;
import com.didimdol.domain.report.enums.ResistanceResponseType;
import com.didimdol.domain.report.enums.TimelineMarkerType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
public class ReportNarrator {

    private static final List<String> PHASES = List.of("초반", "중반", "후반");

    public ReportNarrativeResponse narrate(List<Message> messages, SpeakerRatioResponse speakerRatio,
                                           SpeechActRatioResponse speechActRatio, ResistanceResponse resistance,
                                           Map<ResistanceResponseType, Long> responseCounts,
                                           List<TimelineResponse> timeline) {
        return new ReportNarrativeResponse(
                speakerRatioComment(speakerRatio),
                speechActComment(speechActRatio),
                resistanceComment(resistance, responseCounts),
                timelineComment(messages, timeline));
    }

    private String speakerRatioComment(SpeakerRatioResponse ratio) {
        return "글자 수 기준 상담자와 내담자의 발화 비율은 %d:%d입니다."
                .formatted(ratio.counselorRatio(), ratio.clientRatio());
    }

    private String speechActComment(SpeechActRatioResponse ratio) {
        int reflection = ratio.simpleReflection() + ratio.complexReflection();
        int question = ratio.openQuestion() + ratio.closedQuestion();
        if (reflection + question + ratio.information() + ratio.affirmation() == 0) {
            return "6개 유형에 해당하는 상담자 발언이 없습니다.";
        }
        return "6개 유형에 해당하는 상담자 발언 중 반영은 %d%%, 질문은 %d%%입니다."
                .formatted(reflection, question);
    }

    private String resistanceComment(ResistanceResponse resistance,
                                     Map<ResistanceResponseType, Long> responseCounts) {
        if (resistance.count() == 0) {
            return "저항 발화는 없었습니다.";
        }
        long top = responseCounts.values().stream().mapToLong(Long::longValue).max().orElse(0);
        if (top == 0) {
            return "저항 발화는 총 %d회였고, 이어진 상담자 대응은 없었습니다.".formatted(resistance.count());
        }
        List<CounselorResponseRatio> leaders = resistance.counselorResponseDistribution().stream()
                .filter(response -> responseCounts.get(response.responseType()) == top)
                .toList();
        if (leaders.size() == 1) {
            return "저항 발화는 총 %d회였고, 이후 가장 많은 대응 유형은 %s(%d%%)입니다."
                    .formatted(resistance.count(), label(leaders.get(0).responseType()), leaders.get(0).ratio());
        }
        String names = leaders.stream()
                .map(response -> label(response.responseType()))
                .collect(Collectors.joining(", "));
        return "저항 발화는 총 %d회였고, 이후 %s 대응이 같은 횟수로 가장 많았습니다."
                .formatted(resistance.count(), names);
    }

    private String timelineComment(List<Message> messages, List<TimelineResponse> timeline) {
        if (timeline.isEmpty()) {
            return "타임라인에 표시할 발언이 없습니다.";
        }
        long end = messages.stream().mapToLong(Message::getSpokenAt).max().orElse(0) + 1;
        String phases = IntStream.range(0, PHASES.size())
                .mapToObj(phase -> PHASES.get(phase) + " " + topMarkers(timeline.stream()
                        .filter(marker -> marker.spokenAt() * PHASES.size() / end == phase)
                        .toList()))
                .collect(Collectors.joining(" / "));
        return "상담을 세 구간으로 나눴을 때 가장 많이 나온 표시는 %s입니다.".formatted(phases);
    }

    private String topMarkers(List<TimelineResponse> markers) {
        if (markers.isEmpty()) {
            return "없음";
        }
        Map<TimelineMarkerType, Long> counts = markers.stream()
                .collect(Collectors.groupingBy(TimelineResponse::markerType,
                        () -> new EnumMap<>(TimelineMarkerType.class), Collectors.counting()));
        long top = counts.values().stream().mapToLong(Long::longValue).max().orElse(0);
        return counts.entrySet().stream()
                .filter(entry -> entry.getValue() == top)
                .map(entry -> label(entry.getKey()))
                .collect(Collectors.joining(", "));
    }

    private String label(ResistanceResponseType type) {
        return switch (type) {
            case REFLECTION -> "반영";
            case QUESTION -> "질문";
            case INFORMATION -> "정보 제공";
            case AFFIRMATION -> "인정";
            case OTHER -> "기타";
        };
    }

    private String label(TimelineMarkerType type) {
        return switch (type) {
            case QUESTION -> "질문";
            case REFLECTION -> "반영";
            case INFORMATION -> "정보 제공";
            case SILENCE -> "침묵";
        };
    }
}
