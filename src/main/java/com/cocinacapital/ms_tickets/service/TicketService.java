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
import com.cocinacapital.ms_tickets.model.RolUsuario;
import com.cocinacapital.ms_tickets.model.Ticket;
import com.cocinacapital.ms_tickets.repository.TicketRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.List;

@Service
public class TicketService {

    private static final BigDecimal COMISION = new BigDecimal("0.10");
    // Sin 0/O ni 1/I para que no se confundan al escribirlo a mano
    private static final String ALFABETO_CODIGO = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
    private static final int LARGO_CODIGO = 8;
    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final TicketRepository ticketRepository;
    private final PromocionClient promocionClient;

    public TicketService(TicketRepository ticketRepository, PromocionClient promocionClient) {
        this.ticketRepository = ticketRepository;
        this.promocionClient = promocionClient;
    }

    public TicketDto comprar(CompraTicketRequest request, String tokenAutorizacion) {
        // 1. idUsuario sale del JWT (lo dejó el filtro en el SecurityContext), nunca del body
        Long idUsuario = idUsuarioAutenticado();

        // 2. Traer la promoción desde ms-promociones (404 si no existe)
        PromocionDto promocion = promocionClient.obtenerPromocion(request.idPromocion(), tokenAutorizacion);
        if (promocion == null || !promocion.activa()) {
            // ms-promociones hace borrado lógico: una promoción inactiva se trata como inexistente
            throw new PromocionNoEncontradaException(request.idPromocion());
        }

        // 3. Regla: 1 ticket DISPONIBLE por usuario y promoción
        if (ticketRepository.existsByIdUsuarioAndIdPromocionAndEstado(
                idUsuario, request.idPromocion(), EstadoTicket.DISPONIBLE)) {
            throw new TicketYaExisteException(request.idPromocion());
        }

        // 4. Calcular y congelar montos
        BigDecimal montoConsumoEstimado = promocion.consumoPromedioPorPersona()
                .multiply(BigDecimal.valueOf(request.cantidadPersonas()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal precioTicket = montoConsumoEstimado
                .multiply(COMISION)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal montoDescuento = montoConsumoEstimado
                .multiply(promocion.porcentajeDescuento())
                .divide(CIEN, 2, RoundingMode.HALF_UP);

        // 5. Código corto: se puede escribir a mano si el comercio no tiene cámara
        String codigoQr = generarCodigoQr();

        // 6. Guardar como DISPONIBLE
        Ticket ticket = new Ticket(
                idUsuario,
                request.idPromocion(),
                promocion.comercio(),
                request.cantidadPersonas(),
                promocion.consumoPromedioPorPersona(),
                promocion.porcentajeDescuento(),
                montoConsumoEstimado,
                precioTicket,
                montoDescuento,
                codigoQr
        );

        Ticket guardado;
        try {
            guardado = ticketRepository.saveAndFlush(ticket);
        } catch (DataIntegrityViolationException ex) {
            // Dos compras simultáneas: el índice único parcial de la BD rechaza la segunda
            throw new TicketYaExisteException(request.idPromocion());
        }

        // 7. Devolver montos + código QR
        return construirDto(guardado);
    }

    public List<TicketDto> listarMisTickets() {
        return ticketRepository.findByIdUsuarioOrderByFechaCompraDesc(idUsuarioAutenticado()).stream()
                .map(this::construirDto)
                .toList();
    }

    @Transactional
    public TicketDto validar(ValidarTicketRequest request) {
        int filasAfectadas = ticketRepository.marcarComoUtilizado(request.codigoQr());
        if (filasAfectadas == 0) {
            throw new TicketNoDisponibleException();
        }
        return ticketRepository.findByCodigoQr(request.codigoQr())
                .map(this::construirDto)
                .orElseThrow(TicketNoDisponibleException::new);
    }

    public TicketDto obtenerPorId(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNoEncontradoException(id));

        // Un cliente solo puede ver sus propios tickets; personal y administrador ven cualquiera
        if (esCliente() && !ticket.getIdUsuario().equals(idUsuarioAutenticado())) {
            throw new TicketNoEncontradoException(id);
        }
        return construirDto(ticket);
    }

    private String generarCodigoQr() {
        StringBuilder codigo = new StringBuilder(LARGO_CODIGO);
        for (int i = 0; i < LARGO_CODIGO; i++) {
            codigo.append(ALFABETO_CODIGO.charAt(ALEATORIO.nextInt(ALFABETO_CODIGO.length())));
        }
        return codigo.toString();
    }

    private Long idUsuarioAutenticado() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        return Long.valueOf(autenticacion.getName());
    }

    private boolean esCliente() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        return autenticacion.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + RolUsuario.CLIENTE));
    }

    private TicketDto construirDto(Ticket ticket) {
        return new TicketDto(
                ticket.getId(),
                ticket.getIdUsuario(),
                ticket.getIdPromocion(),
                ticket.getComercio(),
                ticket.getCantidadPersonas(),
                ticket.getConsumoPromedioPorPersona(),
                ticket.getPorcentajeDescuento(),
                ticket.getMontoConsumoEstimado(),
                ticket.getPrecioTicket(),
                ticket.getMontoDescuento(),
                ticket.getCodigoQr(),
                ticket.getEstado(),
                ticket.getFechaCompra(),
                ticket.getFechaUso()
        );
    }
}
