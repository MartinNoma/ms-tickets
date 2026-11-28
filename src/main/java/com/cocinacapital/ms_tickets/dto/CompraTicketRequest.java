package com.cocinacapital.ms_tickets.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CompraTicketRequest(
        @NotNull @Positive Long idPromocion,
        @NotNull @Min(1) Integer cantidadPersonas
) {
}
