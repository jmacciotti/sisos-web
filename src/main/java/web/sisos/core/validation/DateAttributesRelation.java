package web.sisos.core.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import web.sisos.core.validation.validator.DateAttributesRelationValidator;

// Same idea as NumericAttributesRelation, for LocalDate, LocalTime and LocalDateTime.
// Valid when either attribute is null; the error goes to attribute2.
@Target({ ElementType.TYPE, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DateAttributesRelationValidator.class)
@Documented
@Repeatable(DateAttributesRelation.List.class)
public @interface DateAttributesRelation {

    String attribute1();

    String attribute2();

    AttributesRelations relation();

    String message() default "A relação entre as datas é inválida";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    @Target({ ElementType.TYPE, ElementType.ANNOTATION_TYPE })
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @interface List {
        DateAttributesRelation[] value();
    }
}
