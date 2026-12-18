package web.sisos.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByUsernameIgnoreCase(String username);

    Optional<User> findByUsername(String username);

}
