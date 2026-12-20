package com.didimdol.domain.speechact.entity;

import com.didimdol.domain.session.entity.CounselSession;
import com.didimdol.global.entity.BaseCreatedEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "session_analyses")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SessionAnalysis extends BaseCreatedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false, unique = true)
    private CounselSession session;

    @Builder
    private SessionAnalysis(CounselSession session) {
        this.session = session;
    }
}
