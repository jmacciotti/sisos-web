package web.sisos.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ServiceRequestCreateRequest(
        @NotBlank(message = "O título é obrigatório")
        String title,

        @NotBlank(message = "A descrição é obrigatória")
        String description,

        @NotNull(message = "A data desejada é obrigatória")
        @FutureOrPresent(message = "A data desejada não pode estar no passado")
        @DateTimeFormat(pattern = "dd/MM/yyyy")
        LocalDate desiredDate,

        @NotNull(message = "A hora preferencial é obrigatória")
        @DateTimeFormat(pattern = "HH:mm")
        LocalTime preferredTime,

        @NotNull(message = "O cliente é obrigatório")
        Long customerId,

        String customerName,

        @NotNull(message = "A categoria é obrigatória")
        Long categoryId) { }
