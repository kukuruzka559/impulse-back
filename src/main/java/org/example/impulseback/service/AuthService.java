package org.example.impulseback.service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.example.impulseback.dto.request.LoginRequest;
import org.example.impulseback.dto.request.RegisterRequest;
import org.example.impulseback.dto.response.UserResponse;
import org.example.impulseback.entity.User;
import org.example.impulseback.exception.ConflictException;
import org.example.impulseback.exception.ResourceNotFoundException;
import org.example.impulseback.mapper.UserMapper;
import org.example.impulseback.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final UserMapper mapper;

    @Transactional
    public UserResponse register(RegisterRequest request, HttpSession session) {
        if (users.existsByPhone(request.phone())) throw new ConflictException("Phone already registered");
        if (request.email() != null && users.existsByEmail(request.email()))
            throw new ConflictException("Email already registered");
        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPhone(request.phone());
        user.setEmail(request.email());
        user.setPasswordHash(encoder.encode(request.password()));
        user = users.save(user);
        session.setAttribute("userId", user.getId());
        return mapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse login(LoginRequest request, HttpSession session) {
        User user = users.findByPhone(request.phone()).orElse(null);
        if (user == null || !encoder.matches(request.password(), user.getPasswordHash()))
            throw new org.example.impulseback.exception.UnauthorizedException("Invalid phone or password");
        session.setAttribute("userId", user.getId());
        return mapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse me(HttpSession session) {
        return mapper.toResponse(users.findById((Long) session.getAttribute("userId")).orElseThrow(() -> new ResourceNotFoundException("User not found")));
    }
}
