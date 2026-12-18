package web.sisos.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import web.sisos.common.enums.Status;
import web.sisos.common.exception.EntidadeNaoEncontradaException;
import web.sisos.dto.user.UserCreateRequest;
import web.sisos.model.Category;
import web.sisos.model.Customer;
import web.sisos.model.ServiceProvider;
import web.sisos.model.User;
import web.sisos.repository.CategoryRepository;
import web.sisos.repository.CustomerRepository;
import web.sisos.repository.ServiceProviderRepository;
import web.sisos.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, CustomerRepository customerRepository,
            ServiceProviderRepository serviceProviderRepository, CategoryRepository categoryRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // The login and its customer or provider are saved together, so no login is left without an owner.
    @Transactional
    public void save(UserCreateRequest request) {
        User user = userRepository.save(toEntity(request));
        switch (request.role()) {
            case CUSTOMER -> customerRepository.save(toCustomer(request, user));
            case PROVIDER -> serviceProviderRepository.save(toServiceProvider(request, user));
            case ADMIN -> { }
        }
    }

    private User toEntity(UserCreateRequest request) {
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        return user;
    }

    private Customer toCustomer(UserCreateRequest request, User user) {
        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setCpf(digitsOnly(request.cpf()));
        customer.setEmail(request.email());
        customer.setPhone(digitsOnly(request.phone()));
        customer.setAddress(request.address());
        customer.setUser(user);
        return customer;
    }

    private ServiceProvider toServiceProvider(UserCreateRequest request, User user) {
        Category category = categoryRepository.findByIdAndStatus(request.categoryId(), Status.ATIVO)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Categoria não encontrada"));
        ServiceProvider provider = new ServiceProvider();
        provider.setName(request.name());
        provider.setDocument(digitsOnly(request.document()));
        provider.setEmail(request.email());
        provider.setPhone(digitsOnly(request.phone()));
        provider.setCategory(category);
        provider.setUser(user);
        return provider;
    }

    // Documents and phones are stored as digits only, like the demo data in V08.
    private String digitsOnly(String value) {
        return value.replaceAll("\\D", "");
    }

}
