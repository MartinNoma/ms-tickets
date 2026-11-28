package com.cocinacapital.ms_tickets.repository;

import com.cocinacapital.ms_tickets.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    boolean existsByIdUsuarioAndIdPromocionAndEstado(Long idUsuario, Long idPromocion, String estado);

    List<Ticket> findByIdUsuarioOrderByFechaCompraDesc(Long idUsuario);

    Optional<Ticket> findByCodigoQr(String codigoQr);

    /**
     * UPDATE atómico: la condición estado = 'DISPONIBLE' va en el mismo WHERE,
     * así dos validaciones en paralelo del mismo QR no pueden ganar ambas.
     * Devuelve la cantidad de filas afectadas (0 = ya utilizado o no existe).
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE ticket
               SET estado = 'UTILIZADO', fecha_uso = now()
             WHERE codigo_qr = :codigoQr
               AND estado = 'DISPONIBLE'
            """, nativeQuery = true)
    int marcarComoUtilizado(@Param("codigoQr") String codigoQr);
}
