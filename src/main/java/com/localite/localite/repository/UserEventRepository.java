package com.localite.localite.repository;

import com.localite.localite.entity.RoleOnEvent;
import com.localite.localite.entity.UserEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserEventRepository extends JpaRepository<UserEvent, Long> {

    boolean existsByUserIdAndEventId(Long userId, Long eventId);

    boolean existsByUserIdAndEventIdAndRoleOnEvent(Long userId, Long eventId, RoleOnEvent roleOnEvent);

    List<UserEvent> findByEventIdAndRoleOnEvent(Long eventId, RoleOnEvent roleOnEvent);

    List<UserEvent> findByEventIdAndRoleOnEventAndApprovedFalse(Long eventId, RoleOnEvent roleOnEvent);

    List<UserEvent> findByUserIdAndRoleOnEvent(Long userId, RoleOnEvent roleOnEvent);

    Optional<UserEvent> findByUserIdAndEventId(Long userId, Long eventId);

    Optional<UserEvent> findByUserIdAndEventIdAndRoleOnEvent(Long userId, Long eventId, RoleOnEvent roleOnEvent);

    void deleteByUserIdAndEventIdAndRoleOnEvent(Long userId, Long eventId, RoleOnEvent roleOnEvent);

    void deleteByEventId(Long eventId);

    void deleteByUserIdAndEventId(Long userId, Long eventId);
}