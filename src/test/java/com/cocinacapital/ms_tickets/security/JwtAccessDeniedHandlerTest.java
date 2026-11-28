package com.cocinacapital.ms_tickets.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtAccessDeniedHandlerTest {

    private final JwtAccessDeniedHandler handler = new JwtAccessDeniedHandler();

    @Test
    void handle_escribe403ConMensajeJson() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        AccessDeniedException excepcion = mock(AccessDeniedException.class);
        StringWriter escritorTexto = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(escritorTexto));

        handler.handle(request, response, excepcion);

        verify(response).setStatus(403);
        assertThat(escritorTexto.toString()).contains("No tienes permisos para esta acción");
    }
}
