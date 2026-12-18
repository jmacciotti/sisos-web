package web.sisos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.common.enums.Status;
import web.sisos.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByIdAndStatus(Long id, Status status);

    boolean existsByCpfAndStatus(String cpf, Status status);

    Optional<Customer> findByUserUsernameAndStatus(String username, Status status);

    List<Customer> findTop10ByNameContainingIgnoreCaseAndStatusOrderByNameAsc(String name, Status status);

}
