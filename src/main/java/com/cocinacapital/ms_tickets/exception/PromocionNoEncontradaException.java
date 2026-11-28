package com.cocinacapital.ms_tickets.exception;

public class PromocionNoEncontradaException extends RuntimeException {

    public PromocionNoEncontradaException(Long id) {
        super("No existe una promoción con id " + id);
    }
}
