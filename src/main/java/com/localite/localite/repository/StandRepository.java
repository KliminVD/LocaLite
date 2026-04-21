package com.localite.localite.repository;

import com.localite.localite.entity.Stand;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StandRepository extends JpaRepository<Stand, Long> {

    Optional<Stand> findByUserEventId(Long userEventId);

    // Найти стенд по пользователю и мероприятию
    Optional<Stand> findByUserEvent_UserIdAndUserEvent_EventId(Long userId, Long eventId);

    void deleteByUserEventId(Long id);
}