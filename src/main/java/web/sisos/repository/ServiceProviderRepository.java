package web.sisos.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.common.enums.Status;
import web.sisos.model.ServiceProvider;

public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {

    Optional<ServiceProvider> findByIdAndStatus(Long id, Status status);

    boolean existsByUserUsernameAndCategoryId(String username, Long categoryId);

    Optional<ServiceProvider> findByUserUsernameAndStatus(String username, Status status);

    boolean existsByCategoryIdAndStatus(Long categoryId, Status status);

    boolean existsByDocumentAndStatus(String document, Status status);

}
