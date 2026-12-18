package web.sisos.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import web.sisos.common.enums.RequestStatus;
import web.sisos.dto.request.ServiceRequestSearchRequest;
import web.sisos.model.Category_;
import web.sisos.model.Customer_;
import web.sisos.model.Quote;
import web.sisos.model.Quote_;
import web.sisos.model.ServiceProvider_;
import web.sisos.model.ServiceRequest;
import web.sisos.model.ServiceRequest_;
import web.sisos.model.User_;

public final class ServiceRequestSpecifications {

    private ServiceRequestSpecifications() {
    }

    public static Specification<ServiceRequest> ownedByCustomer(String username) {
        return (root, query, cb) -> cb.equal(
                root.get(ServiceRequest_.customer).get(Customer_.user).get(User_.username), username);
    }

    // A provider sees the open requests of its category and every request it has already quoted.
    public static Specification<ServiceRequest> visibleToProvider(Long categoryId, String username) {
        return (root, query, cb) -> {
            Subquery<Long> quoted = query.subquery(Long.class);
            Root<Quote> quote = quoted.from(Quote.class);
            quoted.select(quote.get(Quote_.id)).where(
                    cb.equal(quote.get(Quote_.serviceRequest), root),
                    cb.equal(quote.get(Quote_.serviceProvider).get(ServiceProvider_.user).get(User_.username),
                            username));
            return cb.or(
                    cb.and(cb.equal(root.get(ServiceRequest_.status), RequestStatus.OPEN),
                            cb.equal(root.get(ServiceRequest_.category).get(Category_.id), categoryId)),
                    cb.exists(quoted));
        };
    }

    // Empty filters are ignored; date ranges include both ends.
    public static Specification<ServiceRequest> matching(ServiceRequestSearchRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.id() != null) {
                predicates.add(cb.equal(root.get(ServiceRequest_.id), filter.id()));
            }
            if (filter.title() != null && !filter.title().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get(ServiceRequest_.title)),
                        "%" + filter.title().toLowerCase() + "%"));
            }
            if (filter.requestDateStart() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get(ServiceRequest_.requestDate), filter.requestDateStart()));
            }
            if (filter.requestDateEnd() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get(ServiceRequest_.requestDate), filter.requestDateEnd()));
            }
            if (filter.desiredDateStart() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get(ServiceRequest_.desiredDate), filter.desiredDateStart()));
            }
            if (filter.desiredDateEnd() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get(ServiceRequest_.desiredDate), filter.desiredDateEnd()));
            }
            if (filter.status() != null) {
                predicates.add(cb.equal(root.get(ServiceRequest_.status), filter.status()));
            }
            if (filter.customerId() != null) {
                predicates.add(cb.equal(root.get(ServiceRequest_.customer).get(Customer_.id), filter.customerId()));
            }
            if (filter.categoryId() != null) {
                predicates.add(cb.equal(root.get(ServiceRequest_.category).get(Category_.id), filter.categoryId()));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

}
