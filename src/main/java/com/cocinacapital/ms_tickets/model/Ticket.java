package com.cocinacapital.ms_tickets.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ticket")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Viene del JWT. No hay FK real: los usuarios viven en otra BD (ms-usuarios).
    @Column(nullable = false)
    private Long idUsuario;

    // Tampoco hay FK: las promociones viven en ms-promociones.
    @Column(nullable = false)
    private Long idPromocion;

    @Column(nullable = false, length = 150)
    private String comercio;

    @Column(nullable = false)
    private Integer cantidadPersonas;

    @Column(nullable = false)
    private BigDecimal consumoPromedioPorPersona;

    @Column(nullable = false)
    private BigDecimal porcentajeDescuento;

    @Column(nullable = false)
    private BigDecimal montoConsumoEstimado;

    @Column(nullable = false)
    private BigDecimal precioTicket;

    @Column(nullable = false)
    private BigDecimal montoDescuento;

    @Column(nullable = false, unique = true, length = 64)
    private String codigoQr;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(nullable = false)
    private LocalDateTime fechaCompra;

    private LocalDateTime fechaUso;

    protected Ticket() {
    }

    public Ticket(
            Long idUsuario,
            Long idPromocion,
            String comercio,
            Integer cantidadPersonas,
            BigDecimal consumoPromedioPorPersona,
            BigDecimal porcentajeDescuento,
            BigDecimal montoConsumoEstimado,
            BigDecimal precioTicket,
            BigDecimal montoDescuento,
            String codigoQr
    ) {
        this.idUsuario = idUsuario;
        this.idPromocion = idPromocion;
        this.comercio = comercio;
        this.cantidadPersonas = cantidadPersonas;
        this.consumoPromedioPorPersona = consumoPromedioPorPersona;
        this.porcentajeDescuento = porcentajeDescuento;
        this.montoConsumoEstimado = montoConsumoEstimado;
        this.precioTicket = precioTicket;
        this.montoDescuento = montoDescuento;
        this.codigoQr = codigoQr;
        this.estado = EstadoTicket.DISPONIBLE;
        this.fechaCompra = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public Long getIdPromocion() {
        return idPromocion;
    }

    public String getComercio() {
        return comercio;
    }

    public Integer getCantidadPersonas() {
        return cantidadPersonas;
    }

    public BigDecimal getConsumoPromedioPorPersona() {
        return consumoPromedioPorPersona;
    }

    public BigDecimal getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    public BigDecimal getMontoConsumoEstimado() {
        return montoConsumoEstimado;
    }

    public BigDecimal getPrecioTicket() {
        return precioTicket;
    }

    public BigDecimal getMontoDescuento() {
        return montoDescuento;
    }

    public String getCodigoQr() {
        return codigoQr;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDateTime getFechaCompra() {
        return fechaCompra;
    }

    public LocalDateTime getFechaUso() {
        return fechaUso;
    }
}
