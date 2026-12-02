package com.studydeck.repository;

import com.studydeck.dto.ModeStats;
import com.studydeck.model.StudySession;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {

    List<StudySession> findByDeckIdOrderByFinishedAtDescIdDesc(Long deckId);

    long countByDeckId(Long deckId);

    String OWNER_SCOPE = "(:email is null or o.email = :email)";

    @Query("select s from StudySession s join fetch s.deck d left join d.owner o "
            + "where " + OWNER_SCOPE + " order by s.finishedAt desc, s.id desc")
    List<StudySession> findRecent(@Param("email") String email, Pageable pageable);

    @Query("select count(s) from StudySession s join s.deck d left join d.owner o where " + OWNER_SCOPE)
    long countForOwner(@Param("email") String email);

    @Query("select new com.studydeck.dto.ModeStats(s.mode, count(s), sum(s.correctCount), sum(s.totalCount)) "
            + "from StudySession s join s.deck d left join d.owner o where " + OWNER_SCOPE + " group by s.mode")
    List<ModeStats> findModeStats(@Param("email") String email);

    @Query("select s.finishedAt from StudySession s join s.deck d left join d.owner o "
            + "where s.finishedAt >= :from and " + OWNER_SCOPE)
    List<LocalDateTime> findFinishedAtSince(@Param("from") LocalDateTime from, @Param("email") String email);
}
