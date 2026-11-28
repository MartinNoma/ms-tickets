package com.cocinacapital.ms_tickets.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TicketDto(
        Long id,
        Long idUsuario,
        Long idPromocion,
        String comercio,
        Integer cantidadPersonas,
        BigDecimal consumoPromedioPorPersona,
        BigDecimal porcentajeDescuento,
        BigDecimal montoConsumoEstimado,
        BigDecimal precioTicket,
        BigDecimal montoDescuento,
        String codigoQr,
        String estado,
        LocalDateTime fechaCompra,
        LocalDateTime fechaUso
) {
}
