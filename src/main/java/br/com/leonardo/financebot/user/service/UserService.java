package br.com.leonardo.financebot.user.service;

import br.com.leonardo.financebot.user.dto.CreateUserDTO;
import br.com.leonardo.financebot.user.dto.UserResponseDTO;
import br.com.leonardo.financebot.user.mapper.UserMapper;
import br.com.leonardo.financebot.user.model.User;
import br.com.leonardo.financebot.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository repository;
    private final UserMapper mapper;

    public UserResponseDTO create(CreateUserDTO dto) {
        log.info("Creating user.");

        if (repository.existsByEmail(dto.email())) {
            throw new RuntimeException("Email already registered");
        }

        User user = repository.save(mapper.toEntity(dto));
        log.info("User created. userId={}", user.getId());

        return mapper.toResponse(user);
    }

    public UserResponseDTO findById(Long id) {
        User user = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return mapper.toResponse(user);
    }

    public List<UserResponseDTO> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public void delete(Long id) {
        log.info("Deleting user. userId={}", id);

        if (!repository.existsById(id)) {
            throw new RuntimeException("User not found");
        }

        repository.deleteById(id);
        log.info("User deleted. userId={}", id);
    }
}
