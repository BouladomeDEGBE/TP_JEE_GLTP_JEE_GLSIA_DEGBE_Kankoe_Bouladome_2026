
        package com.boule.banque.ega.mappers;

import com.boule.banque.ega.dto.user.UserResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponseDTO toResponseDTO(com.boule.banque.ega.entities.User entity) {
        if (entity == null) {
            return null;
        }

        Long dtoId = null;
        String entityId = entity.getId();
        if (entityId != null) {
            try {
                dtoId = Long.valueOf(entityId);
            } catch (NumberFormatException e) {
                // Impossible de convertir l'id en Long -> laisser dtoId null
            }
        }

        return UserResponseDTO.builder()
                .id(dtoId)
                .username(entity.getUsername())
                .role(entity.getRole())
                .active(entity.isActive())
                .build();
    }
}
