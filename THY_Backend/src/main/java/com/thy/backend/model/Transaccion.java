package com.thy.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "transacciones")
public class Transaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long dbId;

    @Column(nullable = false, unique = true)
    private String id; // Ej: "#TR-1024" o "TX-4821"

    private Long territorioId;

    @Column(nullable = false)
    private String territorio;

    @Column(nullable = false)
    private String comprador;

    private String compradorNombre;

    private String compradorEmail;

    private String compradorTelefono;

    private String metodoPago;

    @Column(nullable = false)
    private String fecha;

    @Column(nullable = false)
    private String monto;

    private Double montoNum;

    @Column(nullable = false)
    private String estado = "Pendiente";

    public Transaccion() {}

    public Transaccion(
            String id,
            Long territorioId,
            String territorio,
            String comprador,
            String compradorNombre,
            String compradorEmail,
            String compradorTelefono,
            String metodoPago,
            String fecha,
            String monto,
            Double montoNum,
            String estado
    ) {
        this.id = id;
        this.territorioId = territorioId;
        this.territorio = territorio;
        this.comprador = comprador;
        this.compradorNombre = compradorNombre;
        this.compradorEmail = compradorEmail;
        this.compradorTelefono = compradorTelefono;
        this.metodoPago = metodoPago;
        this.fecha = fecha;
        this.monto = monto;
        this.montoNum = montoNum;
        this.estado = estado != null ? estado : "Pendiente";
    }

    public Long getDbId() { return dbId; }
    public void setDbId(Long dbId) { this.dbId = dbId; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Long getTerritorioId() { return territorioId; }
    public void setTerritorioId(Long territorioId) { this.territorioId = territorioId; }

    public String getTerritorio() { return territorio; }
    public void setTerritorio(String territorio) { this.territorio = territorio; }

    public String getComprador() { return comprador; }
    public void setComprador(String comprador) { this.comprador = comprador; }

    public String getCompradorNombre() { return compradorNombre; }
    public void setCompradorNombre(String compradorNombre) { this.compradorNombre = compradorNombre; }

    public String getCompradorEmail() { return compradorEmail; }
    public void setCompradorEmail(String compradorEmail) { this.compradorEmail = compradorEmail; }

    public String getCompradorTelefono() { return compradorTelefono; }
    public void setCompradorTelefono(String compradorTelefono) { this.compradorTelefono = compradorTelefono; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getMonto() { return monto; }
    public void setMonto(String monto) { this.monto = monto; }

    public Double getMontoNum() { return montoNum; }
    public void setMontoNum(Double montoNum) { this.montoNum = montoNum; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
