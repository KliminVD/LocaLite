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

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventManagementService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final UserEventRepository userEventRepository;
    private final StandRepository standRepository;

    // ==================== Создание мероприятия ====================
    @Transactional
    public EventDto createEvent(EventCreateDto dto, Long organizerId) {
        User organizer = userRepository.findById(organizerId)
                .orElseGet(this::createTestOrganizer);

        Event event = Event.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .category(dto.getCategory())
                .startDateTime(dto.getStartDateTime())
                .endDateTime(dto.getEndDateTime())
                .location(dto.getLocation())
                .isOnline(dto.isOnline())
                .maxVisitors(dto.getMaxVisitors())
                .maxExponents(dto.getMaxExponents())
                .allowsStandCustomization(dto.isAllowsStandCustomization())
                .isPaid(dto.isPaid())
                .ticketPrice(dto.getTicketPrice())
                .registrationDeadlineDays(dto.getRegistrationDeadlineDays())
                .organizerTelegramLink(dto.getOrganizerTelegramLink())
                .eventTelegramLink(dto.getEventTelegramLink())
                .eventVkLink(dto.getEventVkLink())
                .isActive(true)
                .build();

        Event savedEvent = eventRepository.save(event);

        // Запись организатора
        UserEvent organizerRecord = UserEvent.builder()
                .user(organizer)
                .event(savedEvent)
                .roleOnEvent(RoleOnEvent.ORGANIZER)
                .approved(true)
                .build();

        userEventRepository.save(organizerRecord);

        return convertToDto(savedEvent);
    }

    // ==================== Редактирование мероприятия ====================
    @Transactional
    public EventDto updateEvent(Long eventId, EventUpdateDto dto, Long organizerId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Мероприятие не найдено"));

        boolean isOrganizer = userEventRepository.existsByUserIdAndEventIdAndRoleOnEvent(
                organizerId, eventId, RoleOnEvent.ORGANIZER);

        if (!isOrganizer) {
            throw new RuntimeException("У вас нет прав на редактирование этого мероприятия");
        }

        event.setTitle(dto.getTitle());
        event.setDescription(dto.getDescription());
        event.setCategory(dto.getCategory());
        event.setStartDateTime(dto.getStartDateTime());
        event.setEndDateTime(dto.getEndDateTime());
        event.setLocation(dto.getLocation());
        event.setOnline(dto.isOnline());
        event.setMaxVisitors(dto.getMaxVisitors());
        event.setMaxExponents(dto.getMaxExponents());
        event.setAllowsStandCustomization(dto.isAllowsStandCustomization());
        event.setPaid(dto.isPaid());
        event.setTicketPrice(dto.getTicketPrice());
        event.setRegistrationDeadlineDays(dto.getRegistrationDeadlineDays());
        event.setOrganizerTelegramLink(dto.getOrganizerTelegramLink());
        event.setEventTelegramLink(dto.getEventTelegramLink());
        event.setEventVkLink(dto.getEventVkLink());

        Event saved = eventRepository.save(event);
        return convertToDto(saved);
    }

    // ==================== Удаление мероприятия ====================
    @Transactional
    public boolean deleteEvent(Long eventId, Long organizerId) {
        boolean isOrganizer = userEventRepository.existsByUserIdAndEventIdAndRoleOnEvent(
                organizerId, eventId, RoleOnEvent.ORGANIZER);

        if (!isOrganizer) {
            throw new RuntimeException("У вас нет прав на удаление этого мероприятия");
        }

        userEventRepository.deleteByEventId(eventId);
        eventRepository.deleteById(eventId);

        return true;
    }

    // ==================== Получение "моих мероприятий" ====================
    public List<EventDto> getMyEvents(Long organizerId) {
        return userEventRepository.findByUserIdAndRoleOnEvent(organizerId, RoleOnEvent.ORGANIZER)
                .stream()
                .map(ue -> convertToDto(ue.getEvent()))
                .collect(Collectors.toList());
    }

    // ==================== Получение списка заявок экспонентов ====================
    public List<ExponentApplicationViewDto> getExponentApplications(Long eventId, Long organizerId) {
        boolean isOrganizer = userEventRepository.existsByUserIdAndEventIdAndRoleOnEvent(
                organizerId, eventId, RoleOnEvent.ORGANIZER);

        if (!isOrganizer) {
            throw new RuntimeException("У вас нет прав на просмотр заявок этого мероприятия");
        }

        return userEventRepository.findByEventIdAndRoleOnEventAndApprovedFalse(eventId, RoleOnEvent.EXPONENT)
                .stream()
                .map(ue -> new ExponentApplicationViewDto(
                        ue.getId(),
                        ue.getUser().getId(),
                        ue.getUser().getUsername(),
                        ue.getUser().getFirstName() + " " + ue.getUser().getLastName(),
                        null,
                        ue.getDescription(),
                        ue.getLinks(),
                        ue.isApproved(),
                        ue.getJoinedAt()
                ))
                .collect(Collectors.toList());
    }

    // ==================== Одобрение заявки экспонента + создание стенда ====================
    @Transactional
    public boolean approveExponent(Long eventId, Long userId, Long organizerId) {
        boolean isOrganizer = userEventRepository.existsByUserIdAndEventIdAndRoleOnEvent(
                organizerId, eventId, RoleOnEvent.ORGANIZER);

        if (!isOrganizer) {
            throw new RuntimeException("У вас нет прав на одобрение заявок этого мероприятия");
        }

        UserEvent userEvent = userEventRepository.findByUserIdAndEventIdAndRoleOnEvent(
                        userId, eventId, RoleOnEvent.EXPONENT)
                .orElseThrow(() -> new RuntimeException("Заявка экспонента не найдена"));

        userEvent.setApproved(true);
        userEventRepository.save(userEvent);

        // Создаём стенд при одобрении
        Stand stand = Stand.builder()
                .userEvent(userEvent)
                .build();

        standRepository.save(stand);

        return true;
    }

    // ==================== Отклонение заявки экспонента ====================
    @Transactional
    public boolean rejectExponent(Long eventId, Long userId, Long organizerId) {
        boolean isOrganizer = userEventRepository.existsByUserIdAndEventIdAndRoleOnEvent(
                organizerId, eventId, RoleOnEvent.ORGANIZER);

        if (!isOrganizer) {
            throw new RuntimeException("У вас нет прав на управление заявками этого мероприятия");
        }

        userEventRepository.deleteByUserIdAndEventIdAndRoleOnEvent(userId, eventId, RoleOnEvent.EXPONENT);
        return true;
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