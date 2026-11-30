package com.didimdol.domain.speechact.entity;

import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.speechact.enums.SpeechActType;
import com.didimdol.global.entity.BaseCreatedEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "speech_acts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SpeechAct extends BaseCreatedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "message_id", nullable = false)
    private Message message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SpeechActType type;

    @Column(nullable = false)
    private int startIndex;

    @Column(nullable = false)
    private int endIndex;

    @Builder
    private SpeechAct(Message message, SpeechActType type, int startIndex, int endIndex) {
        this.message = message;
        this.type = type;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
    }
}
