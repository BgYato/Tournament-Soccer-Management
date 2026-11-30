package com.bgyato.tournament_soccer.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.bgyato.tournament_soccer.models.entities.UserEntity;
import com.bgyato.tournament_soccer.models.enums.Role;
import com.bgyato.tournament_soccer.repositories.IUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Bootstraps the first SUPERADMIN from app.super-admin.* when none exists.
 * Organizers can only be created by a SUPERADMIN, so without this nobody could log in.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SuperAdminInitializer implements ApplicationRunner {

    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties properties;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(Role.SUPERADMIN)) {
            return;
        }
        AppProperties.SuperAdmin cfg = properties.superAdmin();
        if (!StringUtils.hasText(cfg.email()) || !StringUtils.hasText(cfg.password())) {
            log.warn("No SUPERADMIN exists. Set SUPERADMIN_EMAIL and SUPERADMIN_PASSWORD to create one.");
            return;
        }
        String email = cfg.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            log.warn("Cannot create SUPERADMIN: email {} is already used by another user.", email);
            return;
        }
        userRepository.save(UserEntity.builder()
                .name(StringUtils.hasText(cfg.name()) ? cfg.name().trim() : "Super Admin")
                .email(email)
                .passwordHash(passwordEncoder.encode(cfg.password()))
                .role(Role.SUPERADMIN)
                .build());
        log.info("SUPERADMIN {} created.", email);
    }
}
