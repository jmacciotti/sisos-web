package web.sisos.dto.request;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import web.sisos.common.enums.RequestStatus;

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
