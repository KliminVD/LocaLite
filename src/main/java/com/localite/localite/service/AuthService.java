package com.localite.localite.service;

import com.localite.localite.entity.User;
import com.localite.localite.repository.UserRepository;
import com.localite.localite.util.TelegramInitDataValidator;
import com.localite.localite.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TelegramInitDataValidator validator;
    private final JwtService jwtService;

    @Transactional
    public AuthResult authenticate(String initData, String botToken) {
        if (!validator.validate(initData, botToken)) {
            throw new RuntimeException("Неверные данные от Telegram");
        }

        User telegramUser = validator.parseUser(initData);

        User user = userRepository.findByTelegramId(telegramUser.getTelegramId())
                .orElseGet(() -> createNewUser(telegramUser));

        String token = jwtService.generateToken(user.getId());

        return new AuthResult(token, user);
    }

    private User createNewUser(User telegramUser) {
        return userRepository.save(telegramUser);
    }
}