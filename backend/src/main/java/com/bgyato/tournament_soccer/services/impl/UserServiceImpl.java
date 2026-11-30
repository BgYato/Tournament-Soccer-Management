package com.bgyato.tournament_soccer.services.impl;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bgyato.tournament_soccer.exceptions.commons.EntityAlreadyExistsException;
import com.bgyato.tournament_soccer.exceptions.commons.EntityNotFoundException;
import com.bgyato.tournament_soccer.exceptions.commons.InvalidRequestException;
import com.bgyato.tournament_soccer.models.dto.user.OrganizerCreateDTO;
import com.bgyato.tournament_soccer.models.dto.user.UserResponseDTO;
import com.bgyato.tournament_soccer.models.dto.user.UserUpdateDTO;
import com.bgyato.tournament_soccer.models.entities.UserEntity;
import com.bgyato.tournament_soccer.models.enums.Role;
import com.bgyato.tournament_soccer.repositories.IRefreshTokenRepository;
import com.bgyato.tournament_soccer.repositories.IUserRepository;
import com.bgyato.tournament_soccer.services.interfaces.IUserService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final IUserRepository userRepository;
    private final IRefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc().stream().map(UserResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {
        return UserResponseDTO.from(findUser(id));
    }

    @Override
    @Transactional
    public UserResponseDTO createOrganizer(OrganizerCreateDTO dto) {
        String email = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new EntityAlreadyExistsException("Ya existe un usuario con ese correo electrónico.");
        }
        UserEntity user = userRepository.save(UserEntity.builder()
                .name(dto.getName().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .role(Role.ORGANIZER)
                .build());
        return UserResponseDTO.from(user);
    }

    @Override
    @Transactional
    public UserResponseDTO updateUser(Long id, UserUpdateDTO dto, Long actorId) {
        UserEntity user = findUser(id);
        if (dto.getName() != null && !dto.getName().isBlank()) {
            user.setName(dto.getName().trim());
        }
        if (dto.getActive() != null && dto.getActive() != user.isActive()) {
            if (!dto.getActive() && user.getId().equals(actorId)) {
                throw new InvalidRequestException("No puedes desactivar tu propia cuenta.");
            }
            user.setActive(dto.getActive());
            if (!dto.getActive()) {
                // Deactivated users cannot renew their session; their access token dies within its short TTL.
                refreshTokenRepository.revokeAllByUserId(user.getId());
            }
        }
        return UserResponseDTO.from(user);
    }

    @Override
    @Transactional
    public void updatePassword(Long id, String newPassword) {
        UserEntity user = findUser(id);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        refreshTokenRepository.revokeAllByUserId(user.getId());
    }

    private UserEntity findUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado."));
    }
}
