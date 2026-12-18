package web.sisos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.common.enums.Status;
import web.sisos.model.ServiceProvider;

public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {

    @EntityGraph(attributePaths = "category")
    List<ServiceProvider> findTop10ByNameContainingIgnoreCaseAndStatusOrderByNameAsc(String name, Status status);

}
