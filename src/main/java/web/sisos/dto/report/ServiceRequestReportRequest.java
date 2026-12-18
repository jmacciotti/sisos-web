package web.sisos.dto.report;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
import web.sisos.core.validation.AttributesRelations;
import web.sisos.core.validation.DateAttributesRelation;

@DateAttributesRelation(
        attribute1 = "startDate",
        attribute2 = "endDate",
        relation = AttributesRelations.LESSOREQUAL,
        message = "A data final não pode ser anterior à inicial")
public record ServiceRequestReportRequest(
        @NotNull(message = "A data inicial é obrigatória")
        @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate startDate,
        @NotNull(message = "A data final é obrigatória")
        @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate endDate) {
}
