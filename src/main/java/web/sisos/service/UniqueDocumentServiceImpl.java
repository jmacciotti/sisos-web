package web.sisos.service;

import org.springframework.stereotype.Service;

import web.sisos.common.enums.Role;
import web.sisos.common.enums.Status;
import web.sisos.dto.user.UserCreateRequest;
import web.sisos.repository.CustomerRepository;
import web.sisos.repository.ServiceProviderRepository;

@Service
public class UniqueDocumentServiceImpl implements UniqueDocumentService {

    private final CustomerRepository customerRepository;
    private final ServiceProviderRepository serviceProviderRepository;

    public UniqueDocumentServiceImpl(CustomerRepository customerRepository,
            ServiceProviderRepository serviceProviderRepository) {
        this.customerRepository = customerRepository;
        this.serviceProviderRepository = serviceProviderRepository;
    }

    @Override
    public boolean isValueUnique(Object value, String attributeName, Object rootObject) {
        if (value == null)
            return true;

        // Stored as digits only, so a masked and an unmasked document are the same.
        String document = ((String) value).replaceAll("\\D", "");

        // A customer's CPF and a provider's CPF/CNPJ are checked only for the chosen role,
        // so a person can be both a customer and a provider.
        if (rootObject instanceof UserCreateRequest request) {
            if ("cpf".equals(attributeName)) {
                return request.role() != Role.CUSTOMER
                        || !customerRepository.existsByCpfAndStatus(document, Status.ATIVO);
            }
            if ("document".equals(attributeName)) {
                return request.role() != Role.PROVIDER
                        || !serviceProviderRepository.existsByDocumentAndStatus(document, Status.ATIVO);
            }
        }

        throw new UnsupportedOperationException(
                "Unique document validation not supported for: " + rootObject.getClass().getName()
                        + "." + attributeName);
    }

}
