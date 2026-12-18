package web.sisos.dto.request;

import java.time.LocalDate;

import web.sisos.common.enums.RequestStatus;

public record ServiceRequestSearchRequest(
        Long id,
        String title,
        LocalDate requestDateStart,
        LocalDate requestDateEnd,
        LocalDate desiredDateStart,
        LocalDate desiredDateEnd,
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
