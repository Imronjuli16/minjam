package com.minjam.service;

import com.minjam.dto.AuthResponse;
import com.minjam.dto.LoginRequest;
import com.minjam.dto.RegisterRequest;
import com.minjam.entity.Role;
import com.minjam.entity.Users;
import com.minjam.exception.BadRequestException;
import com.minjam.repository.UserRepository;
import com.minjam.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email sudah terdaftar");
        }
        Users user = new Users();
        user.setFullName(req.fullName());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setPhoneNumber(req.phoneNumber());
        user.setMonthlyIncome(req.monthlyIncome());
        user.setRole(Role.USER);
        user.setCreatedBy(req.phoneNumber());
        userRepository.save(user);
        return toResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, req.password()));
        Users user = userRepository.findByEmail(email).orElseThrow();
        return toResponse(user);
    }

    private AuthResponse toResponse(Users user) {
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, "Bearer", user.getEmail(), user.getRole().name());
    }
}
