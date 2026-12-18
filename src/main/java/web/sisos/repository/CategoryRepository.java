package web.sisos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
