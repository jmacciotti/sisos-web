package web.sisos.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import web.sisos.common.enums.QuoteStatus;
import web.sisos.common.enums.RequestStatus;
import web.sisos.common.enums.Status;
import web.sisos.common.exception.BusinessRuleException;
import web.sisos.common.exception.EntidadeNaoEncontradaException;
import web.sisos.dto.request.ServiceRequestCreateRequest;
import web.sisos.dto.request.ServiceRequestResponse;
import web.sisos.dto.request.ServiceRequestSearchRequest;
import web.sisos.model.Category;
import web.sisos.model.Customer;
import web.sisos.model.Quote;
import web.sisos.model.ServiceProvider;
import web.sisos.model.ServiceRequest;
import web.sisos.model.User;
import web.sisos.repository.CategoryRepository;
import web.sisos.repository.CustomerRepository;
import web.sisos.repository.QuoteRepository;
import web.sisos.repository.ServiceProviderRepository;
import web.sisos.repository.ServiceRequestRepository;
import web.sisos.repository.ServiceRequestSpecifications;
import web.sisos.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class ServiceRequestService {

    private final ServiceRequestRepository serviceRequestRepository;
    private final CustomerRepository customerRepository;
    private final CategoryRepository categoryRepository;
    private final QuoteRepository quoteRepository;
    private final UserRepository userRepository;
    private final ServiceProviderRepository serviceProviderRepository;

    public ServiceRequestService(ServiceRequestRepository serviceRequestRepository,
            CustomerRepository customerRepository, CategoryRepository categoryRepository,
            QuoteRepository quoteRepository, UserRepository userRepository,
            ServiceProviderRepository serviceProviderRepository) {
        this.serviceRequestRepository = serviceRequestRepository;
        this.customerRepository = customerRepository;
        this.categoryRepository = categoryRepository;
        this.quoteRepository = quoteRepository;
        this.userRepository = userRepository;
        this.serviceProviderRepository = serviceProviderRepository;
    }

    public Page<ServiceRequestResponse> search(ServiceRequestSearchRequest request, Pageable pageable,
            String username) {
        Specification<ServiceRequest> spec = visibleTo(findUser(username));
        if (request != null) {
            spec = spec.and(ServiceRequestSpecifications.matching(request));
        }
        return serviceRequestRepository.findAll(spec, pageable)
                .map(this::toResponse);
    }

    // Someone else's request is reported as not found, so its existence is not revealed.
    public ServiceRequestResponse findVisible(Long id, String username) {
        ServiceRequest serviceRequest = findEntity(id);
        if (!isVisibleTo(serviceRequest, findUser(username))) {
            throw new EntidadeNaoEncontradaException("Solicitação não encontrada");
        }
        return toResponse(serviceRequest);
    }

    public ServiceRequestResponse findOpenVisible(Long id, String username) {
        ServiceRequestResponse response = findVisible(id, username);
        if (response.status() != RequestStatus.OPEN) {
            throw new BusinessRuleException("Só é possível orçar uma solicitação aberta");
        }
        return response;
    }

    @Transactional
    public void save(ServiceRequestCreateRequest request, String username) {
        serviceRequestRepository.save(toEntity(request, username));
    }

    @Transactional
    public void complete(Long id, String username) {
        ServiceRequest serviceRequest = findOwned(id, username);
        if (serviceRequest.getStatus() != RequestStatus.HIRED) {
            throw new BusinessRuleException("Só é possível concluir uma solicitação contratada");
        }
        serviceRequest.setStatus(RequestStatus.COMPLETED);
    }

    @Transactional
    public void cancel(Long id, String username) {
        ServiceRequest serviceRequest = findOwned(id, username);
        if (serviceRequest.getStatus() != RequestStatus.OPEN && serviceRequest.getStatus() != RequestStatus.HIRED) {
            throw new BusinessRuleException("Só é possível cancelar uma solicitação aberta ou contratada");
        }
        // Pending quotes can no longer be accepted; an accepted quote stays as the record of who was hired.
        for (Quote quote : quoteRepository.findByServiceRequestIdAndStatus(id, QuoteStatus.PENDING)) {
            quote.setStatus(QuoteStatus.REJECTED);
        }
        serviceRequest.setStatus(RequestStatus.CANCELED);
    }

    private ServiceRequest findEntity(Long id) {
        return serviceRequestRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Solicitação não encontrada"));
    }

    private ServiceRequest findOwned(Long id, String username) {
        ServiceRequest serviceRequest = findEntity(id);
        if (!isOwnedBy(serviceRequest, username)) {
            throw new EntidadeNaoEncontradaException("Solicitação não encontrada");
        }
        return serviceRequest;
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado"));
    }

    private Specification<ServiceRequest> visibleTo(User user) {
        return switch (user.getRole()) {
            case ADMIN -> Specification.unrestricted();
            case CUSTOMER -> ServiceRequestSpecifications.ownedByCustomer(user.getUsername());
            case PROVIDER -> ServiceRequestSpecifications.visibleToProvider(
                    findProvider(user.getUsername()).getCategory().getId(), user.getUsername());
        };
    }

    private boolean isVisibleTo(ServiceRequest serviceRequest, User user) {
        return switch (user.getRole()) {
            case ADMIN -> true;
            case CUSTOMER -> isOwnedBy(serviceRequest, user.getUsername());
            case PROVIDER -> isOpenInCategoryOf(serviceRequest, findProvider(user.getUsername()))
                    || quoteRepository.existsByServiceRequestIdAndServiceProviderUserUsername(
                            serviceRequest.getId(), user.getUsername());
        };
    }

    private boolean isOpenInCategoryOf(ServiceRequest serviceRequest, ServiceProvider provider) {
        return serviceRequest.getStatus() == RequestStatus.OPEN
                && serviceRequest.getCategory().getId().equals(provider.getCategory().getId());
    }

    private ServiceProvider findProvider(String username) {
        return serviceProviderRepository.findByUserUsernameAndStatus(username, Status.ATIVO)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Prestador não encontrado"));
    }

    private boolean isOwnedBy(ServiceRequest serviceRequest, String username) {
        return serviceRequest.getCustomer().getUser().getUsername().equals(username);
    }

    private ServiceRequest toEntity(ServiceRequestCreateRequest request, String username) {
        Customer customer = customerRepository.findByUserUsernameAndStatus(username, Status.ATIVO)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Cliente não encontrado"));
        Category category = categoryRepository.findByIdAndStatus(request.categoryId(), Status.ATIVO)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Categoria não encontrada"));

        ServiceRequest serviceRequest = new ServiceRequest();
        serviceRequest.setTitle(request.title());
        serviceRequest.setDescription(request.description());
        serviceRequest.setRequestDate(LocalDate.now());
        serviceRequest.setDesiredDate(request.desiredDate());
        serviceRequest.setPreferredTime(request.preferredTime());
        serviceRequest.setCustomer(customer);
        serviceRequest.setCategory(category);
        return serviceRequest;
    }

    private ServiceRequestResponse toResponse(ServiceRequest serviceRequest) {
        return new ServiceRequestResponse(
                serviceRequest.getId(),
                serviceRequest.getTitle(),
                serviceRequest.getDescription(),
                serviceRequest.getRequestDate(),
                serviceRequest.getDesiredDate(),
                serviceRequest.getPreferredTime(),
                serviceRequest.getStatus(),
                serviceRequest.getCustomer().getId(),
                serviceRequest.getCustomer().getName(),
                serviceRequest.getCategory().getId(),
                serviceRequest.getCategory().getName());
    }

}
