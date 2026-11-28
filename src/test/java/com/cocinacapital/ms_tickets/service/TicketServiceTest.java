package com.cocinacapital.ms_tickets.service;

import com.cocinacapital.ms_tickets.client.PromocionClient;
import com.cocinacapital.ms_tickets.dto.CompraTicketRequest;
import com.cocinacapital.ms_tickets.dto.PromocionDto;
import com.cocinacapital.ms_tickets.dto.TicketDto;
import com.cocinacapital.ms_tickets.dto.ValidarTicketRequest;
import com.cocinacapital.ms_tickets.exception.PromocionNoEncontradaException;
import com.cocinacapital.ms_tickets.exception.TicketNoDisponibleException;
import com.cocinacapital.ms_tickets.exception.TicketNoEncontradoException;
import com.cocinacapital.ms_tickets.exception.TicketYaExisteException;
import com.cocinacapital.ms_tickets.model.EstadoTicket;
import com.cocinacapital.ms_tickets.model.Ticket;
import com.cocinacapital.ms_tickets.repository.TicketRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    private static final String TOKEN = "Bearer token-de-prueba";

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private PromocionClient promocionClient;

    @InjectMocks
    private TicketService ticketService;

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    private void autenticarComo(Long idUsuario, String rol) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                String.valueOf(idUsuario), null, List.of(new SimpleGrantedAuthority("ROLE_" + rol))
        ));
    }

    private PromocionDto promocion(boolean activa) {
        return new PromocionDto(
                5L, "Sushi Kaizen", "Providencia 456", -33.42, -70.61,
                new BigDecimal("15000"), "VIERNES",
                LocalTime.of(19, 0), LocalTime.of(23, 0), new BigDecimal("20"), activa
        );
    }

    private Ticket ticketDe(Long idUsuario) {
        return new Ticket(idUsuario, 5L, "Sushi Kaizen", 2,
                new BigDecimal("15000"), new BigDecimal("20"),
                new BigDecimal("30000.00"), new BigDecimal("3000.00"), new BigDecimal("6000.00"),
                "qr-123");
    }

    @Test
    void comprar_calculaYCongelaMontos_yUsaIdUsuarioDelJwt() {
        autenticarComo(7L, "cliente");
        when(promocionClient.obtenerPromocion(5L, TOKEN)).thenReturn(promocion(true));
        when(ticketRepository.existsByIdUsuarioAndIdPromocionAndEstado(7L, 5L, EstadoTicket.DISPONIBLE))
                .thenReturn(false);
        when(ticketRepository.saveAndFlush(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        TicketDto dto = ticketService.comprar(new CompraTicketRequest(5L, 2), TOKEN);

        assertThat(dto.idUsuario()).isEqualTo(7L);
        assertThat(dto.comercio()).isEqualTo("Sushi Kaizen");
        assertThat(dto.montoConsumoEstimado()).isEqualByComparingTo("30000");
        assertThat(dto.precioTicket()).isEqualByComparingTo("3000");
        assertThat(dto.montoDescuento()).isEqualByComparingTo("6000");
        assertThat(dto.estado()).isEqualTo(EstadoTicket.DISPONIBLE);
        assertThat(dto.codigoQr()).isNotBlank();
        assertThat(dto.fechaCompra()).isNotNull();
        assertThat(dto.fechaUso()).isNull();
    }

    @Test
    void comprar_generaCodigosQrDistintos() {
        autenticarComo(7L, "cliente");
        when(promocionClient.obtenerPromocion(5L, TOKEN)).thenReturn(promocion(true));
        when(ticketRepository.saveAndFlush(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        String qr1 = ticketService.comprar(new CompraTicketRequest(5L, 1), TOKEN).codigoQr();
        String qr2 = ticketService.comprar(new CompraTicketRequest(5L, 1), TOKEN).codigoQr();

        assertThat(qr1).isNotEqualTo(qr2);
    }

    @Test
    void comprar_lanza404_cuandoPromocionNoExiste() {
        autenticarComo(7L, "cliente");
        when(promocionClient.obtenerPromocion(99L, TOKEN)).thenThrow(new PromocionNoEncontradaException(99L));

        assertThatThrownBy(() -> ticketService.comprar(new CompraTicketRequest(99L, 2), TOKEN))
                .isInstanceOf(PromocionNoEncontradaException.class);

        verify(ticketRepository, never()).saveAndFlush(any());
    }

    @Test
    void comprar_lanza404_cuandoPromocionEstaInactiva() {
        autenticarComo(7L, "cliente");
        when(promocionClient.obtenerPromocion(5L, TOKEN)).thenReturn(promocion(false));

        assertThatThrownBy(() -> ticketService.comprar(new CompraTicketRequest(5L, 2), TOKEN))
                .isInstanceOf(PromocionNoEncontradaException.class);
    }

    @Test
    void comprar_lanza409_cuandoYaTieneTicketDisponible() {
        autenticarComo(7L, "cliente");
        when(promocionClient.obtenerPromocion(5L, TOKEN)).thenReturn(promocion(true));
        when(ticketRepository.existsByIdUsuarioAndIdPromocionAndEstado(7L, 5L, EstadoTicket.DISPONIBLE))
                .thenReturn(true);

        assertThatThrownBy(() -> ticketService.comprar(new CompraTicketRequest(5L, 2), TOKEN))
                .isInstanceOf(TicketYaExisteException.class);

        verify(ticketRepository, never()).saveAndFlush(any());
    }

    @Test
    void comprar_lanza409_cuandoLaBdRechazaDuplicadoConcurrente() {
        autenticarComo(7L, "cliente");
        when(promocionClient.obtenerPromocion(5L, TOKEN)).thenReturn(promocion(true));
        when(ticketRepository.saveAndFlush(any(Ticket.class)))
                .thenThrow(new DataIntegrityViolationException("duplicado"));

        assertThatThrownBy(() -> ticketService.comprar(new CompraTicketRequest(5L, 2), TOKEN))
                .isInstanceOf(TicketYaExisteException.class);
    }

    @Test
    void comprar_guardaElTicketConLosDatosCongeladosDeLaPromocion() {
        autenticarComo(7L, "cliente");
        when(promocionClient.obtenerPromocion(5L, TOKEN)).thenReturn(promocion(true));
        when(ticketRepository.saveAndFlush(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        ticketService.comprar(new CompraTicketRequest(5L, 3), TOKEN);

        ArgumentCaptor<Ticket> captor = ArgumentCaptor.forClass(Ticket.class);
        verify(ticketRepository).saveAndFlush(captor.capture());
        Ticket guardado = captor.getValue();
        assertThat(guardado.getConsumoPromedioPorPersona()).isEqualByComparingTo("15000");
        assertThat(guardado.getPorcentajeDescuento()).isEqualByComparingTo("20");
        assertThat(guardado.getMontoConsumoEstimado()).isEqualByComparingTo("45000");
        assertThat(guardado.getPrecioTicket()).isEqualByComparingTo("4500");
        assertThat(guardado.getMontoDescuento()).isEqualByComparingTo("9000");
    }

    @Test
    void listarMisTickets_filtraPorUsuarioDelJwt() {
        autenticarComo(7L, "cliente");
        when(ticketRepository.findByIdUsuarioOrderByFechaCompraDesc(7L)).thenReturn(List.of(ticketDe(7L)));

        List<TicketDto> resultado = ticketService.listarMisTickets();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).idUsuario()).isEqualTo(7L);
    }

    @Test
    void validar_devuelveTicket_cuandoUpdateAfectaUnaFila() {
        when(ticketRepository.marcarComoUtilizado("qr-123")).thenReturn(1);
        when(ticketRepository.findByCodigoQr("qr-123")).thenReturn(Optional.of(ticketDe(7L)));

        TicketDto dto = ticketService.validar(new ValidarTicketRequest("qr-123"));

        assertThat(dto.codigoQr()).isEqualTo("qr-123");
    }

    @Test
    void validar_lanza409_cuandoUpdateNoAfectaFilas() {
        when(ticketRepository.marcarComoUtilizado("qr-usado")).thenReturn(0);

        assertThatThrownBy(() -> ticketService.validar(new ValidarTicketRequest("qr-usado")))
                .isInstanceOf(TicketNoDisponibleException.class)
                .hasMessage("Ticket ya utilizado o no existe");

        verify(ticketRepository, never()).findByCodigoQr(any());
    }

    @Test
    void obtenerPorId_clienteNoPuedeVerTicketAjeno() {
        autenticarComo(7L, "cliente");
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticketDe(8L)));

        assertThatThrownBy(() -> ticketService.obtenerPorId(1L))
                .isInstanceOf(TicketNoEncontradoException.class);
    }

    @Test
    void obtenerPorId_personalPuedeVerCualquierTicket() {
        autenticarComo(50L, "personal");
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticketDe(8L)));

        assertThat(ticketService.obtenerPorId(1L).idUsuario()).isEqualTo(8L);
    }

    @Test
    void obtenerPorId_lanza404_cuandoNoExiste() {
        when(ticketRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.obtenerPorId(99L))
                .isInstanceOf(TicketNoEncontradoException.class);
    }
}
