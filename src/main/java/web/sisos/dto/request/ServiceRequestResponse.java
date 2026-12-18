package web.sisos.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

import web.sisos.common.enums.RequestStatus;

public record ServiceRequestResponse(
        Long id,
        String title,
        String description,
        LocalDate requestDate,
        LocalDate desiredDate,
        LocalTime preferredTime,
        RequestStatus status,
        Long customerId,
        String customerName,
        Long categoryId,
        String categoryName) { }
