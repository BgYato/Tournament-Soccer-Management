package com.bgyato.tournament_soccer.services.interfaces;

import java.util.List;

import com.bgyato.tournament_soccer.models.dto.user.OrganizerCreateDTO;
import com.bgyato.tournament_soccer.models.dto.user.UserResponseDTO;
import com.bgyato.tournament_soccer.models.dto.user.UserUpdateDTO;

/** User administration. Exposed only to SUPERADMIN. */
public interface IUserService {

    List<UserResponseDTO> getAllUsers();

    UserResponseDTO getUserById(Long id);

    UserResponseDTO createOrganizer(OrganizerCreateDTO dto);

    UserResponseDTO updateUser(Long id, UserUpdateDTO dto, Long actorId);

    void updatePassword(Long id, String newPassword);
}
