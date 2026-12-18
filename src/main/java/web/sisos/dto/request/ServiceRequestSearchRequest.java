package web.sisos.dto.request;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import web.sisos.common.enums.RequestStatus;
import web.sisos.core.validation.AttributesRelations;
import web.sisos.core.validation.DateAttributesRelation;

@DateAttributesRelation(
        attribute1 = "requestDateStart",
        attribute2 = "requestDateEnd",
        relation = AttributesRelations.LESSOREQUAL,
        message = "A data final não pode ser anterior à inicial")
@DateAttributesRelation(
        attribute1 = "desiredDateStart",
        attribute2 = "desiredDateEnd",
        relation = AttributesRelations.LESSOREQUAL,
        message = "A data final não pode ser anterior à inicial")
public record ServiceRequestSearchRequest(
        Long id,
        String title,
        @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate requestDateStart,
        @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate requestDateEnd,
        @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate desiredDateStart,
        @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate desiredDateEnd,
        RequestStatus status,
        Long customerId,
        String customerName,
        Long categoryId) {

    public boolean isEmpty() {
        return id == null &&
               (title == null || title.isBlank()) &&
               requestDateStart == null && requestDateEnd == null &&
               desiredDateStart == null && desiredDateEnd == null &&
               status == null &&
               customerId == null &&
               categoryId == null;
    }
}
