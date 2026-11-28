package com.cocinacapital.ms_tickets.dto;

import java.util.Map;

public record ErrorDto(
        Integer status,
        String mensaje,
        Map<String, String> errores
) {
}
