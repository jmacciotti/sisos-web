package web.sisos.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import web.sisos.common.enums.QuoteStatus;
import web.sisos.model.Quote;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    boolean existsByServiceRequestIdAndServiceProviderId(Long serviceRequestId, Long serviceProviderId);

    boolean existsByServiceRequestIdAndServiceProviderUserUsername(Long serviceRequestId, String username);

    @EntityGraph(attributePaths = { "serviceProvider" })
    List<Quote> findByServiceRequestIdOrderByAmountAsc(Long serviceRequestId);

    List<Quote> findByServiceRequestIdAndStatus(Long serviceRequestId, QuoteStatus status);

    // Loads the quotes of the whole period at once, instead of one query per request.
    @Query("""
            select q from Quote q
            join fetch q.serviceProvider
            where q.serviceRequest.requestDate between :startDate and :endDate
            order by q.serviceRequest.id, q.amount, q.id
            """)
    List<Quote> findForReport(LocalDate startDate, LocalDate endDate);

}
