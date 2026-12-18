package web.sisos.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.model.ServiceRequest;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    @Override
    @EntityGraph(attributePaths = { "customer", "category" })
    Page<ServiceRequest> findAll(Pageable pageable);

}
