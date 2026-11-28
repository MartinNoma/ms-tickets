package com.cocinacapital.ms_tickets.controller;

import com.cocinacapital.ms_tickets.dto.CompraTicketRequest;
import com.cocinacapital.ms_tickets.dto.TicketDto;
import com.cocinacapital.ms_tickets.dto.ValidarTicketRequest;
import com.cocinacapital.ms_tickets.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // Se reenvía el mismo header Authorization a ms-promociones (no se inventa un token nuevo)
    @PostMapping("/comprar")
    public ResponseEntity<TicketDto> comprar(
            @RequestHeader("Authorization") String tokenAutorizacion,
            @Valid @RequestBody CompraTicketRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ticketService.comprar(request, tokenAutorizacion));
    }

    @GetMapping("/mis-tickets")
    public ResponseEntity<List<TicketDto>> misTickets() {
        return ResponseEntity.ok(ticketService.listarMisTickets());
    }

    @PostMapping("/validar")
    public ResponseEntity<TicketDto> validar(@Valid @RequestBody ValidarTicketRequest request) {
        return ResponseEntity.ok(ticketService.validar(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketDto> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.obtenerPorId(id));
    }
}
