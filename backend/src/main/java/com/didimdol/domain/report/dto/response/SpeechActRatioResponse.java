package com.didimdol.domain.report.dto.response;

public record SpeechActRatioResponse(
        int closedQuestion,
        int openQuestion,
        int simpleReflection,
        int complexReflection,
        int information,
        int affirmation,
        Double reflectionQuestionRatio
) {}
