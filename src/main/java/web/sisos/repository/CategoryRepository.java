package web.sisos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.common.enums.Status;
import web.sisos.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByStatus(Status status);

}
