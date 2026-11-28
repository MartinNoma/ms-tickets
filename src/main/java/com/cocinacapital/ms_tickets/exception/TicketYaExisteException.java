package com.cocinacapital.ms_tickets.exception;

public class TicketYaExisteException extends RuntimeException {

    public TicketYaExisteException(Long idPromocion) {
        super("Ya tienes un ticket disponible para la promoción " + idPromocion);
    }
}
