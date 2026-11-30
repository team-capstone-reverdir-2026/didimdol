package com.didimdol.domain.speechact.repository;

import com.didimdol.domain.speechact.entity.SessionAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SessionAnalysisRepository extends JpaRepository<SessionAnalysis, Long> {

    boolean existsBySessionId(Long sessionId);

    Optional<SessionAnalysis> findBySessionId(Long sessionId);

    @Modifying
    @Query("delete from SessionAnalysis a where a.session.id in "
            + "(select s.id from CounselSession s where s.counsel.id = :counselId)")
    void deleteAllByCounselId(@Param("counselId") Long counselId);
}
