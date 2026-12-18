package web.sisos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.common.enums.Status;
import web.sisos.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Page<Category> findAllByStatus(Status status, Pageable pageable);

    Optional<Category> findByIdAndStatus(Long id, Status status);

    List<Category> findAllByStatusOrderByNameAsc(Status status);

    boolean existsByNameIgnoreCase(String name);

    Optional<Category> findByNameIgnoreCase(String name);

}
