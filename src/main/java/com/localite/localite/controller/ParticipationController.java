package com.localite.localite.controller;

import com.localite.localite.dto.ExponentApplicationDto;
import com.localite.localite.dto.VisitorRegistrationDto;
import com.localite.localite.service.EventManagementService;
import com.localite.localite.service.EventParticipationService;
import com.localite.localite.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/participation")
@RequiredArgsConstructor
public class ParticipationController {

    private final EventService eventService;
    private final EventManagementService eventManagementService;
    private final EventParticipationService eventParticipationService;

    // Регистрация как посетитель
    @PostMapping("/visitor/{eventId}")
    public ResponseEntity<String> registerAsVisitor(
            @PathVariable Long eventId,
            @RequestParam Long userId,
            @RequestBody(required = false) VisitorRegistrationDto dto) {

        boolean success = eventParticipationService.registerAsVisitor(userId, eventId, dto);

        return success
                ? ResponseEntity.ok("Вы успешно зарегистрированы как посетитель!")
                : ResponseEntity.badRequest().body("Вы уже зарегистрированы на это мероприятие (в любой роли)");
    }
    @PostMapping("/exponent/{eventId}")
    public ResponseEntity<String> applyAsExponent(
            @PathVariable Long eventId,
            @RequestParam Long userId,
            @RequestBody ExponentApplicationDto dto) {

        boolean success = eventParticipationService.applyAsExponent(userId, eventId, dto);

        return success
                ? ResponseEntity.ok("Заявка как экспонент успешно отправлена на рассмотрение!")
                : ResponseEntity.badRequest().body("Вы уже зарегистрированы на это мероприятие в другой роли");
    }
    // Одобрение заявки экспонента
    @PostMapping("/exponent/{eventId}/approve")
    public ResponseEntity<String> approveExponent(
            @PathVariable Long eventId,
            @RequestParam Long userId,
            @RequestParam Long organizerId) {

        boolean success = eventManagementService.approveExponent(eventId, userId, organizerId);
        return success
                ? ResponseEntity.ok("Заявка экспонента одобрена!")
                : ResponseEntity.badRequest().body("Не удалось одобрить заявку");
    }

    // Отклонение заявки экспонента
    @PostMapping("/exponent/{eventId}/reject")
    public ResponseEntity<String> rejectExponent(
            @PathVariable Long eventId,
            @RequestParam Long userId,
            @RequestParam Long organizerId) {

        boolean success = eventManagementService.rejectExponent(eventId, userId, organizerId);
        return success
                ? ResponseEntity.ok("Заявка экспонента отклонена!")
                : ResponseEntity.badRequest().body("Не удалось отклонить заявку");
    }
    // Отмена участия (для посетителя и экспонента)
    @DeleteMapping("/{eventId}")
    public ResponseEntity<String> cancelParticipation(
            @PathVariable Long eventId,
            @RequestParam Long userId) {

        boolean success = eventParticipationService.cancelParticipation(userId, eventId);

        return success
                ? ResponseEntity.ok("Участие успешно отменено")
                : ResponseEntity.badRequest().body("Вы не зарегистрированы на это мероприятие");
    }
}