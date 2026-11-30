package com.didimdol.domain.speechact.ai;

import com.didimdol.domain.message.entity.Message;

import java.util.List;

public interface SpeechActTagger {
    TaggingResult tag(List<Message> messages);
}
