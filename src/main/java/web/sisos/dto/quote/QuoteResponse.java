package web.sisos.dto.quote;

import java.math.BigDecimal;
import java.time.LocalDate;

import web.sisos.common.enums.QuoteStatus;

public record QuoteResponse(
        Long id,
        BigDecimal amount,
        Integer deadlineDays,
        LocalDate sendDate,
        LocalDate expirationDate,
        String notes,
        QuoteStatus status,
        Long serviceProviderId,
        String serviceProviderName,
        boolean acceptable) { }
