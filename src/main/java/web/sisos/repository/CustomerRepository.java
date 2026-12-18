package web.sisos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.common.enums.Status;
import web.sisos.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findTop10ByNameContainingIgnoreCaseAndStatusOrderByNameAsc(String name, Status status);

}
