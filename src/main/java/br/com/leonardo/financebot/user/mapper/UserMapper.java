package br.com.leonardo.financebot.user.mapper;

import br.com.leonardo.financebot.user.dto.CreateUserDTO;
import br.com.leonardo.financebot.user.dto.UserResponseDTO;
import br.com.leonardo.financebot.user.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(CreateUserDTO dto) {
        return new User(dto.name(), dto.email());
    }

    public UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}