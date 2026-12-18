package web.sisos.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import web.sisos.dto.request.ServiceRequestSearchRequest;
import web.sisos.model.Category_;
import web.sisos.model.Customer_;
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
