package com.cocinacapital.ms_tickets.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.AuthenticationException;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtAuthenticationEntryPointTest {

    private final JwtAuthenticationEntryPoint entryPoint = new JwtAuthenticationEntryPoint();

    @Test
    void commence_escribe401ConMensajeJson() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        AuthenticationException excepcion = mock(AuthenticationException.class);
        StringWriter escritorTexto = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(escritorTexto));

        entryPoint.commence(request, response, excepcion);

        verify(response).setStatus(401);
        assertThat(escritorTexto.toString()).contains("Token inválido o ausente");
    }
}
