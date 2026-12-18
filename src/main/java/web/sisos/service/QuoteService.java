package web.sisos.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import web.sisos.common.enums.QuoteStatus;
import web.sisos.common.enums.RequestStatus;
import web.sisos.common.enums.Status;
import web.sisos.common.exception.BusinessRuleException;
import web.sisos.common.exception.EntidadeNaoEncontradaException;
import web.sisos.dto.quote.QuoteCreateRequest;
import web.sisos.dto.quote.QuoteResponse;
import web.sisos.model.Quote;
import web.sisos.model.ServiceProvider;
import web.sisos.model.ServiceRequest;
import web.sisos.repository.QuoteRepository;
import web.sisos.repository.ServiceProviderRepository;
import web.sisos.repository.ServiceRequestRepository;

@Service
@Transactional(readOnly = true)
public class QuoteService {

    private final QuoteRepository quoteRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final ServiceProviderRepository serviceProviderRepository;

    public QuoteService(QuoteRepository quoteRepository, ServiceRequestRepository serviceRequestRepository,
            ServiceProviderRepository serviceProviderRepository) {
        this.quoteRepository = quoteRepository;
        this.serviceRequestRepository = serviceRequestRepository;
        this.serviceProviderRepository = serviceProviderRepository;
    }

    @Transactional
    public void save(Long serviceRequestId, QuoteCreateRequest request) {
        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Solicitação não encontrada"));
        ServiceProvider provider = serviceProviderRepository.findByIdAndStatus(request.serviceProviderId(), Status.ATIVO)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Prestador não encontrado"));

        if (serviceRequest.getStatus() != RequestStatus.OPEN) {
            throw new BusinessRuleException("Só é possível orçar uma solicitação aberta");
        }
        if (!provider.getCategory().getId().equals(serviceRequest.getCategory().getId())) {
            throw new BusinessRuleException("O prestador não atende a categoria desta solicitação");
        }
        if (quoteRepository.existsByServiceRequestIdAndServiceProviderId(serviceRequestId, provider.getId())) {
            throw new BusinessRuleException("Este prestador já enviou um orçamento para esta solicitação");
        }

        quoteRepository.save(toEntity(request, serviceRequest, provider));
    }

    public List<QuoteResponse> findByServiceRequest(Long serviceRequestId) {
        return quoteRepository.findByServiceRequestIdOrderByAmountAsc(serviceRequestId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void accept(Long serviceRequestId, Long quoteId, String username) {
        // Only the customer who owns the request may accept one of its quotes.
        Quote quote = quoteRepository.findById(quoteId)
                .filter(q -> q.getServiceRequest().getId().equals(serviceRequestId))
                .filter(q -> q.getServiceRequest().getCustomer().getUser().getUsername().equals(username))
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Orçamento não encontrado"));
        ServiceRequest serviceRequest = quote.getServiceRequest();

        if (serviceRequest.getStatus() != RequestStatus.OPEN) {
            throw new BusinessRuleException("Só é possível aceitar orçamentos de uma solicitação aberta");
        }
        if (quote.getStatus() != QuoteStatus.PENDING) {
            throw new BusinessRuleException("Só é possível aceitar um orçamento pendente");
        }
        if (isExpired(quote)) {
            throw new BusinessRuleException("Este orçamento está fora da validade");
        }

        // Accepting one quote closes the competition: every other quote of the request is rejected.
        for (Quote other : quoteRepository.findByServiceRequestIdOrderByAmountAsc(serviceRequestId)) {
            other.setStatus(other.equals(quote) ? QuoteStatus.ACCEPTED : QuoteStatus.REJECTED);
        }
        serviceRequest.setStatus(RequestStatus.HIRED);
    }

    private boolean isExpired(Quote quote) {
        return quote.getExpirationDate().isBefore(LocalDate.now());
    }

    private boolean isAcceptable(Quote quote) {
        return quote.getServiceRequest().getStatus() == RequestStatus.OPEN
                && quote.getStatus() == QuoteStatus.PENDING
                && !isExpired(quote);
    }

    private QuoteResponse toResponse(Quote quote) {
        return new QuoteResponse(
                quote.getId(),
                quote.getAmount(),
                quote.getDeadlineDays(),
                quote.getSendDate(),
                quote.getExpirationDate(),
                quote.getNotes(),
                quote.getStatus(),
                quote.getServiceProvider().getId(),
                quote.getServiceProvider().getName(),
                isAcceptable(quote));
    }

    private Quote toEntity(QuoteCreateRequest request, ServiceRequest serviceRequest, ServiceProvider provider) {
        Quote quote = new Quote();
        quote.setAmount(request.amount());
        quote.setDeadlineDays(request.deadlineDays());
        quote.setSendDate(LocalDate.now());
        quote.setExpirationDate(request.expirationDate());
        quote.setNotes(request.notes());
        quote.setServiceRequest(serviceRequest);
        quote.setServiceProvider(provider);
        return quote;
    }

}
