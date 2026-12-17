package web.sisos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
