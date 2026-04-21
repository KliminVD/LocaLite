package com.localite.localite.service;

import com.localite.localite.dto.ExponentApplicationDto;
import com.localite.localite.dto.VisitorRegistrationDto;
import com.localite.localite.entity.Event;
import com.localite.localite.entity.RoleOnEvent;
import com.localite.localite.entity.User;
import com.localite.localite.entity.UserEvent;
import com.localite.localite.repository.EventRepository;
import com.localite.localite.repository.StandRepository;
import com.localite.localite.repository.UserEventRepository;
import com.localite.localite.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventParticipationService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final UserEventRepository userEventRepository;
    private final StandRepository standRepository;

    // ==================== Регистрация посетителя ====================
    @Transactional
    public boolean registerAsVisitor(Long userId, Long eventId, VisitorRegistrationDto dto) {
        if (userEventRepository.existsByUserIdAndEventId(userId, eventId)) {
            return false; // уже имеет любую роль
        }

        User user = userRepository.findById(userId).orElseThrow();
        Event event = eventRepository.findById(eventId).orElseThrow();

        UserEvent ue = UserEvent.builder()
                .user(user)
                .event(event)
                .roleOnEvent(RoleOnEvent.VISITOR)
                .ticketsCount(dto != null ? dto.getTicketsCount() : 1)
                .approved(true)
                .build();

        userEventRepository.save(ue);
        return true;
    }

    // ==================== Подача заявки как экспонент ====================
    @Transactional
    public boolean applyAsExponent(Long userId, Long eventId, ExponentApplicationDto dto) {
        if (userEventRepository.existsByUserIdAndEventId(userId, eventId)) {
            return false;
        }

        User user = userRepository.findById(userId).orElseThrow();
        Event event = eventRepository.findById(eventId).orElseThrow();

        UserEvent ue = UserEvent.builder()
                .user(user)
                .event(event)
                .roleOnEvent(RoleOnEvent.EXPONENT)
                .description(dto.getDescription())
                .links(dto.getTelegramLink() != null ? dto.getTelegramLink() : dto.getOtherLinks())
                .approved(false)
                .build();

        userEventRepository.save(ue);
        return true;
    }

    // ==================== Отмена участия (посетитель или экспонент) ====================
    @Transactional
    public boolean cancelParticipation(Long userId, Long eventId) {
        UserEvent userEvent = userEventRepository.findByUserIdAndEventId(userId, eventId)
                .orElseThrow(() -> new RuntimeException("Участие не найдено"));

        // Если это экспонент — удаляем его стенд
        if (userEvent.getRoleOnEvent() == RoleOnEvent.EXPONENT) {
            standRepository.deleteByUserEventId(userEvent.getId());
        }

        // Удаляем запись участия
        userEventRepository.delete(userEvent);

        return true;
    }
}