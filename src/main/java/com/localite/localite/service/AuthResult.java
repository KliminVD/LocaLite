package com.localite.localite.service;

import com.localite.localite.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResult {
    private String token;
    private User user;
}