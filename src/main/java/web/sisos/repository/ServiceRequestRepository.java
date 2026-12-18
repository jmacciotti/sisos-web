package web.sisos.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import web.sisos.model.ServiceRequest;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long>,
        JpaSpecificationExecutor<ServiceRequest> {

    @Override
    @EntityGraph(attributePaths = { "customer", "category" })
    Page<ServiceRequest> findAll(Specification<ServiceRequest> spec, Pageable pageable);

    @Query("""
            select sr from ServiceRequest sr
            join fetch sr.customer
            join fetch sr.category
            where sr.requestDate between :startDate and :endDate
            order by sr.requestDate, sr.id
            """)
    List<ServiceRequest> findForReport(LocalDate startDate, LocalDate endDate);

}
