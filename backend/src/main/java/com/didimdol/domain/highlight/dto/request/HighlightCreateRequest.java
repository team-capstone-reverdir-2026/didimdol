package com.didimdol.domain.highlight.dto.request;

import com.didimdol.domain.highlight.enums.HighlightColor;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record HighlightCreateRequest(
        @NotNull Long messageId,
        @NotNull HighlightColor color,
        @NotNull @Min(0) Integer startIndex,
        @NotNull @Min(1) Integer endIndex
) {}
