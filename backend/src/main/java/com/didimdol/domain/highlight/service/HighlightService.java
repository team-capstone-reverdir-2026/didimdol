package com.didimdol.domain.highlight.service;

import com.didimdol.domain.highlight.dto.request.HighlightCreateRequest;
import com.didimdol.domain.highlight.dto.response.HighlightCreateResponse;
import com.didimdol.domain.highlight.entity.Highlight;
import com.didimdol.domain.highlight.enums.HighlightColor;
import com.didimdol.domain.highlight.repository.HighlightRepository;
import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.message.enums.Speaker;
import com.didimdol.domain.message.repository.MessageRepository;
import com.didimdol.global.exception.BusinessException;
import com.didimdol.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HighlightService {

    private final HighlightRepository highlightRepository;
    private final MessageRepository messageRepository;

    @Transactional
    public HighlightCreateResponse create(Long memberId, Long transcriptId, HighlightCreateRequest request) {
        Message message = messageRepository.findByIdAndSessionId(request.messageId(), transcriptId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MESSAGE_NOT_FOUND));
        validateOwner(memberId, message);
        validateSpeaker(message);
        validateColor(request.color());
        validateRange(request.startIndex(), request.endIndex(), message.getContent());

        Highlight highlight = highlightRepository.save(Highlight.builder()
                .message(message)
                .color(request.color())
                .startIndex(request.startIndex())
                .endIndex(request.endIndex())
                .build());

        return new HighlightCreateResponse(highlight.getId());
    }

    @Transactional
    public void delete(Long memberId, Long highlightId) {
        Highlight highlight = highlightRepository.findById(highlightId)
                .orElseThrow(() -> new BusinessException(ErrorCode.HIGHLIGHT_NOT_FOUND));
        validateOwner(memberId, highlight.getMessage());
        if (highlight.getColor() == HighlightColor.RED) {
            throw new BusinessException(ErrorCode.AI_HIGHLIGHT_NOT_DELETABLE);
        }
        highlightRepository.delete(highlight);
    }

    private void validateOwner(Long memberId, Message message) {
        if (!message.getSession().getCounsel().getMember().getId().equals(memberId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    private void validateSpeaker(Message message) {
        if (message.getSpeaker() != Speaker.COUNSELOR) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST);
        }
    }

    private void validateColor(HighlightColor color) {
        if (color == HighlightColor.RED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST);
        }
    }

    private void validateRange(int startIndex, int endIndex, String content) {
        if (startIndex >= endIndex || endIndex > content.length()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST);
        }
    }
}
