package com.cocinacapital.ms_tickets.controller;

import com.cocinacapital.ms_tickets.dto.CompraTicketRequest;
import com.cocinacapital.ms_tickets.dto.TicketDto;
import com.cocinacapital.ms_tickets.dto.ValidarTicketRequest;
import com.cocinacapital.ms_tickets.service.TicketService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketControllerTest {

    @Mock
    private TicketService ticketService;

    @InjectMocks
    private TicketController ticketController;

    private static final LocalDateTime FECHA = LocalDateTime.of(2026, 11, 28, 20, 0);

    private TicketDto dtoEjemplo() {
        return new TicketDto(
                1L, 7L, 5L, "Sushi Kaizen", 2,
                new BigDecimal("15000"), new BigDecimal("20"),
                new BigDecimal("30000.00"), new BigDecimal("3000.00"), new BigDecimal("6000.00"),
                "qr-123", "DISPONIBLE", FECHA, null
        );
    }

    @Test
    void comprar_retorna201_yReenviaElTokenAlServicio() {
        CompraTicketRequest request = new CompraTicketRequest(5L, 2);
        when(ticketService.comprar(request, "Bearer abc")).thenReturn(dtoEjemplo());

        ResponseEntity<TicketDto> respuesta = ticketController.comprar("Bearer abc", request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(201);
        assertThat(respuesta.getBody()).isEqualTo(dtoEjemplo());
        verify(ticketService).comprar(request, "Bearer abc");
    }

    @Test
    void misTickets_retorna200ConLaListaDelServicio() {
        when(ticketService.listarMisTickets()).thenReturn(List.of(dtoEjemplo()));

        ResponseEntity<List<TicketDto>> respuesta = ticketController.misTickets();

        assertThat(respuesta.getStatusCode().value()).isEqualTo(200);
        assertThat(respuesta.getBody()).containsExactly(dtoEjemplo());
    }

    @Test
    void validar_retorna200ConElTicketValidado() {
        ValidarTicketRequest request = new ValidarTicketRequest("qr-123");
        when(ticketService.validar(request)).thenReturn(dtoEjemplo());

        ResponseEntity<TicketDto> respuesta = ticketController.validar(request);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(200);
    }

    @Test
    void obtener_retorna200ConElDtoDelServicio() {
        when(ticketService.obtenerPorId(1L)).thenReturn(dtoEjemplo());

        ResponseEntity<TicketDto> respuesta = ticketController.obtener(1L);

        assertThat(respuesta.getStatusCode().value()).isEqualTo(200);
        assertThat(respuesta.getBody()).isEqualTo(dtoEjemplo());
    }
}
