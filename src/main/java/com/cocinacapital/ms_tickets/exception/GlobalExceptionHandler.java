package com.cocinacapital.ms_tickets.exception;

import com.cocinacapital.ms_tickets.dto.ErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * 401 y 403 los responden JwtAuthenticationEntryPoint y JwtAccessDeniedHandler
 * (ocurren en el filtro de seguridad, antes de llegar al controller).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errores.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new ErrorDto(400, "Datos inválidos", errores));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDto> manejarCuerpoIlegible(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(new ErrorDto(400, "El cuerpo de la petición no es válido", null));
    }

    @ExceptionHandler(PromocionNoEncontradaException.class)
    public ResponseEntity<ErrorDto> manejarPromocionNoEncontrada(PromocionNoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto(404, ex.getMessage(), null));
    }

    @ExceptionHandler(TicketNoEncontradoException.class)
    public ResponseEntity<ErrorDto> manejarTicketNoEncontrado(TicketNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto(404, ex.getMessage(), null));
    }

    @ExceptionHandler(TicketYaExisteException.class)
    public ResponseEntity<ErrorDto> manejarTicketYaExiste(TicketYaExisteException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorDto(409, ex.getMessage(), null));
    }

    @ExceptionHandler(TicketNoDisponibleException.class)
    public ResponseEntity<ErrorDto> manejarTicketNoDisponible(TicketNoDisponibleException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorDto(409, ex.getMessage(), null));
    }

    @ExceptionHandler(ServicioPromocionesNoDisponibleException.class)
    public ResponseEntity<ErrorDto> manejarPromocionesCaido(ServicioPromocionesNoDisponibleException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new ErrorDto(503, ex.getMessage(), null));
    }
}
