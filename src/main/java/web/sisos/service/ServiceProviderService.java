package web.sisos.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import web.sisos.common.enums.Status;
import web.sisos.dto.common.SearchOption;
import web.sisos.model.ServiceProvider;
import web.sisos.repository.ServiceProviderRepository;

@Service
@Transactional(readOnly = true)
public class ServiceProviderService {

    private final ServiceProviderRepository serviceProviderRepository;

    public ServiceProviderService(ServiceProviderRepository serviceProviderRepository) {
        this.serviceProviderRepository = serviceProviderRepository;
    }

    public List<SearchOption> searchOptions(String term, Long categoryId) {
        List<ServiceProvider> providers = categoryId == null
                ? serviceProviderRepository.findTop10ByNameContainingIgnoreCaseAndStatusOrderByNameAsc(term, Status.ATIVO)
                : serviceProviderRepository.findTop10ByNameContainingIgnoreCaseAndStatusAndCategoryIdOrderByNameAsc(term,
                        Status.ATIVO, categoryId);
        return providers.stream()
                .map(this::toSearchOption)
                .toList();
    }

    private SearchOption toSearchOption(ServiceProvider provider) {
        return new SearchOption(provider.getId(), provider.getName() + " (" + provider.getCategory().getName() + ")");
    }

}
