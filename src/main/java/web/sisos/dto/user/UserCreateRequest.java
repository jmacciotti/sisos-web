package web.sisos.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import web.sisos.common.enums.Role;
import web.sisos.core.validation.NotNullIfAnotherFieldHasValue;
import web.sisos.core.validation.StrongPassword;
import web.sisos.core.validation.UniqueValueAttribute;
import web.sisos.core.validation.WellFormedEmail;
import web.sisos.service.UniqueDocumentService;
import web.sisos.service.UniqueUsernameService;

@UniqueValueAttribute(attribute = "username", service = UniqueUsernameService.class, message = "Já existe um usuário com este nome de usuário")
@UniqueValueAttribute(attribute = "cpf", service = UniqueDocumentService.class, message = "Já existe um cliente com este CPF")
@UniqueValueAttribute(attribute = "document", service = UniqueDocumentService.class, message = "Já existe um prestador com este CPF ou CNPJ")
@NotNullIfAnotherFieldHasValue(fieldName = "role", fieldValue = "CUSTOMER", dependFieldName = "name", message = "O nome é obrigatório")
@NotNullIfAnotherFieldHasValue(fieldName = "role", fieldValue = "CUSTOMER", dependFieldName = "email", message = "O e-mail é obrigatório")
@NotNullIfAnotherFieldHasValue(fieldName = "role", fieldValue = "CUSTOMER", dependFieldName = "phone", message = "O telefone é obrigatório")
@NotNullIfAnotherFieldHasValue(fieldName = "role", fieldValue = "CUSTOMER", dependFieldName = "cpf", message = "O CPF é obrigatório")
@NotNullIfAnotherFieldHasValue(fieldName = "role", fieldValue = "CUSTOMER", dependFieldName = "address", message = "O endereço é obrigatório")
@NotNullIfAnotherFieldHasValue(fieldName = "role", fieldValue = "PROVIDER", dependFieldName = "name", message = "O nome é obrigatório")
@NotNullIfAnotherFieldHasValue(fieldName = "role", fieldValue = "PROVIDER", dependFieldName = "email", message = "O e-mail é obrigatório")
@NotNullIfAnotherFieldHasValue(fieldName = "role", fieldValue = "PROVIDER", dependFieldName = "phone", message = "O telefone é obrigatório")
@NotNullIfAnotherFieldHasValue(fieldName = "role", fieldValue = "PROVIDER", dependFieldName = "document", message = "O CPF ou CNPJ é obrigatório")
@NotNullIfAnotherFieldHasValue(fieldName = "role", fieldValue = "PROVIDER", dependFieldName = "categoryId", message = "A categoria é obrigatória")
public record UserCreateRequest(
        @NotBlank(message = "O nome de usuário é obrigatório")
        @Pattern(regexp = "[a-zA-Z0-9._-]+", message = "Use apenas letras sem acento, números, ponto, hífen ou sublinhado")
        String username,

        @NotBlank(message = "A senha é obrigatória")
        @StrongPassword
        String password,

        @NotNull(message = "O papel é obrigatório")
        Role role,

        String name,

        @WellFormedEmail
        String email,

        @Pattern(regexp = "\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}", message = "Informe o telefone com DDD, como (34) 99999-0000")
        String phone,

        @Pattern(regexp = "\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}", message = "Informe o CPF com 11 dígitos")
        String cpf,

        @Pattern(regexp = "\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}|\\d{2}\\.?\\d{3}\\.?\\d{3}/?\\d{4}-?\\d{2}", message = "Informe um CPF com 11 dígitos ou um CNPJ com 14 dígitos")
        String document,

        String address,

        Long categoryId) { }
