package com.cocinacapital.ms_tickets.client;

import com.cocinacapital.ms_tickets.dto.PromocionDto;
import com.cocinacapital.ms_tickets.exception.PromocionNoEncontradaException;
import com.cocinacapital.ms_tickets.exception.ServicioPromocionesNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Única comunicación entre microservicios: ms-tickets le pide los datos de la
 * promoción a ms-promociones, reenviando el mismo token que trajo el cliente
 * (ms-promociones exige estar autenticado en GET /api/promociones/{id}).
 */
@Component
public class PromocionClient {

    private final RestClient restClient;

    public PromocionClient(@Value("${app.ms-promociones.url}") String urlBase) {
        this.restClient = RestClient.create(urlBase);
    }

    public PromocionDto obtenerPromocion(Long idPromocion, String tokenAutorizacion) {
        try {
            return restClient.get()
                    .uri("/api/promociones/{id}", idPromocion)
                    .header("Authorization", tokenAutorizacion)
                    .retrieve()
                    .body(PromocionDto.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new PromocionNoEncontradaException(idPromocion);
        } catch (RestClientException ex) {
            // ms-promociones caído, timeout, 5xx o respuesta inesperada
            throw new ServicioPromocionesNoDisponibleException(ex);
        }
    }
}
