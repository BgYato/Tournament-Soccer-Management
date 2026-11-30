package com.bgyato.tournament_soccer.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.bgyato.tournament_soccer.models.dto.user.OrganizerCreateDTO;
import com.bgyato.tournament_soccer.models.dto.user.UserPasswordUpdateDTO;
import com.bgyato.tournament_soccer.models.dto.user.UserResponseDTO;
import com.bgyato.tournament_soccer.models.dto.user.UserUpdateDTO;
import com.bgyato.tournament_soccer.security.AuthenticatedUser;
import com.bgyato.tournament_soccer.services.interfaces.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** User administration. SUPERADMIN only (also enforced for /api/admin/** in SecurityConfig). */
@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('SUPERADMIN')")
@RequiredArgsConstructor
public class AdminUserController {

    private final IUserService userService;

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping("/organizers")
    public ResponseEntity<UserResponseDTO> createOrganizer(@Valid @RequestBody OrganizerCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createOrganizer(dto));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO dto,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(userService.updateUser(id, dto, AuthenticatedUser.from(jwt).id()));
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Void> updatePassword(@PathVariable Long id, @Valid @RequestBody UserPasswordUpdateDTO dto) {
        userService.updatePassword(id, dto.getPassword());
        return ResponseEntity.noContent().build();
    }
}
