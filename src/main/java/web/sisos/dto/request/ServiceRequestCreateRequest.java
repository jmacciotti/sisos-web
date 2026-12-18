package web.sisos.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

public record ServiceRequestCreateRequest(
        String title,
        String description,
        LocalDate desiredDate,
        LocalTime preferredTime,
        Long customerId,
        String customerName,
        Long categoryId) { }
