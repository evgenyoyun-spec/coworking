package ru.edu.coworking.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.edu.coworking.server.entity.UserEntity;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndIdNot(String username, Long id);
}
