package web.sisos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.common.enums.QuoteStatus;
import web.sisos.model.Quote;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    boolean existsByServiceRequestIdAndServiceProviderId(Long serviceRequestId, Long serviceProviderId);

    boolean existsByServiceRequestIdAndServiceProviderUserUsername(Long serviceRequestId, String username);

    @EntityGraph(attributePaths = { "serviceProvider" })
    List<Quote> findByServiceRequestIdOrderByAmountAsc(Long serviceRequestId);

    List<Quote> findByServiceRequestIdAndStatus(Long serviceRequestId, QuoteStatus status);

}
