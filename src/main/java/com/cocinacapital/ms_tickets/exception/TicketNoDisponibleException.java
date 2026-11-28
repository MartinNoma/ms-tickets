package com.cocinacapital.ms_tickets.exception;

public class TicketNoDisponibleException extends RuntimeException {

    public TicketNoDisponibleException() {
        super("Ticket ya utilizado o no existe");
    }
}
