package web.sisos.dto.category;

import jakarta.validation.constraints.NotBlank;
import web.sisos.core.validation.UniqueValueAttribute;
import web.sisos.service.UniqueCategoryNameService;

@UniqueValueAttribute(attribute = "name", service = UniqueCategoryNameService.class, message = "Já existe uma categoria com este nome")
public record CategoryCreateRequest(
        @NotBlank(message = "O nome é obrigatório")
        String name,

        String description) { }
