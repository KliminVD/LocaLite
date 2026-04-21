package com.localite.localite.service;

import com.localite.localite.dto.*;
import com.localite.localite.entity.*;
import com.localite.localite.repository.EventRepository;
import com.localite.localite.repository.StandRepository;
import com.localite.localite.repository.UserEventRepository;
import com.localite.localite.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final UserEventRepository userEventRepository;
    public EventDto getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Мероприятие не найдено"));
        return convertToDto(event);
    }

    public List<EventDto> getAllActiveEvents() {
        return eventRepository.findByIsActiveTrue().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    private User createTestOrganizer() {
        User user = User.builder()
                .telegramId(999999L)
                .firstName("Тестовый")
                .lastName("Организатор")
                .username("test_organizer")
                .build();
        return userRepository.save(user);
    }
    private EventDto convertToDto(Event event) {
        return new EventDto(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getCategory(),
                event.getStartDateTime(),
                event.getEndDateTime(),
                event.getLocation(),
                event.isOnline(),
                event.getMaxVisitors(),
                event.getMaxExponents(),
                event.isAllowsStandCustomization(),
                event.isPaid(),
                event.getTicketPrice(),
                null,
                "Организатор"
        );
    }
}