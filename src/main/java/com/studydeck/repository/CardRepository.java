package com.studydeck.repository;

import com.studydeck.model.Card;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findByDeckIdOrderByIdAsc(Long deckId);

    Optional<Card> findByIdAndDeckId(Long id, Long deckId);

    long countByDeckId(Long deckId);

    @Query("select c from Card c where c.deck.id = :deckId "
            + "and (lower(c.term) like :pattern escape '!' "
            + "or lower(c.definition) like :pattern escape '!') "
            + "order by c.id asc")
    List<Card> searchInDeck(@Param("deckId") Long deckId, @Param("pattern") String pattern);

    String OWNER_SCOPE = "(:email is null or o.email = :email)";

    @Query("select distinct d.id from Card c join c.deck d left join d.owner o "
            + "where c.nextReviewAt <= :now and " + OWNER_SCOPE + " order by d.id")
    List<Long> findDeckIdsWithDueCards(@Param("now") LocalDateTime now, @Param("email") String email);

    @Query("select distinct d.id from Card c join c.deck d left join d.owner o "
            + "where c.nextReviewAt is null and " + OWNER_SCOPE + " order by d.id")
    List<Long> findDeckIdsWithNewCards(@Param("email") String email);

    @EntityGraph(attributePaths = "deck")
    Optional<Card> findFirstByDeckIdAndNextReviewAtLessThanEqualOrderByNextReviewAtAscIdAsc(Long deckId, LocalDateTime now);

    @EntityGraph(attributePaths = "deck")
    Optional<Card> findFirstByDeckIdAndNextReviewAtIsNullOrderByIdAsc(Long deckId);

    @Query("select c from Card c join fetch c.deck d left join d.owner o "
            + "where c.id = :id and " + OWNER_SCOPE)
    Optional<Card> findWithDeckById(@Param("id") Long id, @Param("email") String email);

    @Query("select count(c) from Card c join c.deck d left join d.owner o "
            + "where c.nextReviewAt <= :now and " + OWNER_SCOPE)
    long countDue(@Param("now") LocalDateTime now, @Param("email") String email);

    @Query("select count(c) from Card c join c.deck d left join d.owner o "
            + "where c.nextReviewAt is null and " + OWNER_SCOPE)
    long countNew(@Param("email") String email);

    @Query("select count(c) from Card c join c.deck d left join d.owner o "
            + "where c.firstReviewedAt >= :since and " + OWNER_SCOPE)
    long countStartedSince(@Param("since") LocalDateTime since, @Param("email") String email);
}
