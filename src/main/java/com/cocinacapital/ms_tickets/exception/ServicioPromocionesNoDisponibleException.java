package com.cocinacapital.ms_tickets.exception;

public class ServicioPromocionesNoDisponibleException extends RuntimeException {

    public ServicioPromocionesNoDisponibleException(Throwable causa) {
        super("No se pudo consultar ms-promociones", causa);
    }
}
