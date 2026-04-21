package com.localite.localite.service;

import com.localite.localite.dto.StandDto;
import com.localite.localite.dto.StandUpdateDto;
import com.localite.localite.entity.RoleOnEvent;
import com.localite.localite.entity.Stand;
import com.localite.localite.entity.UserEvent;
import com.localite.localite.repository.StandRepository;
import com.localite.localite.repository.UserEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class StandService {

    private final StandRepository standRepository;
    private final UserEventRepository userEventRepository;


    // ==================== Получить стенд экспонента ====================
    public StandDto getStand(Long eventId, Long userId) {
        UserEvent userEvent = userEventRepository.findByUserIdAndEventIdAndRoleOnEvent(
                        userId, eventId, RoleOnEvent.EXPONENT)
                .orElseThrow(() -> new RuntimeException("Вы не являетесь экспонентом на этом мероприятии"));

        Stand stand = standRepository.findByUserEventId(userEvent.getId())
                .orElseGet(() -> {
                    Stand newStand = Stand.builder()
                            .userEvent(userEvent)
                            .build();
                    return standRepository.save(newStand);
                });

        return convertToDto(stand);
    }

    // ==================== Обновить стенд ====================
    @Transactional
    public StandDto updateStand(Long eventId, Long userId, StandUpdateDto dto) {
        UserEvent userEvent = userEventRepository.findByUserIdAndEventIdAndRoleOnEvent(
                        userId, eventId, RoleOnEvent.EXPONENT)
                .orElseThrow(() -> new RuntimeException("Вы не являетесь экспонентом на этом мероприятии"));

        Stand stand = standRepository.findByUserEventId(userEvent.getId())
                .orElseGet(() -> {
                    Stand newStand = Stand.builder().userEvent(userEvent).build();
                    return standRepository.save(newStand);
                });

        stand.setHasLeftShelf(dto.isHasLeftShelf());
        stand.setHasRightShelf(dto.isHasRightShelf());
        stand.setHasLeftPartition(dto.isHasLeftPartition());
        stand.setHasRightPartition(dto.isHasRightPartition());
        stand.setFriezeImageUrl(dto.getFriezeImageUrl());
        stand.setAdditionalLinks(dto.getAdditionalLinks());

        // Расчёт стоимости
        BigDecimal cost = BigDecimal.ZERO;
        if (dto.isHasLeftShelf()) cost = cost.add(new BigDecimal("500"));
        if (dto.isHasRightShelf()) cost = cost.add(new BigDecimal("500"));
        if (dto.isHasLeftPartition()) cost = cost.add(new BigDecimal("300"));
        if (dto.isHasRightPartition()) cost = cost.add(new BigDecimal("300"));
        if (dto.getFriezeImageUrl() != null && !dto.getFriezeImageUrl().trim().isEmpty()) {
            cost = cost.add(new BigDecimal("800"));
        }
        stand.setTotalCost(cost);

        standRepository.save(stand);

        return convertToDto(stand);
    }

    private StandDto convertToDto(Stand stand) {
        return new StandDto(
                stand.getId(),
                stand.getUserEvent().getEvent().getId(),
                stand.getUserEvent().getUser().getId(),
                stand.isHasLeftShelf(),
                stand.isHasRightShelf(),
                stand.isHasLeftPartition(),
                stand.isHasRightPartition(),
                stand.getFriezeImageUrl(),
                stand.getTotalCost(),
                stand.getAdditionalLinks()
        );
    }
    // ==================== Просмотр стенда экспонента организатором ====================
    public StandDto getExponentStandForOrganizer(Long eventId, Long exponentUserId, Long organizerId) {
        // 1. Проверка, что запрашивающий — организатор мероприятия
        boolean isOrganizer = userEventRepository.existsByUserIdAndEventIdAndRoleOnEvent(
                organizerId, eventId, RoleOnEvent.ORGANIZER);

        if (!isOrganizer) {
            throw new RuntimeException("У вас нет прав на просмотр стендов этого мероприятия");
        }

        // 2. Проверка, что указанный пользователь — экспонент на этом мероприятии
        UserEvent userEvent = userEventRepository.findByUserIdAndEventIdAndRoleOnEvent(
                        exponentUserId, eventId, RoleOnEvent.EXPONENT)
                .orElseThrow(() -> new RuntimeException("Этот пользователь не является экспонентом на мероприятии"));

        // 3. Получаем или создаём стенд
        Stand stand = standRepository.findByUserEventId(userEvent.getId())
                .orElseGet(() -> {
                    Stand newStand = Stand.builder()
                            .userEvent(userEvent)
                            .build();
                    return standRepository.save(newStand);
                });

        // 4. Возвращаем DTO, а не сырую сущность
        return convertToDto(stand);
    }
}