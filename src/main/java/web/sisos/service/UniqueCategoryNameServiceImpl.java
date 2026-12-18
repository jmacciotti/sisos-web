package web.sisos.service;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.HandlerMapping;

import jakarta.servlet.http.HttpServletRequest;
import web.sisos.dto.category.CategoryCreateRequest;
import web.sisos.dto.category.CategoryUpdateRequest;
import web.sisos.repository.CategoryRepository;

// Inactive categories also count: the unique index (V07) covers every row.
@Service
public class UniqueCategoryNameServiceImpl implements UniqueCategoryNameService {

    private final CategoryRepository categoryRepository;

    public UniqueCategoryNameServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public boolean isValueUnique(Object value, String attributeName, Object rootObject) {
        if (value == null)
            return true;

        String name = (String) value;

        if (rootObject instanceof CategoryCreateRequest) {
            return !categoryRepository.existsByNameIgnoreCase(name);
        }

        if (rootObject instanceof CategoryUpdateRequest) {
            Long requestId = extractIdFromUrl();
            return categoryRepository.findByNameIgnoreCase(name)
                    .map(existing -> existing.getId().equals(requestId))
                    .orElse(true);
        }

        throw new UnsupportedOperationException(
                "Unique category name validation not supported for: " + rootObject.getClass().getName());
    }

    private Long extractIdFromUrl() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            @SuppressWarnings("unchecked")
            Map<String, String> pathVariables = (Map<String, String>) request
                    .getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

            if (pathVariables != null && pathVariables.containsKey("id")) {
                return Long.valueOf(pathVariables.get("id"));
            }
        }
        throw new IllegalStateException("Validation failed: path variable 'id' not found in the URL.");
    }

}
