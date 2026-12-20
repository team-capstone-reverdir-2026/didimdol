package com.didimdol.domain.speechact.ai;

import java.util.List;

public record TaggingResult(List<TaggedSegment> speechActs, List<ResistanceSpan> resistances) {}
