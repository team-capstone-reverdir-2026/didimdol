package com.didimdol.domain.speechact.repository;

import com.didimdol.domain.speechact.entity.SpeechAct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpeechActRepository extends JpaRepository<SpeechAct, Long> {

    @Modifying
    @Query("delete from SpeechAct a where a.message.id in "
            + "(select m.id from Message m where m.session.id = :sessionId)")
    void deleteAllBySessionId(@Param("sessionId") Long sessionId);

    @Modifying
    @Query("delete from SpeechAct a where a.message.id in "
            + "(select m.id from Message m where m.session.counsel.id = :counselId)")
    void deleteAllByCounselId(@Param("counselId") Long counselId);
}
