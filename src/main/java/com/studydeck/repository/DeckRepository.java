package com.studydeck.repository;

import com.studydeck.dto.DeckApiResponse;
import com.studydeck.dto.DeckProgress;
import com.studydeck.dto.DeckSummary;
import com.studydeck.model.Deck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeckRepository extends JpaRepository<Deck, Long> {

    List<Deck> findAllByOrderByCreatedAtDesc();

    List<Deck> findAllByOwnerEmailOrderByCreatedAtDesc(String email);

    Optional<Deck> findByIdAndOwnerEmail(Long id, String email);

    Optional<Deck> findByIdAndPublicDeckTrue(Long id);

    default List<DeckSummary> findAllSummaries() {
        return findAllSummaries(null);
    }

    @Query("select new com.studydeck.dto.DeckSummary(d.id, d.title, d.description, count(c)) "
            + "from Deck d left join d.cards c left join d.owner o "
            + "where (:email is null or o.email = :email) "
            + "group by d.id, d.title, d.description, d.createdAt "
            + "order by d.createdAt desc, d.id desc")
    List<DeckSummary> findAllSummaries(@Param("email") String email);

    @Query("select new com.studydeck.dto.DeckSummary(d.id, d.title, d.description, count(c)) "
            + "from Deck d left join d.cards c "
            + "where d.publicDeck = true "
            + "group by d.id, d.title, d.description, d.createdAt "
            + "order by d.createdAt desc, d.id desc")
    List<DeckSummary> findPublicSummaries();

    @Query("select new com.studydeck.dto.DeckApiResponse(d.id, d.title, d.description, count(c), d.examDate, d.publicDeck) "
            + "from Deck d left join d.cards c left join d.owner o "
            + "where o.email = :email "
            + "group by d.id, d.title, d.description, d.examDate, d.publicDeck, d.createdAt "
            + "order by d.createdAt desc, d.id desc")
    List<DeckApiResponse> findApiSummaries(@Param("email") String email);

    @Query("select new com.studydeck.dto.DeckProgress(d.id, d.title, count(c), "
            + "sum(case when c.intervalDays > 0 then 1L else 0L end)) "
            + "from Deck d left join d.cards c left join d.owner o "
            + "where (:email is null or o.email = :email) "
            + "group by d.id, d.title, d.createdAt "
            + "order by d.createdAt desc, d.id desc")
    List<DeckProgress> findAllProgress(@Param("email") String email);
}
