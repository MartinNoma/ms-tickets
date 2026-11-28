package com.cocinacapital.ms_tickets.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Espejo de lo que devuelve ms-promociones en GET /api/promociones/{id}.
 * Solo sirve para leer la respuesta: ms-tickets no tiene tabla de promociones.
 */
public record PromocionDto(
        Long id,
        String comercio,
        String direccion,
        Double latitud,
        Double longitud,
        BigDecimal consumoPromedioPorPersona,
        String diaSemana,
        LocalTime horaInicio,
        LocalTime horaFin,
        BigDecimal porcentajeDescuento,
        boolean activa
) {
}
