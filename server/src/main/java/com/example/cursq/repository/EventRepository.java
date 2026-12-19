package com.example.cursq.repository;

import com.example.cursq.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    // creator выбирается сразу вместе с событием: он нужен в ответе API,
    // а открытая сессия для ленивой загрузки отключена (open-in-view=false).
    @Query("select e from Event e join fetch e.creator order by e.dateTime asc")
    List<Event> findAllWithCreator();

    @Query("select e from Event e join fetch e.creator where e.creator.id = :creatorId order by e.dateTime asc")
    List<Event> findByCreatorIdWithCreator(@Param("creatorId") Long creatorId);

    @Query("""
            select e from Event e
            join fetch e.creator
            where e.id in (select p.event.id from Participant p where p.user.id = :userId)
            order by e.dateTime asc
            """)
    List<Event> findJoinedByUser(@Param("userId") Long userId);
}
