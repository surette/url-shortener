package com.urlshortener.repository;

import com.urlshortener.entity.ClickEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClickEventRepository extends JpaRepository<ClickEvent, Integer> {
    long countByLinkId(Integer linkId);

    @Query(value = "SELECT (ce.clicked_at AT TIME ZONE 'UTC')::date AS day, COUNT(*) AS count " +
            "FROM click_events ce WHERE ce.link_id = :linkId GROUP BY day ORDER BY day DESC", nativeQuery = true)
    List<DateCountProjection> findDailyCountsForLink(@Param("linkId") Integer linkId);

    @Query(value = "SELECT (ce.clicked_at AT TIME ZONE 'UTC')::date AS day, COUNT(*) AS count " +
            "FROM click_events ce GROUP BY day ORDER BY day DESC", nativeQuery = true)
    List<DateCountProjection> findDailyCountsAll();
}
