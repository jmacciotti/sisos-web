package web.sisos.core.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import web.sisos.core.validation.validator.ProviderServesCategoryValidator;

// The provider is the logged-in user; the service request comes from the URL path variable,
// as in the professor's update uniqueness check.
@Target({ ElementType.TYPE, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ProviderServesCategoryValidator.class)
@Documented
public @interface ProviderServesCategory {

    String requestPathVariable() default "requestId";

    String message() default "Você não atende a categoria desta solicitação";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
