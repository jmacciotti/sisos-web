package web.sisos.core.validation.validator;

import java.util.Map;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.HandlerMapping;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import web.sisos.core.validation.ProviderServesCategory;
import web.sisos.core.validation.util.ReflectUtil;
import web.sisos.repository.ServiceProviderRepository;
import web.sisos.repository.ServiceRequestRepository;

public class ProviderServesCategoryValidator implements ConstraintValidator<ProviderServesCategory, Object> {

    private final ServiceProviderRepository serviceProviderRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private String attribute;
    private String requestPathVariable;
    private String message;

    public ProviderServesCategoryValidator(ServiceProviderRepository serviceProviderRepository,
            ServiceRequestRepository serviceRequestRepository) {
        this.serviceProviderRepository = serviceProviderRepository;
        this.serviceRequestRepository = serviceRequestRepository;
    }

    @Override
    public void initialize(final ProviderServesCategory annotation) {
        this.attribute = annotation.attribute();
        this.requestPathVariable = annotation.requestPathVariable();
        this.message = annotation.message();
    }

    @Override
    public boolean isValid(final Object rootObject, final ConstraintValidatorContext ctx) {
        if (rootObject == null) {
            return true;
        }

        Object providerId = ReflectUtil.extrairValor(rootObject, this.attribute);
        if (!(providerId instanceof Long id)) {
            return true;
        }

        // A missing service request is reported by the service as not found.
        boolean valid = serviceRequestRepository.findById(extractRequestId())
                .map(serviceRequest -> serviceProviderRepository.existsByIdAndCategoryId(id,
                        serviceRequest.getCategory().getId()))
                .orElse(true);

        if (!valid) {
            ctx.disableDefaultConstraintViolation();
            ctx.buildConstraintViolationWithTemplate(message)
                    .addPropertyNode(attribute)
                    .addConstraintViolation();
        }

        return valid;
    }

    private Long extractRequestId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            @SuppressWarnings("unchecked")
            Map<String, String> pathVariables = (Map<String, String>) attributes.getRequest()
                    .getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
            if (pathVariables != null && pathVariables.containsKey(requestPathVariable)) {
                return Long.valueOf(pathVariables.get(requestPathVariable));
            }
        }
        throw new IllegalStateException("Path variable '" + requestPathVariable + "' not found in the URL");
    }
}
