package com.cocinacapital.ms_tickets.dto;

import jakarta.validation.constraints.NotBlank;

public record ValidarTicketRequest(
        @NotBlank String codigoQr
) {
}
