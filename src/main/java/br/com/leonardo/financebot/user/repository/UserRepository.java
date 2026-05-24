package br.com.leonardo.financebot.user.repository;

import br.com.leonardo.financebot.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);
}