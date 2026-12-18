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
import web.sisos.model.ServiceRequest;
import web.sisos.repository.CategoryRepository;
import web.sisos.repository.CustomerRepository;
import web.sisos.repository.QuoteRepository;
import web.sisos.repository.ServiceRequestRepository;
import web.sisos.repository.ServiceRequestSpecifications;

@Service
@Transactional(readOnly = true)
public class ServiceRequestService {

    private final ServiceRequestRepository serviceRequestRepository;
    private final CustomerRepository customerRepository;
    private final CategoryRepository categoryRepository;
    private final QuoteRepository quoteRepository;

    public ServiceRequestService(ServiceRequestRepository serviceRequestRepository,
            CustomerRepository customerRepository, CategoryRepository categoryRepository,
            QuoteRepository quoteRepository) {
        this.serviceRequestRepository = serviceRequestRepository;
        this.customerRepository = customerRepository;
        this.categoryRepository = categoryRepository;
        this.quoteRepository = quoteRepository;
    }

    public Page<ServiceRequestResponse> search(ServiceRequestSearchRequest request, Pageable pageable) {
        Specification<ServiceRequest> spec = request == null
                ? Specification.unrestricted()
                : ServiceRequestSpecifications.matching(request);
        return serviceRequestRepository.findAll(spec, pageable)
                .map(this::toResponse);
    }

    public ServiceRequestResponse findById(Long id) {
        return serviceRequestRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Solicitação não encontrada"));
    }

    public ServiceRequestResponse findOpen(Long id) {
        ServiceRequestResponse response = findById(id);
        if (response.status() != RequestStatus.OPEN) {
            throw new BusinessRuleException("Só é possível orçar uma solicitação aberta");
        }
        return response;
    }

    @Transactional
    public void save(ServiceRequestCreateRequest request) {
        serviceRequestRepository.save(toEntity(request));
    }

    @Transactional
    public void complete(Long id) {
        ServiceRequest serviceRequest = findEntity(id);
        if (serviceRequest.getStatus() != RequestStatus.HIRED) {
            throw new BusinessRuleException("Só é possível concluir uma solicitação contratada");
        }
        serviceRequest.setStatus(RequestStatus.COMPLETED);
    }

    @Transactional
    public void cancel(Long id) {
        ServiceRequest serviceRequest = findEntity(id);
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

    private ServiceRequest toEntity(ServiceRequestCreateRequest request) {
        Customer customer = customerRepository.findByIdAndStatus(request.customerId(), Status.ATIVO)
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
