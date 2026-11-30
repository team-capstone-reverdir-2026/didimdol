package com.didimdol.domain.highlight.repository;

import com.didimdol.domain.highlight.entity.Highlight;
import com.didimdol.domain.highlight.enums.HighlightColor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HighlightRepository extends JpaRepository<Highlight, Long> {

    @Query("select h from Highlight h where h.message.session.id = :sessionId order by h.startIndex, h.id")
    List<Highlight> findAllBySessionId(@Param("sessionId") Long sessionId);

    @Modifying
    @Query("delete from Highlight h where h.color = :color and h.message.id in "
            + "(select m.id from Message m where m.session.id = :sessionId)")
    void deleteAllBySessionIdAndColor(@Param("sessionId") Long sessionId, @Param("color") HighlightColor color);

    @Modifying
    @Query("delete from Highlight h where h.message.id in "
            + "(select m.id from Message m where m.session.counsel.id = :counselId)")
    void deleteAllByCounselId(@Param("counselId") Long counselId);
}
