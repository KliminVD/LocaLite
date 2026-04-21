package com.localite.localite.controller;

import com.localite.localite.dto.StandDto;
import com.localite.localite.dto.StandUpdateDto;
import com.localite.localite.entity.Stand;
import com.localite.localite.service.StandService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/participation/exponent")
@RequiredArgsConstructor
public class StandController {

    private final StandService standService;

    // Экспонент смотрит свой стенд
    @GetMapping("/{eventId}/stand")
    public ResponseEntity<StandDto> getMyStand(
            @PathVariable Long eventId,
            @RequestParam Long userId) {

        StandDto standDto = standService.getStand(eventId, userId);
        return ResponseEntity.ok(standDto);
    }

    // Экспонент обновляет свой стенд
    @PutMapping("/{eventId}/stand")
    public ResponseEntity<StandDto> updateMyStand(
            @PathVariable Long eventId,
            @RequestParam Long userId,
            @RequestBody StandUpdateDto dto) {

        StandDto updated = standService.updateStand(eventId, userId, dto);
        return ResponseEntity.ok(updated);
    }

    // Организатор смотрит стенд конкретного экспонента
    @GetMapping("/{eventId}/exponent/{exponentUserId}/stand")
    public ResponseEntity<StandDto> getExponentStandForOrganizer(
            @PathVariable Long eventId,
            @PathVariable Long exponentUserId,
            @RequestParam Long organizerId) {

        StandDto standDto = standService.getExponentStandForOrganizer(eventId, exponentUserId, organizerId);
        return ResponseEntity.ok(standDto);
    }
}