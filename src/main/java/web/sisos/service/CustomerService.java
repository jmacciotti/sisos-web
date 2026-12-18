package web.sisos.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import web.sisos.common.enums.Status;
import web.sisos.dto.common.SearchOption;
import web.sisos.model.Customer;
import web.sisos.repository.CustomerRepository;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<SearchOption> searchOptions(String term) {
        return customerRepository.findTop10ByNameContainingIgnoreCaseAndStatusOrderByNameAsc(term, Status.ATIVO)
                .stream()
                .map(this::toSearchOption)
                .toList();
    }

    private SearchOption toSearchOption(Customer customer) {
        return new SearchOption(customer.getId(), customer.getName());
    }

}
