package web.sisos.dto.quote;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.NumberFormat;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import web.sisos.core.validation.ProviderServesCategory;

@ProviderServesCategory(attribute = "serviceProviderId")
public record QuoteCreateRequest(
        @NotNull(message = "O valor é obrigatório")
        @Positive(message = "O valor deve ser maior que zero")
        @NumberFormat(pattern = "#,##0.00")
        BigDecimal amount,

        @NotNull(message = "O prazo é obrigatório")
        @Positive(message = "O prazo deve ser maior que zero")
        Integer deadlineDays,

        // The send date is always today, so this keeps expiration >= send date.
        @NotNull(message = "A validade é obrigatória")
        @FutureOrPresent(message = "A validade não pode estar no passado")
        @DateTimeFormat(pattern = "dd/MM/yyyy")
        LocalDate expirationDate,

        String notes,

        @NotNull(message = "O prestador é obrigatório")
        Long serviceProviderId,

        String serviceProviderName) {
}
