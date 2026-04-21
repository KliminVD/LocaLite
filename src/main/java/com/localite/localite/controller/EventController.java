package com.localite.localite.controller;

import com.localite.localite.dto.EventCreateDto;
import com.localite.localite.dto.EventDto;
import com.localite.localite.dto.EventUpdateDto;
import com.localite.localite.dto.ExponentApplicationViewDto;
import com.localite.localite.service.EventManagementService;
import com.localite.localite.service.EventParticipationService;
import com.localite.localite.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventManagementService eventManagementService;
    private final EventParticipationService eventParticipationService;
    private final EventService eventService;

    @PostMapping
    public ResponseEntity<EventDto> createEvent(@RequestBody EventCreateDto dto, @RequestParam Long organizerId) {
        EventDto event = eventManagementService.createEvent(dto, organizerId);
        return ResponseEntity.ok(event);
    }

    @GetMapping
    public ResponseEntity<List<EventDto>> getAllEvents() {
        return ResponseEntity.ok(eventService.getAllActiveEvents());
    }

    @GetMapping("/my")
    public ResponseEntity<List<EventDto>> getMyEvents(@RequestParam Long organizerId) {
        return ResponseEntity.ok(eventManagementService.getMyEvents(organizerId));
    }
    @GetMapping("/{id}")
    public ResponseEntity<EventDto> getEventById(@PathVariable Long id) {
        EventDto event = eventService.getEventById(id);
        return ResponseEntity.ok(event);
    }
    @PutMapping("/{id}")
    public ResponseEntity<EventDto> updateEvent(
            @PathVariable Long id,
            @RequestBody EventUpdateDto dto,
            @RequestParam Long organizerId) {

        EventDto updated = eventManagementService.updateEvent(id, dto, organizerId);
        return ResponseEntity.ok(updated);
    }
    @GetMapping("/{eventId}/exponents/applications")
    public ResponseEntity<List<ExponentApplicationViewDto>> getExponentApplications(
            @PathVariable Long eventId,
            @RequestParam Long organizerId) {

        List<ExponentApplicationViewDto> applications = eventManagementService.getExponentApplications(eventId, organizerId);
        return ResponseEntity.ok(applications);
    }
    @DeleteMapping("/{eventId}")
    public ResponseEntity<String> deleteEvent(
            @PathVariable Long eventId,
            @RequestParam Long organizerId) {

        boolean success = eventManagementService.deleteEvent(eventId, organizerId);

        return success
                ? ResponseEntity.ok("Мероприятие и все связанные данные успешно удалены")
                : ResponseEntity.badRequest().body("Не удалось удалить мероприятие");
    }
}