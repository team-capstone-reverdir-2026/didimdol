package com.didimdol.domain.highlight.repository;

import com.didimdol.domain.highlight.entity.Highlight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HighlightRepository extends JpaRepository<Highlight, Long> {

    @Modifying
    @Query("delete from Highlight h where h.message.id in "
            + "(select m.id from Message m where m.session.counsel.id = :counselId)")
    void deleteAllByCounselId(@Param("counselId") Long counselId);
}
