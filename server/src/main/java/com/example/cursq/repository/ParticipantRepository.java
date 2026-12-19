package com.example.cursq.repository;

import com.example.cursq.entity.Event;
import com.example.cursq.entity.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ParticipantRepository extends JpaRepository<Participant, Long> {

    @Query("""
            select p from Participant p
            join fetch p.user
            where p.event.id = :eventId
            order by p.id asc
            """)
    List<Participant> findByEventIdWithUser(@Param("eventId") Long eventId);

    Optional<Participant> findByEventIdAndUserId(Long eventId, Long userId);

    boolean existsByEventIdAndUserId(Long eventId, Long userId);

    long countByEventId(Long eventId);

    @Query("select p.event.id, count(p) from Participant p where p.event.id in :eventIds group by p.event.id")
    List<Object[]> countByEventIds(@Param("eventIds") List<Long> eventIds);

    @Query("""
            select p.event.id from Participant p
            where p.user.id = :userId and p.event.id in :eventIds
            """)
    List<Long> findEventIdsJoinedByUser(@Param("userId") Long userId,
                                        @Param("eventIds") List<Long> eventIds);

    @Modifying
    @Query("delete from Participant p where p.event = :event")
    void deleteByEvent(@Param("event") Event event);
}
