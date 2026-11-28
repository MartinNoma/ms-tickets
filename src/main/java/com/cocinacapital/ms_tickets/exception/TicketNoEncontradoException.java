package com.cocinacapital.ms_tickets.exception;

public class TicketNoEncontradoException extends RuntimeException {

    public TicketNoEncontradoException(Long id) {
        super("No existe un ticket con id " + id);
    }
}
