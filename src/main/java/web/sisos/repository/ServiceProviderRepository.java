package web.sisos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.common.enums.Status;
import web.sisos.model.ServiceProvider;

public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {

    @EntityGraph(attributePaths = "category")
    List<ServiceProvider> findTop10ByNameContainingIgnoreCaseAndStatusOrderByNameAsc(String name, Status status);

    @EntityGraph(attributePaths = "category")
    List<ServiceProvider> findTop10ByNameContainingIgnoreCaseAndStatusAndCategoryIdOrderByNameAsc(String name,
            Status status, Long categoryId);

    Optional<ServiceProvider> findByIdAndStatus(Long id, Status status);

    boolean existsByUserUsernameAndCategoryId(String username, Long categoryId);

    Optional<ServiceProvider> findByUserUsernameAndStatus(String username, Status status);

    boolean existsByCategoryIdAndStatus(Long categoryId, Status status);

    boolean existsByDocumentAndStatus(String document, Status status);

}
