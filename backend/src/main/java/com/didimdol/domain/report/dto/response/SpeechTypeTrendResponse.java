package com.didimdol.domain.report.dto.response;

public record SpeechTypeTrendResponse(
        int sessionRound,
        int closedQuestion,
        int openQuestion,
        int simpleReflection,
        int complexReflection,
        int information,
        int affirmation
) {

    public static SpeechTypeTrendResponse of(int sessionRound, SpeechActRatioResponse ratio) {
        return new SpeechTypeTrendResponse(
                sessionRound,
                ratio.closedQuestion(),
                ratio.openQuestion(),
                ratio.simpleReflection(),
                ratio.complexReflection(),
                ratio.information(),
                ratio.affirmation());
    }
}
