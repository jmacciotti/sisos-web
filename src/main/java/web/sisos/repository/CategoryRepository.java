package web.sisos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.common.enums.Status;
import web.sisos.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByStatus(Status status);

    Optional<Category> findByIdAndStatus(Long id, Status status);

}
