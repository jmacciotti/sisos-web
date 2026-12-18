package web.sisos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.model.ServiceRequest;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {
}
