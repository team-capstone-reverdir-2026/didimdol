package com.didimdol.domain.speechact.ai;

import com.didimdol.domain.speechact.enums.SpeechActType;

public record TaggedSegment(Long messageId, SpeechActType type, int startIndex, int endIndex) {}
