package web.sisos.core.validation.validator;

import java.time.temporal.Temporal;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import web.sisos.core.validation.AttributesRelations;
import web.sisos.core.validation.DateAttributesRelation;
import web.sisos.core.validation.util.ReflectUtil;

public class DateAttributesRelationValidator implements ConstraintValidator<DateAttributesRelation, Object> {

    private String attribute1;
    private String attribute2;
    private AttributesRelations relation;
    private String message;

    @Override
    public void initialize(final DateAttributesRelation annotation) {
        this.attribute1 = annotation.attribute1();
        this.attribute2 = annotation.attribute2();
        this.relation = annotation.relation();
        this.message = annotation.message();
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public boolean isValid(final Object rootObject, final ConstraintValidatorContext ctx) {
        if (rootObject == null) {
            return true;
        }

        Object field1Value = ReflectUtil.extrairValor(rootObject, this.attribute1);
        Object field2Value = ReflectUtil.extrairValor(rootObject, this.attribute2);

        if (field1Value == null || field2Value == null) {
            return true;
        }

        if (!(field1Value instanceof Temporal && field1Value instanceof Comparable)
                || field1Value.getClass() != field2Value.getClass()) {
            throw new IllegalArgumentException("DateAttributesRelation needs two attributes of the same date/time type: "
                    + attribute1 + ", " + attribute2);
        }

        int comparison = ((Comparable) field1Value).compareTo(field2Value);
        boolean valid = switch (relation) {
            case EQUAL -> comparison == 0;
            case DIFFERENT -> comparison != 0;
            case GREATERTHAN -> comparison > 0;
            case GREATEROREQUAL -> comparison >= 0;
            case LESSTHAN -> comparison < 0;
            case LESSOREQUAL -> comparison <= 0;
        };

        if (!valid) {
            ctx.disableDefaultConstraintViolation();
            ctx.buildConstraintViolationWithTemplate(message)
                    .addPropertyNode(attribute2)
                    .addConstraintViolation();
        }

        return valid;
    }
}
