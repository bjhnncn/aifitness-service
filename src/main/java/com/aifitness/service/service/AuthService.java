package com.aifitness.service.service;

import com.aifitness.service.domain.User;
import com.aifitness.service.dto.auth.LoginRequest;
import com.aifitness.service.dto.auth.LoginResponse;
import com.aifitness.service.dto.auth.RegisterRequest;
import com.aifitness.service.dto.auth.RegisterResponse;
import com.aifitness.service.dto.auth.ResetPasswordRequest;
import com.aifitness.service.dto.common.MessageResponse;
import com.aifitness.service.exception.EmailAlreadyExistsException;
import com.aifitness.service.exception.EmailNotFoundException;
import com.aifitness.service.exception.InvalidCredentialsException;
import com.aifitness.service.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user = userRepository.save(user);
        return new RegisterResponse(user.getId(), user.getUsername(), user.getEmail());
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        // A simple opaque per-login session token is enough for now; no JWT/OAuth.
        String token = UUID.randomUUID().toString();
        return new LoginResponse(token, user.getUsername());
    }

    public MessageResponse resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new EmailNotFoundException(request.email()));
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        return new MessageResponse("Password reset successfully.");
    }
}

