package com.minjam.config;

import com.minjam.entity.Users;
import com.minjam.entity.Role;
import com.minjam.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

/** Membuat akun admin awal jika belum ada. */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner createAdmin(UserRepository repo,
            PasswordEncoder encoder,
            @Value("${minjam.admin.email}") String email,
            @Value("${minjam.admin.password}") String password) {
        return args -> {
            if (!repo.existsByEmail(email)) {
                Users admin = new Users();
                admin.setFullName("Administrator");
                admin.setEmail(email);
                admin.setPassword(encoder.encode(password));
                admin.setMonthlyIncome(BigDecimal.ZERO);
                admin.setRole(Role.ADMIN);
                admin.setCreatedBy("Administrator");
                repo.save(admin);
            }
        };
    }
}
